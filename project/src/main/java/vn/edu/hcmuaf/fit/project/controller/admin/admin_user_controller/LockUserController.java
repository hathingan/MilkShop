package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;

import java.io.IOException;

@WebServlet("/admin/user/lock")
public class LockUserController extends HttpServlet {

    private UserDao dao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fromPage = request.getParameter("from");
        if (fromPage == null || fromPage.trim().isEmpty()) {
            fromPage = "customer";
        }
        try {
            String id = request.getParameter("id");
            String action = request.getParameter("action");

            if(id != null && action != null){
                int userId = Integer.parseInt(id);
                int status = action.equals("lock") ? 1 : 0;

                boolean updateStatus = dao.toggleLockUser(userId, status);
                if(updateStatus){
                    response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?success=" + action + "_success");
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/admin/" + fromPage + "?error=lock_failed");
    }
}