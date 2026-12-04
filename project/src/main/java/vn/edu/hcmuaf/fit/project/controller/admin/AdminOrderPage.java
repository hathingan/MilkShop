package vn.edu.hcmuaf.fit.project.controller.admin;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet(name = "AdminOrderPage", value = "/admin/orders")
public class AdminOrderPage extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.getRequestDispatcher("/JSP/admin/admin-orders.jsp").forward(request, response);
    }
}
