package vn.edu.hcmuaf.fit.project.controller.admin.inventory;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.dao.admin.inventory.InventoryDAO;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet(name = "InventoryDashboard", value = "/admin/inventory-overview")
public class InventoryDashboard extends HttpServlet {

    private final transient InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra quyền admin
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("auth") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("auth");
        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("admin")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
            return;
        }

        // 1. KPI summary
        Map<String, Object> summary = inventoryDAO.getSummary();
        request.setAttribute("summary", summary);

        // Tổng giá trị định dạng "X,X tỷ đ" hoặc "X,X tr đ"
        double totalValue = summary.containsKey("totalValue")
                ? ((Number) summary.get("totalValue")).doubleValue() : 0;
        request.setAttribute("totalValueFormatted", formatCurrency(totalValue));

        // 2. Cảnh báo tồn kho (top 8)
        List<Map<String, Object>> lowStockAlerts = inventoryDAO.getLowStockAlerts(8);
        request.setAttribute("lowStockAlerts", lowStockAlerts);

        // 3. Lịch sử nhập hàng gần đây (lấy tối đa 20 records trong 7 ngày qua)
        List<Map<String, Object>> recentImports = inventoryDAO.getRecentImportHistory(20, 7);
        request.setAttribute("recentImports", enrichRecentImports(recentImports));
        request.setAttribute("recentImportWindowLabel", "7 ngày qua");

        // 4. Tồn kho theo danh mục
        List<Map<String, Object>> stockByCategory = inventoryDAO.getStockByCategory();
        request.setAttribute("stockByCategory", addCategoryBarPercent(stockByCategory));

        // 5. Hàng sắp về & cần đặt thêm
        List<Map<String, Object>> restockSuggestions = inventoryDAO.getRestockSuggestions(4);
        request.setAttribute("restockSuggestions", enrichRestockSuggestions(restockSuggestions));

        request.getRequestDispatcher("/JSP/admin/admin-inventory-overview.jsp")
               .forward(request, response);
    }

    /** Định dạng giá trị tiền: tỷ / triệu / nghìn */
    private String formatCurrency(double value) {
        if (value >= 1_000_000_000) {
            return String.format("%.1f tỷ đ", value / 1_000_000_000);
        } else if (value >= 1_000_000) {
            return String.format("%.0f tr đ", value / 1_000_000);
        } else if (value >= 1_000) {
            return String.format("%.0f nghìn đ", value / 1_000);
        }
        return String.format("%.0f đ", value);
    }

    private List<Map<String, Object>> enrichRecentImports(List<Map<String, Object>> imports) {
        List<Map<String, Object>> enriched = new ArrayList<>();
        for (Map<String, Object> row : imports) {
            row.put("importStatusLabel", translateImportStatus(String.valueOf(row.get("import_status"))));
            row.put("importStatusClass", importStatusClass(String.valueOf(row.get("import_status"))));
            row.put("items", inventoryDAO.getImportDetailItems(numberValue(row.get("import_id")).intValue()));
            enriched.add(row);
        }
        return enriched;
    }

    private Number numberValue(Object value) {
        return value instanceof Number ? (Number) value : 0;
    }

    private List<Map<String, Object>> addCategoryBarPercent(List<Map<String, Object>> categories) {
        long max = 0L;
        for (Map<String, Object> row : categories) {
            long total = row.get("total_stock") != null ? ((Number) row.get("total_stock")).longValue() : 0L;
            max = Math.max(max, total);
        }
        for (Map<String, Object> row : categories) {
            long total = row.get("total_stock") != null ? ((Number) row.get("total_stock")).longValue() : 0L;
            int percent = max == 0 ? 0 : (int) Math.round(total * 100.0 / max);
            row.put("barPercent", percent);
        }
        return categories;
    }

    private List<Map<String, Object>> enrichRestockSuggestions(List<Map<String, Object>> suggestions) {
        for (Map<String, Object> row : suggestions) {
            long stock = row.get("total_stock") != null ? ((Number) row.get("total_stock")).longValue() : 0L;
            double dailyRate = row.get("daily_sales_rate") != null ? ((Number) row.get("daily_sales_rate")).doubleValue() : 0.0;
            long daysRemaining = dailyRate <= 0 ? Long.MAX_VALUE : Math.max(1L, Math.round(stock / dailyRate));

            row.put("dailySalesLabel", String.format(Locale.US, "%.1f hộp", dailyRate));
            row.put("remainingLabel", stock <= 0 ? "Hết rồi" : dailyRate <= 0 ? "~14+ ngày" : "~" + daysRemaining + " ngày");
            row.put("statusLabel", stock <= 0 ? "Hết hàng" : (daysRemaining <= 3 ? "Sắp hết" : "Cần đặt thêm"));
            row.put("statusClass", stock <= 0 ? "danger" : (daysRemaining <= 3 ? "warning" : "neutral"));
            row.put("actionLabel", stock <= 0 ? "Đặt ngay" : "Đặt thêm");
            row.put("actionClass", stock <= 0 ? "danger" : "secondary");
        }
        return suggestions;
    }

    private String translateImportStatus(String status) {
        if (status == null) return "Chờ duyệt";
        return switch (status.toLowerCase(Locale.ROOT)) {
            case "confirmed" -> "Đã nhận";
            case "cancelled" -> "Đã hủy";
            default -> "Chờ duyệt";
        };
    }

    private String importStatusClass(String status) {
        if (status == null) return "neutral";
        return switch (status.toLowerCase(Locale.ROOT)) {
            case "confirmed" -> "success";
            case "cancelled" -> "danger";
            default -> "warning";
        };
    }
}
