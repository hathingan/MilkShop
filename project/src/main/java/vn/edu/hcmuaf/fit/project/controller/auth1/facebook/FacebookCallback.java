package vn.edu.hcmuaf.fit.project.controller.auth1.facebook;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.edu.hcmuaf.fit.project.controller.auth1.utils.FacebookUtils;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.FacebookUser;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet("/auth/facebook/callback")
public class FacebookCallback extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String code = request.getParameter("code");
        if (code == null || code.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/JSP/auth/login.jsp");
            return;
        }

        try {
            // đổi code lấy access token
            String accessToken = FacebookUtils.getToken(code);

            // lấy thông tin user từ Facebook
            FacebookUser facebookUser = FacebookUtils.getUserInfo(accessToken);

            if (facebookUser == null) {
                response.sendRedirect(request.getContextPath() + "/JSP/auth/login.jsp");
                return;
            }

            // nếu facebook không trả email thì tạo email giả để lưu vào databse
            String email = facebookUser.getEmail();
            if (email == null || email.trim().isEmpty()) {
                email = facebookUser.getId() + "@facebook.local";
            }

            // tìm user theo email
            UserDao dao = new UserDao();
            User user = dao.findByEmail(email);

            // nếu chưa có email trong databse thì tạo user mới
            if (user == null) {
                user = new User();
                user.setFull_name(facebookUser.getName());
                user.setEmail(email);
                user.setGender("");
                user.setPassword_hash("");
                user.setPhone("");
                user.setAddress("");
                user.setRole("customer");

                // dùng hàm này cũng được
                dao.insertGoogleUser(user);

                // lấy user vừa thêm vào
                user = dao.findByEmail(email);
            }

            // tạo session đăng nhập
            HttpSession session = request.getSession();
            session.setAttribute("auth", user);
            session.setAttribute("username", user.getFull_name());
            session.setAttribute("email", user.getEmail());

            request.setAttribute("username", user.getFull_name());

            // chuyển sang trang thông báo đăng nhập thành công
            request.getRequestDispatcher("/JSP/auth/facebook_login.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/JSP/auth/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }
}