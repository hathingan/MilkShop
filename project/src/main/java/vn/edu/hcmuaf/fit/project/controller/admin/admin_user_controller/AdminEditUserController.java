package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet("/admin/user-edit")
public class AdminEditUserController extends HttpServlet {

    private final UserDao dao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");
        String fromPage = request.getParameter("from");
        if (id != null && !id.trim().isEmpty()) {
            try {
                int userId = Integer.parseInt(id.trim());
                User user = dao.findById(userId);

                if (user != null) {
                    request.setAttribute("userEdit", user);
                    request.setAttribute("fromPage", fromPage != null ? fromPage : "customer");

                    request.getRequestDispatcher("/JSP/admin/user/edit-user.jsp").forward(request, response);
                    return;
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/customer?error=not_found");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String idStr = request.getParameter("id");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String fromPage = request.getParameter("fromPage");

        if (fromPage == null || fromPage.trim().isEmpty()) {
            fromPage = "customer";
        }

        try {
            int userId = Integer.parseInt(idStr.trim());

            User existUser = dao.findByEmail(email.trim());

            if (existUser != null && existUser.getId() != userId) {
                response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?error=email_exists");
                return;
            }

            boolean isUpdated = dao.updateProfile(userId, fullName, email.trim(), null, phone, address);

            if (isUpdated) {
                response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?status=update_success");
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?error=update_failed");
    }

}