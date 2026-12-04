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
import java.util.List;

@WebServlet("/admin/customer/add")

public class AdminAddCustomerController  extends HttpServlet{

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        //lấy dữ liệu từ form
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        UserDao userDao = new UserDao();
        String rawPassword = EmailUtils.generateRandomPassword();

        boolean isInserted = userDao.register(fullName, email, rawPassword, phone, address, "customer");

        if (isInserted) {
            // nếu lưu Database thành công thì kích hoạt gửi thư thông báo chứa mật khẩu gốc cho khách
            new Thread(() -> {
                EmailUtils.sendWelcomeEmail(email, fullName, rawPassword);
            }).start();

//            response.sendRedirect(request.getContextPath() + "/admin/user?success=added");
            response.sendRedirect(request.getContextPath()
                            + "/admin/customer?active=users-customers&success=added"
            );
        } else {
//            response.sendRedirect(request.getContextPath() + "/admin/user?error=email_exists");
            response.sendRedirect(request.getContextPath()
                            + "/admin/customer?active=users-customers&error=email_exists"
            );
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        response.sendRedirect(request.getContextPath() + "/admin/user");
        response.sendRedirect(request.getContextPath() + "/admin/customer?active=users-customers"
        );
    }


}
