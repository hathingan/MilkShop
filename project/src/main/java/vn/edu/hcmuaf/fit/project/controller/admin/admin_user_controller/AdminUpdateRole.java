package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;

import java.io.IOException;

@WebServlet("/admin/user/update-role")
public class AdminUpdateRole extends HttpServlet {

    private final UserDao dao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fromPage = request.getParameter("from");
        if (fromPage == null || fromPage.trim().isEmpty()) {
            fromPage = "staff";
        }

        try {
            String id = request.getParameter("id");
            String role = request.getParameter("role");

            if (id != null && role != null) {
                int userId = Integer.parseInt(id);

                boolean updateStatus = dao.updateRole(userId, role);

                if (updateStatus) {
                    response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?success=role_updated");
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?error=role_failed");
    }
}