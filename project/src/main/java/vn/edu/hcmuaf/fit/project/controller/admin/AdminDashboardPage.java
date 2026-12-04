package vn.edu.hcmuaf.fit.project.controller.admin;

import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.dashboard.AdminDashboardDAO;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminDashboardPage", value = "/admin")
public class AdminDashboardPage extends HttpServlet {
    private final transient AdminDashboardDAO dashboardDAO = new AdminDashboardDAO();
    private final transient Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Map<String, Object> summary = dashboardDAO.getSummary();
        Map<Integer, double[]> revenueByYear = dashboardDAO.getMonthlyRevenueByYear();
        List<Integer> revenueYears = new ArrayList<>(revenueByYear.keySet());
        revenueYears.sort(Comparator.reverseOrder());

        double currentMonthRevenue = number(summary.get("currentMonthRevenue"));
        double previousMonthRevenue = number(summary.get("previousMonthRevenue"));
        double revenueGrowth = growthPercent(currentMonthRevenue, previousMonthRevenue);
        int currentMonthCustomers = integer(summary.get("currentMonthCustomers"));
        int previousMonthCustomers = integer(summary.get("previousMonthCustomers"));
        double customerGrowth = growthPercent(currentMonthCustomers, previousMonthCustomers);

        request.setAttribute("totalRevenue", number(summary.get("totalRevenue")));
        request.setAttribute("revenueGrowth", revenueGrowth);
        request.setAttribute("revenueGrowthNew", previousMonthRevenue == 0 && currentMonthRevenue > 0);
        request.setAttribute("activeCustomers", integer(summary.get("activeCustomers")));
        request.setAttribute("customerGrowth", customerGrowth);
        request.setAttribute("customerGrowthNew", previousMonthCustomers == 0 && currentMonthCustomers > 0);
        request.setAttribute("lowStockCount", integer(summary.get("lowStockCount")));
        request.setAttribute("pendingOrders", integer(summary.get("pendingOrders")));
        request.setAttribute("revenueYears", revenueYears);
        request.setAttribute("defaultRevenueYear", revenueYears.get(0));
        request.setAttribute("revenueByYearJson", gson.toJson(revenueByYear));
        request.setAttribute("topProducts", dashboardDAO.getTopProductsThisMonth(5));
        request.setAttribute("recentOrders", dashboardDAO.getRecentOrders(5));
        request.getRequestDispatcher("/JSP/admin/admin-dashboard.jsp").forward(request, response);
    }

    private double growthPercent(double current, double previous) {
        if (previous == 0) {
            return current == 0 ? 0 : 100;
        }
        return ((current - previous) / previous) * 100;
    }

    private double number(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0;
    }

    private int integer(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }
}
