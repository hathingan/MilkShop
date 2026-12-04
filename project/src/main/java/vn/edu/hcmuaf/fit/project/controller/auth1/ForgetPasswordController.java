package vn.edu.hcmuaf.fit.project.controller.auth1;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.controller.auth1.utils.EmailUtils;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet(name = "ForgetPassword", value = "/forget-password")
public class ForgetPasswordController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // lấy dữ liệu
        String userName = request.getParameter("username");
        String email = request.getParameter("email");

        UserDao dao = new UserDao();
        User user = dao.findUserByNameAndEmail(userName, email);
        // kiểm tra dữ liệu rỗng
        if (userName == null || userName.trim().isEmpty() ||
                email == null || email.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin ");
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
            return;

        }
        request.setAttribute("username", userName);
        request.setAttribute("email", email);

        // kiểm tra tài khoản tồn tại theo userName và email
        if (user == null) {
            request.setAttribute("error", "Thông tin tên đăng nhập hoặc mật khẩu không chính xác");
            request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
            return;


        }

        // tạo token
        String token = java.util.UUID.randomUUID().toString();

        boolean savedToken = dao.saveResetToken(email, token);
        if (!savedToken) {
            request.setAttribute("error", "Không thể lưu token");
            request.getRequestDispatcher("JSP/auth/forget_password.jsp").forward(request, response);
            return;
        }

        //link reset
        String resetLink = request.getRequestURL().toString().replace("forget-password", "reset-password")
                + "?token=" + token;


        boolean sendResetLink = EmailUtils.sendResetLink(user.getEmail(), user.getFull_name(), resetLink);
        if (!sendResetLink) {
            request.setAttribute("error", "Không thể gừi link reset qua mail");
            request.getRequestDispatcher("JSP/auth/forget_password.jsp").forward(request, response);
            return;
        }

        request.setAttribute("success", "Vui lòng kiểm tra email để đặt lại mật khẩu");
        request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);

    }
}
        // tạo mật khẩu mới
//        String newPassword = RandomPassword.generateRandomPassword(8);
//        //update
//        boolean updatePassword = dao.updatePasswordByEmail(email, newPassword);
//        if(!updatePassword){
//            request.setAttribute("error", "Không thể cập nhật mật khẩu. Vui lòng thử lại");
//            request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
//            return;
//
//        }
//
//        request.setAttribute("success", "Vui lòng kiểm tra email để đặt lại mật khẩu");
//        request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
//
//        //gửi mail
//        boolean send = EmailUtils.sendEmail(user.getEmail(), user.getFull_name(), newPassword);
//        if(!send){
//            request.setAttribute("error", "Mật khẩu chưa được gửi. Vui lòng thử lại");
//            request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
//            return;

//        }
//        request.setAttribute("success", "Mật khẩu đã được gửi về mail của bạn");
//        request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
//



