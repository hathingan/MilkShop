package vn.edu.hcmuaf.fit.project.controller.auth1;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet(name = "ResetPassword", value = "/reset-password")
public class ResetPasswordController extends HttpServlet {
    UserDao dao = new UserDao();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String token = request.getParameter("token");
        User user = dao.findByResetToken(token);
        if(token==null || user ==null){
            request.setAttribute("error", "Link không hợp lệ hoặc đã hết hạn");
            request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
            return;
        }
        request.setAttribute("token", token);
        request.getRequestDispatcher("/JSP/auth/reset_password.jsp").forward(request, response);

    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String token = request.getParameter("token");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");

        User user = dao.findByResetToken(token);
        if(token == null || user == null){
            request.setAttribute("error", "Link không hợp lệ hoặc đã hết hạn");
            request.getRequestDispatcher("/JSP/auth/forget_password.jsp").forward(request, response);
            return;
        }

        if(password == null || password.length() < 8){
            request.setAttribute("error", "Mật khẩu phải có ít nhất 8 ký tự");
            request.setAttribute("token", token);
            request.getRequestDispatcher("/JSP/auth/reset_password.jsp").forward(request, response);
            return;
        }

        if(!password.equals(confirm)){
            request.setAttribute("error", "Mật khẩu xác nhận không khớp");
            request.setAttribute("token", token);
            request.getRequestDispatcher("/JSP/auth/reset_password.jsp").forward(request, response);
            return;
        }

        boolean updated = dao.updatePasswordByToken(token, password);

        if(!updated){
            request.setAttribute("error", "Không thể cập nhật mật khẩu");
            request.setAttribute("token", token);
            request.getRequestDispatcher("/JSP/auth/reset_password.jsp").forward(request, response);
            return;
        }

        request.setAttribute("success", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập.");
        request.getRequestDispatcher("/JSP/auth/login.jsp").forward(request, response);





    }
}