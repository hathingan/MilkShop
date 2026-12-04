package vn.edu.hcmuaf.fit.project.controller.admin.inventory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.inventory.InventoryDAO;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.time.Year;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminSalesAnalysis", value = "/admin/sales-analysis")
public class AdminSalesAnalysis extends HttpServlet {

    private final transient InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("auth") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // KPI summary reused from inventory DAO
        Map<String, Object> summary = inventoryDAO.getSummary();
        request.setAttribute("summary", summary);

        // Monthly sold data for current year
        int year = Year.now().getValue();
        long[] monthlySold = inventoryDAO.getMonthlySoldData(year);
        request.setAttribute("monthlySold", monthlySold);
        request.setAttribute("salesYear", year);

        // Top selling filter: 30/60/90 (default 30)
        String periodParam = request.getParameter("period");
        int periodDays = 30;
        if ("60".equals(periodParam)) periodDays = 60;
        else if ("90".equals(periodParam)) periodDays = 90;
        request.setAttribute("selectedPeriod", periodDays);

        List<Map<String, Object>> topSelling = inventoryDAO.getTopSelling(5, periodDays);
        request.setAttribute("topSelling", topSelling);

        // Slow moving: use 60 days as requested
        List<Map<String, Object>> slowMoving = inventoryDAO.getSlowMoving(5, 60);
        request.setAttribute("slowMoving", slowMoving);

        // Category distribution
        request.setAttribute("stockByCategory", inventoryDAO.getStockByCategory());

        // Simple KPIs
        long totalSold = 0;
        for (long v : monthlySold) totalSold += v;
        request.setAttribute("totalSold", totalSold);

        double avgValuePerUnit = 0.0;
        try {
            double totalValue = summary.getOrDefault("totalValue", 0.0) instanceof Number
                ? ((Number) summary.getOrDefault("totalValue", 0.0)).doubleValue() : 0.0;
            long totalStock = summary.getOrDefault("totalStock", 0L) instanceof Number
                ? ((Number) summary.getOrDefault("totalStock", 0L)).longValue() : 0L;
            avgValuePerUnit = totalStock > 0 ? totalValue / totalStock : 0.0;
        } catch (Exception ignored) {}
        request.setAttribute("avgValuePerUnit", avgValuePerUnit);

        double turnoverRatePercent = 0.0;
        try {
            long totalStock = summary.getOrDefault("totalStock", 0L) instanceof Number
                ? ((Number) summary.getOrDefault("totalStock", 0L)).longValue() : 0L;
            turnoverRatePercent = totalStock > 0 ? (double) totalSold * 100.0 / (double) totalStock : 0.0;
        } catch (Exception ignored) {}
        request.setAttribute("turnoverRatePercent", turnoverRatePercent);

        request.getRequestDispatcher("/JSP/admin/admin-sales-analysis.jsp").forward(request, response);
    }
}
