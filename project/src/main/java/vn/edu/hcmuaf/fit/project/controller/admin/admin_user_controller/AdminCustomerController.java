package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.util.List;

@WebServlet(name="AdminUser", value="/admin/customer")
public class AdminCustomerController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String keyword = request.getParameter("search");
        String status = request.getParameter("status");
        //lấy danh sách khách hàng
        UserDao userDao = new UserDao();
        List<User> customerList;

        if((keyword !=null && !keyword.trim().isEmpty())||(status != null && !status.trim().isEmpty())) {
            customerList = userDao.searchUsersByGroup(keyword,"customer", status);
        }else{
            customerList = userDao.getUserByRole("customer");
        }
        //đẩy danh sách và số lượng ra ngoài
        request.setAttribute("customers", customerList);
        request.setAttribute("totalCustomers", customerList.size());
        request.setAttribute("activeMenu", "users-customers");
        // admin và staff đều hợp lệ thì trang khách hàng
        request.getRequestDispatcher("/JSP/admin/user/admin-customer.jsp").forward(request, response);
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}