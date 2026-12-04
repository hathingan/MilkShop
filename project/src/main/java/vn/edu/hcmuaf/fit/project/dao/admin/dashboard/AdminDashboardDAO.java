package vn.edu.hcmuaf.fit.project.dao.admin.dashboard;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardDAO {

    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRevenue", queryDouble("""
                SELECT COALESCE(SUM(p.amount), 0)
                FROM payments p
                WHERE LOWER(p.payment_status) = 'completed'
                """));
        summary.put("currentMonthRevenue", queryDouble("""
                SELECT COALESCE(SUM(p.amount), 0)
                FROM payments p
                WHERE LOWER(p.payment_status) = 'completed'
                  AND p.paid_at >= DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')
                  AND p.paid_at < DATE_ADD(DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), INTERVAL 1 MONTH)
                """));
        summary.put("previousMonthRevenue", queryDouble("""
                SELECT COALESCE(SUM(p.amount), 0)
                FROM payments p
                WHERE LOWER(p.payment_status) = 'completed'
                  AND p.paid_at >= DATE_SUB(DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), INTERVAL 1 MONTH)
                  AND p.paid_at < DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')
                """));
        summary.put("activeCustomers", queryInt("""
                SELECT COUNT(*)
                FROM users
                WHERE LOWER(role) = 'customer'
                  AND COALESCE(account_locked, 0) <> 1
                """));
        summary.put("currentMonthCustomers", queryInt("""
                SELECT COUNT(*)
                FROM users
                WHERE LOWER(role) = 'customer'
                  AND COALESCE(account_locked, 0) <> 1
                  AND created_at >= DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')
                  AND created_at < DATE_ADD(DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), INTERVAL 1 MONTH)
                """));
        summary.put("previousMonthCustomers", queryInt("""
                SELECT COUNT(*)
                FROM users
                WHERE LOWER(role) = 'customer'
                  AND COALESCE(account_locked, 0) <> 1
                  AND created_at >= DATE_SUB(DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), INTERVAL 1 MONTH)
                  AND created_at < DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')
                """));
        summary.put("lowStockCount", queryInt("""
                SELECT COUNT(*)
                FROM product_variants pv
                JOIN products p ON p.id = pv.product_id
                WHERE p.is_active = 1
                  AND pv.stock_quantity > 0
                  AND pv.stock_quantity <= pv.min_stock
                """));
        summary.put("pendingOrders", queryInt("""
                SELECT COUNT(*)
                FROM orders
                WHERE LOWER(status) = 'pending'
                """));
        return summary;
    }

    public Map<Integer, double[]> getMonthlyRevenueByYear() {
        String sql = """
                SELECT YEAR(p.paid_at) AS revenue_year,
                       MONTH(p.paid_at) AS revenue_month,
                       COALESCE(SUM(p.amount), 0) AS revenue
                FROM payments p
                WHERE LOWER(p.payment_status) = 'completed'
                  AND p.paid_at IS NOT NULL
                GROUP BY YEAR(p.paid_at), MONTH(p.paid_at)
                ORDER BY revenue_year, revenue_month
                """;
        Map<Integer, double[]> revenueByYear = new LinkedHashMap<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int year = rs.getInt("revenue_year");
                int month = rs.getInt("revenue_month");
                if (year > 0 && month >= 1 && month <= 12) {
                    revenueByYear.computeIfAbsent(year, ignored -> new double[12])[month - 1] =
                            rs.getDouble("revenue");
                }
            }
        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
        }

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        revenueByYear.putIfAbsent(currentYear, new double[12]);
        return revenueByYear;
    }

    public List<Map<String, Object>> getTopProductsThisMonth(int limit) {
        String sql = """
                SELECT p.id,
                       p.name,
                       COALESCE(c.name, 'Chưa phân loại') AS category,
                       MIN(pv.thumbnail_url) AS img,
                       ROUND(SUM(oi.subtotal) / NULLIF(SUM(oi.quantity), 0), 0) AS price,
                       SUM(oi.quantity) AS sold_count
                FROM order_items oi
                JOIN orders o ON o.id = oi.order_id
                JOIN product_variants pv ON pv.id = oi.variant_id
                JOIN products p ON p.id = pv.product_id
                LEFT JOIN categories c ON c.id = p.category_id
                WHERE LOWER(o.status) <> 'cancelled'
                  AND o.created_at >= DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')
                  AND o.created_at < DATE_ADD(DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), INTERVAL 1 MONTH)
                GROUP BY p.id, p.name, c.name
                ORDER BY sold_count DESC, p.name ASC
                LIMIT ?
                """;
        List<Map<String, Object>> products = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> product = new LinkedHashMap<>();
                    product.put("id", rs.getInt("id"));
                    product.put("name", rs.getString("name"));
                    product.put("category", rs.getString("category"));
                    product.put("img", rs.getString("img"));
                    product.put("price", rs.getDouble("price"));
                    product.put("soldCount", rs.getLong("sold_count"));
                    products.add(product);
                }
            }
        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<Map<String, Object>> getRecentOrders(int limit) {
        String sql = """
                SELECT o.id,
                       o.order_code,
                       COALESCE(NULLIF(TRIM(u.full_name), ''), 'Khách hàng') AS customer_name,
                       o.final_amount,
                       LOWER(o.status) AS status,
                       o.created_at,
                       COALESCE(
                         GROUP_CONCAT(DISTINCT p.name ORDER BY p.name SEPARATOR ', '),
                         'Chưa có sản phẩm'
                       ) AS product_summary
                FROM orders o
                LEFT JOIN users u ON u.id = o.user_id
                LEFT JOIN order_items oi ON oi.order_id = o.id
                LEFT JOIN product_variants pv ON pv.id = oi.variant_id
                LEFT JOIN products p ON p.id = pv.product_id
                GROUP BY o.id, o.order_code, u.full_name, o.final_amount, o.status, o.created_at
                ORDER BY o.created_at DESC
                LIMIT ?
                """;
        List<Map<String, Object>> orders = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String customerName = rs.getString("customer_name");
                    Map<String, Object> order = new LinkedHashMap<>();
                    order.put("id", rs.getInt("id"));
                    order.put("orderCode", rs.getString("order_code"));
                    order.put("customerName", customerName);
                    order.put("initials", initials(customerName));
                    order.put("avatarBg", "#fee2e2");
                    order.put("avatarColor", "#b91c1c");
                    order.put("productSummary", rs.getString("product_summary"));
                    order.put("totalAmount", rs.getDouble("final_amount"));
                    order.put("status", rs.getString("status"));
                    order.put("createdAt", rs.getTimestamp("created_at"));
                    orders.add(order);
                }
            }
        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
        }
        return orders;
    }

    private double queryDouble(String sql) {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int queryInt(String sql) {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "KH";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
