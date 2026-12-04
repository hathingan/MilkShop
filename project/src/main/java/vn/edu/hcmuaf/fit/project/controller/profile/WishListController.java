package vn.edu.hcmuaf.fit.project.controller.profile;

import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.product.Product;
import vn.edu.hcmuaf.fit.project.model.product.WishList;
import vn.edu.hcmuaf.fit.project.services.ProductService;
import vn.edu.hcmuaf.fit.project.services.WishListService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "WishList", value = "/ca-nhan/san-pham-yeu-thich")
public class WishListController extends HttpServlet {

    private static final Gson GSON = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getCurrentUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        WishListService wlService = new WishListService();
        List<WishList> list = wlService.getAll(user.getId());

        request.setAttribute("wishlist", list);
        request.getRequestDispatcher("/JSP/profile/wishlist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        User user = getCurrentUser(request);
        boolean wantJson = wantsJson(request);

        if (user == null) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("success", false);
            payload.put("status", "unauthorized");
            payload.put("message", "Vui lòng đăng nhập để thao tác danh sách yêu thích.");
            payload.put("loginUrl", request.getContextPath() + "/Login");
            writeJsonOrRedirect(request, response, wantJson, HttpServletResponse.SC_UNAUTHORIZED, payload);
            return;
        }

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "add";
        }

        WishListService service = new WishListService();

        if ("removeMany".equalsIgnoreCase(action) || "removeSelected".equalsIgnoreCase(action)) {
            handleRemoveMany(request, response, wantJson, user, service);
            return;
        }

        String productIdParam = request.getParameter("productId");
        if (productIdParam == null || productIdParam.isBlank()) {
            productIdParam = request.getParameter("id");
        }

        int productId;
        try {
            productId = Integer.parseInt(productIdParam);
        } catch (Exception e) {
            writeError(request, response, wantJson, HttpServletResponse.SC_BAD_REQUEST, "Sản phẩm không hợp lệ.");
            return;
        }

        Product product = new ProductService().getProductById(productId);
        if (product == null) {
            writeError(request, response, wantJson, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy sản phẩm.");
            return;
        }

        boolean existed = service.isInWishlist(user.getId(), productId);
        Map<String, Object> payload = handleSingleAction(request, response, wantJson, user, service, productId, existed, action);
        if (payload == null) {
            return;
        }

        Map<String, Object> productPayload = new LinkedHashMap<>();
        productPayload.put("id", product.getId());
        productPayload.put("name", product.getName());
        productPayload.put("slug", product.getSlug());
        productPayload.put("img", product.getImg());
        productPayload.put("price", product.getPrice());
        payload.put("product", productPayload);

        writeJsonOrRedirect(request, response, wantJson, HttpServletResponse.SC_OK, payload);
    }

    private void handleRemoveMany(HttpServletRequest request, HttpServletResponse response, boolean wantJson,
                                  User user, WishListService service) throws IOException {
        List<Integer> productIds = parseProductIds(request);
        if (productIds.isEmpty()) {
            writeError(request, response, wantJson, HttpServletResponse.SC_BAD_REQUEST,
                    "Vui lòng chọn sản phẩm cần xoá.");
            return;
        }

        int removedCount = service.removeManyFromWishlist(user.getId(), productIds);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("status", "removed_many");
        payload.put("message", "Đã xoá " + removedCount + " sản phẩm khỏi danh sách yêu thích.");
        payload.put("removedCount", removedCount);
        payload.put("selectedCount", productIds.size());
        payload.put("wishlistUrl", request.getContextPath() + "/ca-nhan/san-pham-yeu-thich");

        writeJsonOrRedirect(request, response, wantJson, HttpServletResponse.SC_OK, payload);
    }

    private Map<String, Object> handleSingleAction(HttpServletRequest request, HttpServletResponse response,
                                                    boolean wantJson, User user, WishListService service,
                                                    int productId, boolean existed, String action) throws IOException {
        boolean wishlisted;
        String status;
        String message;

        if ("remove".equalsIgnoreCase(action)) {
            boolean removed = service.removeFromWishlist(user.getId(), productId);
            if (!removed) {
                writeError(request, response, wantJson, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Không thể xoá sản phẩm khỏi danh sách yêu thích.");
                return null;
            }
            wishlisted = false;
            status = existed ? "removed" : "not_found";
            message = existed ? "Đã xoá sản phẩm khỏi danh sách yêu thích." : "Sản phẩm không có trong danh sách yêu thích.";
        } else if ("toggle".equalsIgnoreCase(action)) {
            if (existed) {
                boolean removed = service.removeFromWishlist(user.getId(), productId);
                if (!removed) {
                    writeError(request, response, wantJson, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                            "Không thể xoá sản phẩm khỏi danh sách yêu thích.");
                    return null;
                }
                wishlisted = false;
                status = "removed";
                message = "Đã xoá sản phẩm khỏi danh sách yêu thích.";
            } else {
                boolean added = service.addToWishlist(user.getId(), productId);
                if (!added) {
                    writeError(request, response, wantJson, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                            "Không thể thêm sản phẩm vào danh sách yêu thích.");
                    return null;
                }
                wishlisted = true;
                status = "added";
                message = "Đã thêm sản phẩm vào danh sách yêu thích.";
            }
        } else {
            boolean added = existed || service.addToWishlist(user.getId(), productId);
            if (!added) {
                writeError(request, response, wantJson, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Không thể thêm sản phẩm vào danh sách yêu thích.");
                return null;
            }
            wishlisted = true;
            status = existed ? "exists" : "added";
            message = existed ? "Sản phẩm đã có trong danh sách yêu thích." : "Đã thêm sản phẩm vào danh sách yêu thích.";
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("status", status);
        payload.put("message", message);
        payload.put("wishlisted", wishlisted);
        payload.put("wishlistUrl", request.getContextPath() + "/ca-nhan/san-pham-yeu-thich");
        return payload;
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object auth = session == null ? null : session.getAttribute("auth");
        return auth instanceof User ? (User) auth : null;
    }

    private boolean wantsJson(HttpServletRequest request) {
        String fmt = request.getParameter("format");
        if ("json".equalsIgnoreCase(fmt)) return true;
        String ajax = request.getParameter("ajax");
        if ("true".equalsIgnoreCase(ajax)) return true;
        String xhr = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(xhr)) return true;
        String accept = request.getHeader("Accept");
        return accept != null && accept.toLowerCase().contains("application/json");
    }

    private List<Integer> parseProductIds(HttpServletRequest request) {
        List<Integer> ids = new ArrayList<>();
        String[] productIds = request.getParameterValues("productId");
        if (productIds == null || productIds.length == 0) {
            productIds = request.getParameterValues("id");
        }
        if (productIds == null) {
            return ids;
        }

        for (String value : productIds) {
            if (value == null) continue;
            String[] parts = value.split(",");
            for (String part : parts) {
                try {
                    int id = Integer.parseInt(part.trim());
                    if (id > 0 && !ids.contains(id)) {
                        ids.add(id);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        return ids;
    }

    private void writeError(HttpServletRequest request, HttpServletResponse response, boolean wantJson, int status, String message)
            throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", false);
        payload.put("status", "error");
        payload.put("message", message);
        writeJsonOrRedirect(request, response, wantJson, status, payload);
    }

    private void writeJsonOrRedirect(HttpServletRequest request, HttpServletResponse response, boolean wantJson, int status,
                                     Map<String, Object> payload) throws IOException {
        if (wantJson) {
            response.setStatus(status);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(GSON.toJson(payload));
            return;
        }

        if (status == HttpServletResponse.SC_UNAUTHORIZED) {
            response.sendRedirect(request.getContextPath() + "/Login");
            return;
        }
        if (status >= 400) {
            response.sendError(status, String.valueOf(payload.get("message")));
            return;
        }

        String referer = request.getHeader("Referer");
        response.sendRedirect(referer != null && !referer.isBlank()
                ? referer
                : request.getContextPath() + "/ca-nhan/san-pham-yeu-thich");
    }
}
