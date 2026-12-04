package vn.edu.hcmuaf.fit.project.controller.cart;

import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.cart.CartItem;
import vn.edu.hcmuaf.fit.project.model.product.Product;
import vn.edu.hcmuaf.fit.project.services.ProductService;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(name = "CartActionController", value = "/cart")
public class CartActionController extends HttpServlet {

    private static final Gson GSON = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String action = safe(request.getParameter("action"));
        if (action.isEmpty()) action = "update";

        HttpSession session = request.getSession(false);
        Map<Integer, CartItem> cart = getCart(session);

        boolean wantJson = wantsJson(request);

        String status = "ok";
        String message = null;
        Integer clampedQty = null;
        Integer stockValue = null;
        Integer allowedMax = null;

        switch (action) {
            case "clear": {
                if (session != null) session.removeAttribute("cart");
                // Sync DB
                syncClearCartDb(session);
                break;
            }
            case "remove": {
                Integer id = tryParseInt(request.getParameter("id"));
                if (session != null && cart != null && id != null) {
                    CartItem removed = cart.remove(id);
                    session.setAttribute("cart", cart);
                    // Sync DB: xóa variant
                    if (removed != null && removed.getProduct() != null) {
                        syncRemoveCartDb(session, removed.getProduct().getVariantId());
                    }
                }
                break;
            }
            case "update":
            default: {
                Integer id = tryParseInt(request.getParameter("id"));
                Integer qty = tryParseInt(request.getParameter("quantity"));
                if (session != null && cart != null && id != null && qty != null) {
                    if (qty <= 0) {
                        CartItem removed = cart.remove(id);
                        if (removed != null && removed.getProduct() != null) {
                            syncRemoveCartDb(session, removed.getProduct().getVariantId());
                        }
                    } else if (cart.containsKey(id)) {
                        CartItem item = cart.get(id);

                        // Lấy stock mới nhất để clamp
                        Product fresh = new ProductService().getProductById(id);
                        int stock = fresh != null ? Math.max(fresh.getQuantity(), 0) : Integer.MAX_VALUE;
                        int maxAllowed = Math.min(stock, AddToCartController.MAX_PER_ITEM);

                        int requested = qty;
                        int finalQty = requested;

                        if (stock <= 0) {
                            // hết hàng → xoá khỏi giỏ
                            cart.remove(id);
                            status = "out_of_stock";
                            message = "Sản phẩm tạm hết hàng, đã xóa khỏi giỏ.";
                            clampedQty = 0;
                            stockValue = 0;
                            allowedMax = 0;
                        } else if (requested > maxAllowed) {
                            finalQty = maxAllowed;
                            item.setQuantity(finalQty);
                            if (fresh != null) item.setProduct(fresh);
                            cart.put(id, item);
                            status = "capped";
                            if (stock < AddToCartController.MAX_PER_ITEM) {
                                message = "Kho chỉ còn " + stock + " sản phẩm.";
                            } else {
                                message = "Mỗi đơn chỉ mua tối đa "
                                        + AddToCartController.MAX_PER_ITEM + " sản phẩm cùng loại.";
                            }
                            clampedQty = finalQty;
                            stockValue = stock;
                            allowedMax = maxAllowed;
                        } else {
                            item.setQuantity(finalQty);
                            if (fresh != null) item.setProduct(fresh);
                            cart.put(id, item);
                            clampedQty = finalQty;
                            stockValue = stock;
                            allowedMax = maxAllowed;
                        }
                    }
                    session.setAttribute("cart", cart);
                }
                // Sync DB: update quantity
                if (cart != null && id != null && cart.containsKey(id)) {
                    CartItem item = cart.get(id);
                    if (item != null && item.getProduct() != null && item.getProduct().getVariantId() > 0) {
                        syncUpsertCartDb(session, item.getProduct().getVariantId(), item.getQuantity());
                    }
                }
                break;
            }
        }

        if (wantJson) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", !"out_of_stock".equals(status));
            payload.put("status", status);
            if (message != null) payload.put("message", message);
            if (clampedQty != null) payload.put("quantity", clampedQty);
            if (stockValue != null) payload.put("stock", stockValue);
            if (allowedMax != null) payload.put("maxPerItem", allowedMax);
            payload.put("totalQuantity", totalQty(cart));
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(GSON.toJson(payload));
            return;
        }

        response.sendRedirect(request.getContextPath() + "/gio-hang");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    private int totalQty(Map<Integer, CartItem> cart) {
        int t = 0;
        if (cart != null) {
            for (CartItem it : cart.values()) {
                if (it != null) t += Math.max(it.getQuantity(), 0);
            }
        }
        return t;
    }

    private boolean wantsJson(HttpServletRequest request) {
        String fmt = request.getParameter("format");
        if (fmt != null && fmt.equalsIgnoreCase("json")) return true;
        String accept = request.getHeader("Accept");
        return accept != null && accept.toLowerCase().contains("application/json");
    }

    private Integer tryParseInt(String s) {
        if (s == null) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        if (session == null) return null;
        Object o = session.getAttribute("cart");
        if (o instanceof Map) {
            return (Map<Integer, CartItem>) o;
        }
        return null;
    }

    // ─── DB sync helpers ─────────────────────────────────────────────────

    private int getLoggedInUserId(HttpSession session) {
        if (session == null) return 0;
        Object auth = session.getAttribute("auth");
        if (auth instanceof vn.edu.hcmuaf.fit.project.model.auth.User) {
            return ((vn.edu.hcmuaf.fit.project.model.auth.User) auth).getId();
        }
        return 0;
    }

    private void syncUpsertCartDb(HttpSession session, int variantId, int quantity) {
        int userId = getLoggedInUserId(session);
        if (userId <= 0 || variantId <= 0) return;
        new vn.edu.hcmuaf.fit.project.dao.cart.CartDao().upsertItem(userId, variantId, quantity);
    }

    private void syncRemoveCartDb(HttpSession session, int variantId) {
        int userId = getLoggedInUserId(session);
        if (userId <= 0 || variantId <= 0) return;
        new vn.edu.hcmuaf.fit.project.dao.cart.CartDao().removeItem(userId, variantId);
    }

    private void syncClearCartDb(HttpSession session) {
        int userId = getLoggedInUserId(session);
        if (userId <= 0) return;
        new vn.edu.hcmuaf.fit.project.dao.cart.CartDao().clearCart(userId);
    }
}
