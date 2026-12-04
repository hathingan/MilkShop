package vn.edu.hcmuaf.fit.project.controller.auth1.google;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.controller.auth1.utils.GoogleUtils;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.GoogleUser;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet("/google-login")
public class GoogleLoginController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String code = request.getParameter("code");
        if (code == null || code.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/JSP/auth/login.jsp");
            return;
        }

        try {

            // đỏi  code lấy access token
            String accessToken = GoogleUtils.getAccessToken(code);
            //lấy thông tin user từ Google
            GoogleUser googleUser = GoogleUtils.getUserInfo(accessToken);

            // tìm user theo email
            UserDao dao = new UserDao();
            User user = dao.findByEmail(googleUser.getEmail());

            // nếu chưa có email trong db thì tạo user mới
            if(user == null) {
                user = new User();
                user.setFull_name(googleUser.getName());
                user.setEmail(googleUser.getEmail());
                user.setGender("");
                user.setPassword_hash("");
                user.setPhone("");
                user.setAddress("");
                user.setRole("customer");

                dao.insertGoogleUser(user);

                // lấy user vừa thêm vào
                user = dao.findByEmail(googleUser.getEmail());

            }
                // tạo session đăngg nhập
                HttpSession session  = request.getSession();
                session.setAttribute("auth", user);
                session.setAttribute("username", user.getFull_name());
                session.setAttribute("email", user.getEmail());

                request.setAttribute("username", user.getFull_name());

                request.getRequestDispatcher("/JSP/auth/google_login.jsp").forward(request, response);



        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/JSP/auth/login.jsp");
        }


    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }
}
