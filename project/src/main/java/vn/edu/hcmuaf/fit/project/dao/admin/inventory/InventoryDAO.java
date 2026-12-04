package vn.edu.hcmuaf.fit.project.dao.admin.inventory;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;

import java.sql.*;
import java.util.*;

public class InventoryDAO {

    /** Danh sách tồn kho tất cả biến thể, kèm tên SP, brand, category */
    public List<Map<String, Object>> getInventoryList(String keyword, Integer categoryId,
                                                       Integer brandId, String stockFilter,
                                                       int pageSize, int offset) {
        StringBuilder sql = new StringBuilder("""
            SELECT pv.id AS variant_id, p.id AS product_id,
                   p.name AS product_name, b.name AS brand_name, c.name AS category_name,
                   pv.weight, pv.age_range, pv.flavor, pv.thumbnail_url,
                   pv.stock_quantity, pv.min_stock, pv.sold_count,
                   pv.price, pv.unit_cost
            FROM product_variants pv
            JOIN products p ON pv.product_id = p.id
            LEFT JOIN brands b ON p.brand_id = b.id
            LEFT JOIN categories c ON p.category_id = c.id
            WHERE p.is_active = 1
            """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND LOWER(p.name) LIKE LOWER(?) ");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (brandId != null) {
            sql.append(" AND p.brand_id = ? ");
            params.add(brandId);
        }
        if ("low".equals(stockFilter)) {
            sql.append(" AND pv.stock_quantity > 0 AND pv.stock_quantity <= pv.min_stock ");
        } else if ("out".equals(stockFilter)) {
            sql.append(" AND (pv.stock_quantity IS NULL OR pv.stock_quantity <= 0) ");
        } else if ("ok".equals(stockFilter)) {
            sql.append(" AND pv.stock_quantity > pv.min_stock ");
        }

        sql.append(" ORDER BY pv.stock_quantity ASC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(offset);

        return query(sql.toString(), params);
    }

    public int countInventory(String keyword, Integer categoryId, Integer brandId, String stockFilter) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) FROM product_variants pv
            JOIN products p ON pv.product_id = p.id
            LEFT JOIN brands b ON p.brand_id = b.id
            LEFT JOIN categories c ON p.category_id = c.id
            WHERE p.is_active = 1
            """);

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND LOWER(p.name) LIKE LOWER(?) ");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null) { sql.append(" AND p.category_id = ? "); params.add(categoryId); }
        if (brandId != null)     { sql.append(" AND p.brand_id = ? ");    params.add(brandId); }
        if ("low".equals(stockFilter)) {
            sql.append(" AND pv.stock_quantity > 0 AND pv.stock_quantity <= pv.min_stock ");
        } else if ("out".equals(stockFilter)) {
            sql.append(" AND (pv.stock_quantity IS NULL OR pv.stock_quantity <= 0) ");
        } else if ("ok".equals(stockFilter)) {
            sql.append(" AND pv.stock_quantity > pv.min_stock ");
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Cập nhật tồn kho thủ công (điều chỉnh) */
    public boolean adjustStock(int variantId, int newQuantity, String note, int adminUserId) {
        String updateSql = "UPDATE product_variants SET stock_quantity = ? WHERE id = ?";
        String logSql = """
            INSERT INTO inventory_transactions
              (variant_id, type, quantity, note, created_by)
            VALUES (?, 'adjust', ?, ?, ?)
            """;
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) return false;
            conn.setAutoCommit(false);

            // Lấy tồn kho cũ để tính delta
            int oldQty = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT stock_quantity FROM product_variants WHERE id = ?")) {
                ps.setInt(1, variantId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) oldQty = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, newQuantity);
                ps.setInt(2, variantId);
                ps.executeUpdate();
            }

            int delta = newQuantity - oldQty;
            try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                ps.setInt(1, variantId);
                ps.setInt(2, delta);
                ps.setString(3, note == null || note.isBlank() ? "Điều chỉnh thủ công" : note);
                ps.setInt(4, adminUserId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
        }
    }

    /** Thống kê nhanh */
    public Map<String, Object> getSummary() {
        String sql = """
            SELECT
              COUNT(*) AS total_variants,
              COALESCE(SUM(pv.stock_quantity), 0) AS total_stock,
              SUM(CASE WHEN pv.stock_quantity <= 0 OR pv.stock_quantity IS NULL THEN 1 ELSE 0 END) AS out_of_stock,
              SUM(CASE WHEN pv.stock_quantity > 0 AND pv.stock_quantity <= pv.min_stock THEN 1 ELSE 0 END) AS low_stock,
              COALESCE(SUM(pv.stock_quantity * COALESCE(pv.unit_cost, pv.price, 0)), 0) AS total_value
            FROM product_variants pv
            JOIN products p ON pv.product_id = p.id
            WHERE p.is_active = 1
            """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("totalVariants", rs.getInt("total_variants"));
                m.put("totalStock",    rs.getLong("total_stock"));
                m.put("outOfStock",    rs.getInt("out_of_stock"));
                m.put("lowStock",      rs.getInt("low_stock"));
                m.put("totalValue",    rs.getDouble("total_value"));
                return m;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return Collections.emptyMap();
    }

    /**
     * Ghi log giao dịch tồn kho loại opening_stock (dùng khi tạo sản phẩm mới có tồn kho ban đầu).
     * Dùng chung Connection để chạy trong cùng transaction với caller.
     */
    public boolean addOpeningStockTransaction(Connection conn, int variantId, int quantity,
                                               int refImportId, int createdBy, String note)
            throws SQLException {
        String sql = """
            INSERT INTO inventory_transactions
              (variant_id, type, quantity, ref_import_id, note, created_by)
            VALUES (?, 'opening_stock', ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            ps.setInt(2, quantity);
            if (refImportId > 0) ps.setInt(3, refImportId); else ps.setNull(3, java.sql.Types.INTEGER);
            if (note != null && !note.isBlank()) ps.setString(4, note); else ps.setNull(4, java.sql.Types.VARCHAR);
            ps.setInt(5, createdBy);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cảnh báo tồn kho: lấy các variant sắp hết/hết hàng (stock <= min_stock).
     * Dùng view v_low_stock đã có sẵn trong DB.
     */
    public List<Map<String, Object>> getLowStockAlerts(int limit) {
        String sql = """
            SELECT variant_id, product_name, brand_name,
                   weight, age_range, flavor,
                   stock_quantity, min_stock
            FROM v_low_stock
            LIMIT ?
            """;
        List<Object> params = new ArrayList<>();
        params.add(limit);
        return query(sql, params);
    }

    /**
     * Lịch sử nhập hàng gần đây theo từng phiếu nhập.
     */
    public List<Map<String, Object>> getRecentImportHistory(int limit, int days) {
        String sql = """
            SELECT i.id AS import_id,
                   i.import_code,
                   i.supplier,
                   i.import_date,
                   i.status AS import_status,
                   i.created_by,
                   i.total_cost,
                   COUNT(ii.id) AS item_count,
                   COALESCE(SUM(ii.quantity), 0) AS total_quantity
            FROM imports i
            LEFT JOIN import_items ii ON ii.import_id = i.id
            WHERE i.import_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
            GROUP BY i.id, i.import_code, i.supplier, i.import_date, i.status,
                     i.created_by, i.total_cost, i.created_at
            ORDER BY i.import_date DESC, i.created_at DESC, i.id DESC
            LIMIT ?
            """;
        List<Object> params = new ArrayList<>();
        params.add(days);
        params.add(limit);
        return query(sql, params);
    }

    /**
     * Chi tiết mặt hàng của một phiếu nhập.
     */
    public List<Map<String, Object>> getImportDetailItems(int importId) {
        String sql = """
            SELECT ii.id AS item_id,
                   ii.variant_id,
                   ii.quantity,
                   ii.unit_cost,
                   (ii.quantity * ii.unit_cost) AS line_total,
                   ii.expiry_date,
                   p.name AS product_name,
                   pv.weight,
                   pv.age_range,
                   pv.thumbnail_url
            FROM import_items ii
            JOIN product_variants pv ON pv.id = ii.variant_id
            JOIN products p ON p.id = pv.product_id
            WHERE ii.import_id = ?
            ORDER BY ii.id ASC
            """;
        List<Object> params = new ArrayList<>();
        params.add(importId);
        return query(sql, params);
    }

    /**
     * Tổng tồn kho theo danh mục để hiển thị dạng thanh bar.
     */
    public List<Map<String, Object>> getStockByCategory() {
        String sql = """
            SELECT c.id AS category_id,
                   c.name AS category_name,
                   COALESCE(SUM(pv.stock_quantity), 0) AS total_stock
            FROM categories c
            LEFT JOIN products p ON p.category_id = c.id AND p.is_active = 1
            LEFT JOIN product_variants pv ON pv.product_id = p.id
            GROUP BY c.id, c.name
            HAVING total_stock > 0
            ORDER BY total_stock DESC, c.name ASC
            """;
        return query(sql, Collections.emptyList());
    }

    /**
     * Gợi ý hàng sắp về / cần đặt thêm dựa trên tồn kho hiện tại và bán 90 ngày.
     */
    public List<Map<String, Object>> getRestockSuggestions(int limit) {
        String sql = """
            SELECT p.id AS product_id,
                   p.name AS product_name,
                   pv.weight,
                   pv.age_range,
                   pv.stock_quantity AS total_stock,
                   pv.min_stock,
                   COALESCE(s.sales_90, 0) AS sales_90,
                   ROUND(COALESCE(s.sales_90, 0) / 90.0, 1) AS daily_sales_rate
            FROM product_variants pv
            JOIN products p ON pv.product_id = p.id
            LEFT JOIN (
                SELECT oi.variant_id, SUM(oi.quantity) AS sales_90
                FROM order_items oi
                JOIN orders o ON o.id = oi.order_id
                WHERE o.status != 'cancelled'
                  AND o.created_at >= DATE_SUB(NOW(), INTERVAL 90 DAY)
                GROUP BY oi.variant_id
            ) s ON s.variant_id = pv.id
            WHERE p.is_active = 1
              AND pv.stock_quantity <= GREATEST(pv.min_stock * 3, 10)
            ORDER BY CASE
                       WHEN COALESCE(s.sales_90, 0) = 0 THEN 999999
                       ELSE (pv.stock_quantity / NULLIF(COALESCE(s.sales_90, 0) / 90.0, 0))
                     END ASC,
                     pv.stock_quantity ASC,
                     p.name ASC
            LIMIT ?
            """;
        List<Object> params = new ArrayList<>();
        params.add(limit);
        return query(sql, params);
    }

    /**
     * Sản phẩm bán chạy trong N ngày gần nhất.
     * Tính theo tổng quantity của order_items, loại trừ đơn cancelled.
     */
    public List<Map<String, Object>> getTopSelling(int limit, int days) {
        String sql = """
            SELECT p.id AS product_id, p.name AS product_name,
                   SUM(oi.quantity)       AS total_sold,
                   SUM(pv.stock_quantity)  AS total_stock
            FROM order_items oi
            JOIN orders o ON o.id = oi.order_id
            JOIN product_variants pv ON pv.id = oi.variant_id
            JOIN products p ON p.id = pv.product_id
            WHERE p.is_active = 1
              AND o.status != 'cancelled'
              AND o.created_at >= DATE_SUB(NOW(), INTERVAL ? DAY)
            GROUP BY p.id, p.name
            ORDER BY total_sold DESC, total_stock DESC
            LIMIT ?
            """;
        List<Object> params = new ArrayList<>();
        params.add(days);
        params.add(limit);
        return query(sql, params);
    }

        /**
         * Sản phẩm chậm luân chuyển trong 90 ngày gần nhất.
         * Tỷ lệ = stock / (sold+1) — càng cao càng chậm.
         */
    public List<Map<String, Object>> getSlowMoving(int limit) {
        return getSlowMoving(limit, 90);
    }

    /**
     * Sản phẩm chậm luân chuyển trong N ngày gần nhất.
     * Tỷ lệ = stock / (sold+1) — càng cao càng chậm.
     */
    public List<Map<String, Object>> getSlowMoving(int limit, int days) {
        String sql = """
                        SELECT p.id AS product_id, p.name AS product_name,
                                     SUM(pv.stock_quantity) AS total_stock,
                                     COALESCE(s.sales_n, 0) AS total_sold,
                                     ROUND(SUM(pv.stock_quantity) / (COALESCE(s.sales_n, 0) + 1), 1) AS stock_ratio
                        FROM products p
                        JOIN product_variants pv ON pv.product_id = p.id
                        LEFT JOIN (
                                SELECT pv2.product_id, SUM(oi.quantity) AS sales_n
                                FROM order_items oi
                                JOIN orders o ON o.id = oi.order_id
                                JOIN product_variants pv2 ON pv2.id = oi.variant_id
                                WHERE o.status != 'cancelled'
                                    AND o.created_at >= DATE_SUB(NOW(), INTERVAL ? DAY)
                                GROUP BY pv2.product_id
                        ) s ON s.product_id = p.id
                        WHERE p.is_active = 1
                            AND pv.stock_quantity > 0
                        GROUP BY p.id, p.name, s.sales_n
                        HAVING total_sold < 20 AND total_stock > 10
                        ORDER BY stock_ratio DESC, total_stock DESC
            LIMIT ?
            """;
        List<Object> params = new ArrayList<>();
        params.add(days);
        params.add(limit);
        return query(sql, params);
    }

    /**
     * Số lượng bán theo từng tháng trong năm hiện tại,
     * tính từ order_items JOIN orders (loại trừ đơn cancelled).
     * Trả về mảng 12 phần tử (index 0 = T1, index 11 = T12).
     */
    public long[] getMonthlySoldData(int year) {
        String sql = """
            SELECT MONTH(o.created_at) AS month,
                   SUM(oi.quantity)    AS sold
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.id
            WHERE o.status != 'cancelled'
              AND YEAR(o.created_at) = ?
            GROUP BY MONTH(o.created_at)
            ORDER BY month
            """;
        long[] data = new long[12];
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int month = rs.getInt("month");
                    if (month >= 1 && month <= 12) {
                        data[month - 1] = rs.getLong("sold");
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return data;
    }

    // ── helpers ──────────────────────────────────────────────────────────────
    private List<Map<String, Object>> query(String sql, List<Object> params) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= cols; i++) row.put(meta.getColumnLabel(i), rs.getObject(i));
                    results.add(row);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return results;
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
            else if (p instanceof Long) ps.setLong(i + 1, (Long) p);
            else ps.setString(i + 1, String.valueOf(p));
        }
    }
}
