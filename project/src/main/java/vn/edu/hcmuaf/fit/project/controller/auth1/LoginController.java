package vn.edu.hcmuaf.fit.project.controller.auth1;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import org.mindrot.jbcrypt.BCrypt;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.io.PrintWriter;
@WebServlet(name = "import javax.servlet", value = "/login")
public class LoginController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.getRequestDispatcher("/JSP/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // trả về json
        response.setContentType("application/json;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();


        // lấy dữ liệu
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");


       // kiểm tra dữ liệu rỗng
        if (email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {

            out.print("{\"success\": false, \"message\": \"Vui lòng nhập đầy đủ thông tin!\"}");
            out.flush();
            return;
        }

        UserDao dao = new UserDao();
        User user = dao.findByEmail(email);
        if(user == null){
            out.print("{\"success\": false, \"message\":\"Email hoặc mật khẩu không đúng!\"}");
            return;
        }

        // kiểm tra tài khoản có bị  Admin khóa không

            if (user.getAccount_locked() == 1) {
                out.print("{\"success\": false, \"message\":\"Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên!\"}");
                return;
            }

        //kiểm tra tài khoản bị khóa tạm thời do đăng nhập sai
        if (user.getLock_time() != null) {
            java.sql.Timestamp currentTime = new java.sql.Timestamp(System.currentTimeMillis());
            if (user.getLock_time().after(currentTime)) {

                out.print("{\"success\": false, \"message\":\"Tài khoản đang bị khóa. Vui lòng thử lại sau!\"}");
                out.flush();
                return;

            } else {
                dao.resetCountFailed(user.getId());
                user.setCount_failed(0);
                user.setLock_time(null);
            }
        }


        //kiểm tra mật khẩu
        if(BCrypt.checkpw(password, user.getPassword_hash())){
            // đăng nhập thành cồng rồi lưu session
            HttpSession session = request.getSession();
            session.setAttribute("auth", user);
            session.setAttribute("username", user.getFull_name());
            dao.resetCountFailed(user.getId());

            // ─── Merge giỏ hàng session vào DB ───────────────────────────
            @SuppressWarnings("unchecked")
            java.util.Map<Integer, vn.edu.hcmuaf.fit.project.model.cart.CartItem> sessionCart =
                    (java.util.Map<Integer, vn.edu.hcmuaf.fit.project.model.cart.CartItem>) session.getAttribute("cart");
            vn.edu.hcmuaf.fit.project.dao.cart.CartDao cartDao = new vn.edu.hcmuaf.fit.project.dao.cart.CartDao();
            if (sessionCart != null && !sessionCart.isEmpty()) {
                // Có session cart → merge vào DB (dùng variantId làm key DB)
                java.util.Map<Integer, Integer> simpleCart = new java.util.LinkedHashMap<>();
                for (java.util.Map.Entry<Integer, vn.edu.hcmuaf.fit.project.model.cart.CartItem> entry : sessionCart.entrySet()) {
                    if (entry.getValue() != null && entry.getValue().getProduct() != null) {
                        int variantId = entry.getValue().getProduct().getVariantId();
                        if (variantId > 0) {
                            simpleCart.put(variantId, entry.getValue().getQuantity());
                        }
                    }
                }
                if (!simpleCart.isEmpty()) {
                    cartDao.mergeSessionCart(user.getId(), simpleCart);
                }
            } else {
                // Không có session cart → load từ DB vào session
                java.util.Map<Integer, Integer> dbCart = cartDao.getCartByUserId(user.getId());
                if (!dbCart.isEmpty()) {
                    vn.edu.hcmuaf.fit.project.services.ProductService productSvc = new vn.edu.hcmuaf.fit.project.services.ProductService();
                    java.util.Map<Integer, vn.edu.hcmuaf.fit.project.model.cart.CartItem> loadedCart = new java.util.HashMap<>();
                    for (java.util.Map.Entry<Integer, Integer> entry : dbCart.entrySet()) {
                        int variantId = entry.getKey();
                        int qty = entry.getValue();
                        // Tìm product chứa variant này (ProductDao SELECT_BASE join variant rẻ nhất)
                        // Dùng variant_id để query product
                        vn.edu.hcmuaf.fit.project.model.product.Product p = productSvc.getProductByVariantId(variantId);
                        if (p != null) {
                            loadedCart.put(p.getId(), new vn.edu.hcmuaf.fit.project.model.cart.CartItem(p, qty));
                        }
                    }
                    if (!loadedCart.isEmpty()) {
                        session.setAttribute("cart", loadedCart);
                    }
                }
            }

            // nhớ tài khoản
            if("true".equals(remember)) {
                Cookie emailCookie = new Cookie("rememberEmail", email);
                emailCookie.setMaxAge(7 * 24 * 60 * 60); // 7 ngày
                emailCookie.setPath("/");
                response.addCookie(emailCookie);
            } else {
                Cookie emailCookie = new Cookie("rememberEmail", "");
                emailCookie.setMaxAge(0);
                emailCookie.setPath("/");
                response.addCookie(emailCookie);
            }

            String role = (user.getRole() != null) ? user.getRole().trim() : "";
            System.out.println("role"+role);
            String redirectUrl;

            // nếu role là admin hoặc staff thì điều hướng vào trang quản lý, ngược lại về trang chủ
            if("admin".equalsIgnoreCase(role)){
                redirectUrl = request.getContextPath()+ "/admin";

            }else if("staff".equalsIgnoreCase(role)){
                redirectUrl = request.getContextPath() + "/admin/user";
            }else{
                redirectUrl = request.getContextPath() + "/trang-chu";
            }
            // trả json thành công (chỉ dùng HttpSession, không trả token)
            String json = "{"
                    + "\"success\": true,"
                    + "\"message\": \"Đăng nhập thành công!\","
                    + "\"username\": \"" + xuLyChuoiJson(user.getFull_name()) + "\","
                    + "\"redirectUrl\": \"" + redirectUrl + "\""
                    + "}";

            out.print(json);
        }else {
            int failed = user.getCount_failed() + 1;
            dao.increaseCountFailed(user.getId());

            if (failed >= 3) {
                dao.lockUser(user.getId());
                out.print("{\"success\": false, \"message\": \"Tài khoản đã bị khóa 5 phút do nhập sai quá 3 lần!\"}");
            } else {
                out.print("{\"success\": false, \"message\": \"Sai thông tin đăng nhâp! Còn " + (3 - failed) + " lần thử.\"}");
            }
        }
        out.flush();

    }
    // tránh lỗi nếu tên có dấu ngoặc kép
    private String xuLyChuoiJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}