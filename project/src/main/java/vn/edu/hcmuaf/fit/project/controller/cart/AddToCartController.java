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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(name = "AddToCartController", value = "/add-cart")
public class AddToCartController extends HttpServlet {

    private static final Gson GSON = new Gson();

    /** Giới hạn tối đa có thể mua cho MỖI sản phẩm cùng loại trong giỏ. */
    public static final int MAX_PER_ITEM = 99;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String productIdStr = request.getParameter("id");
        if (productIdStr == null) {
            productIdStr = request.getParameter("pid");
        }

        boolean wantAjax = isAjax(request);
        boolean wantJson = wantsJson(request);

        if (productIdStr == null) {
            writeFailure(response, wantAjax, wantJson, HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã sản phẩm.");
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(productIdStr);
        } catch (NumberFormatException e) {
            writeFailure(response, wantAjax, wantJson, HttpServletResponse.SC_BAD_REQUEST, "Mã sản phẩm không hợp lệ.");
            return;
        }

        int requestedQty = 1;
        String quantityStr = request.getParameter("quantity");
        if (quantityStr != null) {
            try {
                requestedQty = Integer.parseInt(quantityStr);
                if (requestedQty < 1) requestedQty = 1;
            } catch (NumberFormatException ignored) {
            }
        }

        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        ProductService productService = new ProductService();
        Product product;
        CartItem existing = cart.get(productId);
        if (existing != null && existing.getProduct() != null) {
            product = existing.getProduct();
            // Lấy lại stock mới nhất từ DB để tránh dùng cached quá hạn
            Product fresh = productService.getProductById(productId);
            if (fresh != null) product = fresh;
        } else {
            product = productService.getProductById(productId);
        }

        if (product == null) {
            writeFailure(response, wantAjax, wantJson, HttpServletResponse.SC_NOT_FOUND,
                    "Không tìm thấy sản phẩm.");
            return;
        }

        int stock = Math.max(product.getQuantity(), 0);
        int allowedMax = Math.min(stock, MAX_PER_ITEM);
        int currentInCart = existing != null ? Math.max(existing.getQuantity(), 0) : 0;

        // --- Validate tồn kho & giới hạn ---
        if (stock <= 0) {
            writeJsonOrText(response, wantAjax, wantJson, HttpServletResponse.SC_OK,
                    buildCappedPayload(false, product, 0, currentInCart, stock, allowedMax,
                            "out_of_stock",
                            "Sản phẩm tạm hết hàng.",
                            request.getContextPath(), totalQty(cart)));
            return;
        }
        if (currentInCart >= allowedMax) {
            writeJsonOrText(response, wantAjax, wantJson, HttpServletResponse.SC_OK,
                    buildCappedPayload(false, product, 0, currentInCart, stock, allowedMax,
                            "limit_reached",
                            limitMessage(stock, allowedMax, currentInCart, 0),
                            request.getContextPath(), totalQty(cart)));
            return;
        }

        int canAdd = allowedMax - currentInCart;
        int addedQty = Math.min(requestedQty, canAdd);
        boolean capped = addedQty < requestedQty;
        int newQty = currentInCart + addedQty;

        if (existing != null) {
            existing.setQuantity(newQty);
            existing.setProduct(product);
            cart.put(productId, existing);
        } else {
            cart.put(productId, new CartItem(product, newQty));
        }
        session.setAttribute("cart", cart);

        // Sync vào DB nếu đã đăng nhập
        Object auth = session.getAttribute("auth");
        if (auth instanceof vn.edu.hcmuaf.fit.project.model.auth.User) {
            int userId = ((vn.edu.hcmuaf.fit.project.model.auth.User) auth).getId();
            int variantId = product.getVariantId();
            if (variantId > 0) {
                new vn.edu.hcmuaf.fit.project.dao.cart.CartDao().upsertItem(userId, variantId, newQty);
            }
        }

        int totalQuantity = totalQty(cart);

        if (wantJson) {
            Map<String, Object> payload = buildCappedPayload(true, product, addedQty, newQty, stock, allowedMax,
                    capped ? "capped" : "ok",
                    capped ? limitMessage(stock, allowedMax, currentInCart, addedQty) : null,
                    request.getContextPath(), totalQuantity);
            // Nếu buyNow=true → thêm flag để frontend redirect sang checkout
            String buyNow = request.getParameter("buyNow");
            if ("true".equalsIgnoreCase(buyNow)) {
                payload.put("buyNow", true);
                payload.put("checkoutUrl", request.getContextPath() + "/thanh-toan");
            }
            writeJson(response, HttpServletResponse.SC_OK, payload);
            return;
        }
        if (wantAjax) {
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("success|" + totalQuantity);
            return;
        }

        // Non-ajax: kiểm tra buyNow để redirect
        String buyNow = request.getParameter("buyNow");
        if ("true".equalsIgnoreCase(buyNow)) {
            response.sendRedirect(request.getContextPath() + "/thanh-toan");
            return;
        }

        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            response.sendRedirect(referer);
        } else {
            response.sendRedirect(request.getContextPath() + "/trang-chu");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    /**
     * Sinh message rõ nghĩa phân biệt "hết trong kho" vs "chạm giới hạn mỗi đơn".
     * @param addedQty số vừa thêm (0 khi limit_reached); > 0 khi capped.
     */
    static String limitMessage(int stock, int allowedMax, int currentInCart, int addedQty) {
        boolean stockLimited = stock < MAX_PER_ITEM;
        if (stockLimited) {
            if (addedQty > 0) {
                return "Chỉ thêm được " + addedQty + " sản phẩm. Kho chỉ còn " + stock + " sản phẩm.";
            }
            return "Kho chỉ còn " + stock + " sản phẩm, bạn đã có " + currentInCart + " trong giỏ.";
        }
        // Hết chỗ vì đạt giới hạn mỗi đơn
        if (addedQty > 0) {
            return "Chỉ thêm được " + addedQty + " sản phẩm. Mỗi đơn chỉ mua tối đa "
                    + MAX_PER_ITEM + " sản phẩm cùng loại.";
        }
        return "Mỗi đơn chỉ mua tối đa " + MAX_PER_ITEM + " sản phẩm cùng loại.";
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

    private boolean isAjax(HttpServletRequest request) {
        String p = request.getParameter("ajax");
        if (p != null && p.equalsIgnoreCase("true")) return true;
        String xhr = request.getHeader("X-Requested-With");
        return xhr != null && xhr.equalsIgnoreCase("XMLHttpRequest");
    }

    private boolean wantsJson(HttpServletRequest request) {
        String fmt = request.getParameter("format");
        if (fmt != null && fmt.equalsIgnoreCase("json")) return true;
        String accept = request.getHeader("Accept");
        return accept != null && accept.toLowerCase().contains("application/json");
    }

    private Map<String, Object> buildCappedPayload(boolean success,
                                                   Product product,
                                                   int addedQty,
                                                   int cartQty,
                                                   int stock,
                                                   int allowedMax,
                                                   String status,
                                                   String message,
                                                   String ctxPath,
                                                   int totalQuantity) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", success);
        payload.put("status", status);
        if (message != null) payload.put("message", message);
        payload.put("addedQuantity", addedQty);
        payload.put("cartItemQuantity", cartQty);
        payload.put("totalQuantity", totalQuantity);
        payload.put("stock", stock);
        payload.put("maxPerItem", allowedMax);
        payload.put("cartUrl", ctxPath + "/gio-hang");

        Map<String, Object> p = new LinkedHashMap<>();
        if (product != null) {
            p.put("id", product.getId());
            p.put("name", product.getName());
            p.put("slug", product.getSlug());
            p.put("img", product.getImg());
            p.put("price", product.getPrice());
            p.put("originalPrice", product.getOriginalPrice());
            p.put("stock", stock);
        }
        payload.put("product", p);
        return payload;
    }

    private void writeJson(HttpServletResponse response, int status, Map<String, Object> payload) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(GSON.toJson(payload));
    }

    private void writeJsonOrText(HttpServletResponse response, boolean wantAjax, boolean wantJson,
                                 int status, Map<String, Object> payload) throws IOException {
        if (wantJson) {
            writeJson(response, status, payload);
            return;
        }
        if (wantAjax) {
            response.setStatus(status);
            response.setContentType("text/plain;charset=UTF-8");
            Object st = payload.get("status");
            Object msg = payload.get("message");
            response.getWriter().write("error|" + (st != null ? st : "error")
                    + "|" + (msg != null ? msg : ""));
            return;
        }
        // Non-ajax: về trang trước (không thể hiển thị toast)
        response.setStatus(status);
    }

    private void writeFailure(HttpServletResponse response, boolean wantAjax, boolean wantJson,
                              int status, String message) throws IOException {
        if (wantJson) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", false);
            payload.put("status", "error");
            payload.put("message", message);
            writeJson(response, status, payload);
            return;
        }
        if (wantAjax) {
            response.setStatus(status);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("error|" + message);
            return;
        }
        response.sendError(status, message);
    }
}
