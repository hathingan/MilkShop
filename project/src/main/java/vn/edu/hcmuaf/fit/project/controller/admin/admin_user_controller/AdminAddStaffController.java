package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.controller.auth1.utils.EmailUtils;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/admin/staff/add")
public class AdminAddStaffController extends HttpServlet{

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // laay dữ liệu
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String role = request.getParameter("role");

        UserDao userDao = new UserDao();
        String rawPassword = EmailUtils.generateRandomPassword();

        boolean isInserted = userDao.register(fullName, email, rawPassword, null, null, role);

        if (isInserted) {
            new Thread(() -> {
                EmailUtils.sendWelcomeEmail(email, fullName, rawPassword);
            }).start();
            System.out.println("Tạo nhân viên thành công: " + email + " | Quyền: " + role + " | Pass tạm: " + rawPassword);

            response.sendRedirect(request.getContextPath() + "/admin/staff?success=added");
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/staff?error=email_exists");
        }
    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.sendRedirect(request.getContextPath() + "/admin/staff");
    }
}
