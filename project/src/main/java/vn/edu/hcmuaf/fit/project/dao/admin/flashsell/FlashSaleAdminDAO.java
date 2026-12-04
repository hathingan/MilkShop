package vn.edu.hcmuaf.fit.project.dao.admin.flashsell;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FlashSaleAdminDAO {
    public boolean saveFlashSaleItems(List<FlashSaleItemInput> items) {
        if (items == null) return false;
        String selectSql = "SELECT id FROM flash_sale_items WHERE variant_id = ? LIMIT 1";
        String insertSql = "INSERT INTO flash_sale_items (variant_id, sale_price, quantity, start_time, end_time, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE flash_sale_items SET sale_price = ?, quantity = ?, start_time = ?, end_time = ?, is_active = ? " +
                "WHERE id = ?";

        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return false;
            conn.setAutoCommit(false);

            try (PreparedStatement selectPs = conn.prepareStatement(selectSql);
                 PreparedStatement insertPs = conn.prepareStatement(insertSql);
                 PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                for (FlashSaleItemInput item : items) {
                    if (item == null || item.variantId <= 0) continue;

                    Integer existingId = null;
                    selectPs.setInt(1, item.variantId);
                    try (ResultSet rs = selectPs.executeQuery()) {
                        if (rs.next()) existingId = rs.getInt(1);
                    }

                    if (existingId == null) {
                        insertPs.setInt(1, item.variantId);
                        if (item.salePrice == null) {
                            insertPs.setNull(2, java.sql.Types.DECIMAL);
                        } else {
                            insertPs.setDouble(2, item.salePrice);
                        }
                        if (item.flashStock == null) {
                            insertPs.setNull(3, java.sql.Types.INTEGER);
                        } else {
                            insertPs.setInt(3, item.flashStock);
                        }
                        if (item.startTime == null) {
                            insertPs.setNull(4, java.sql.Types.TIMESTAMP);
                        } else {
                            insertPs.setTimestamp(4, item.startTime);
                        }
                        if (item.endTime == null) {
                            insertPs.setNull(5, java.sql.Types.TIMESTAMP);
                        } else {
                            insertPs.setTimestamp(5, item.endTime);
                        }
                        insertPs.setInt(6, item.isActive);
                        insertPs.executeUpdate();
                    } else {
                        if (item.salePrice == null) {
                            updatePs.setNull(1, java.sql.Types.DECIMAL);
                        } else {
                            updatePs.setDouble(1, item.salePrice);
                        }
                        if (item.flashStock == null) {
                            updatePs.setNull(2, java.sql.Types.INTEGER);
                        } else {
                            updatePs.setInt(2, item.flashStock);
                        }
                        if (item.startTime == null) {
                            updatePs.setNull(3, java.sql.Types.TIMESTAMP);
                        } else {
                            updatePs.setTimestamp(3, item.startTime);
                        }
                        if (item.endTime == null) {
                            updatePs.setNull(4, java.sql.Types.TIMESTAMP);
                        } else {
                            updatePs.setTimestamp(4, item.endTime);
                        }
                        updatePs.setInt(5, item.isActive);
                        updatePs.setInt(6, existingId);
                        updatePs.executeUpdate();
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static class FlashSaleItemInput {
        public int variantId;
        public Double salePrice;
        public Integer flashStock;
        public java.sql.Timestamp startTime;
        public java.sql.Timestamp endTime;
        public int isActive;
        public boolean selected = false;
    }
    public List<Map<String, Object>> findFlashProducts(String keyword, Integer categoryId, Integer brandId, int pageSize, int offset) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.name AS product_name, b.name AS brand_name, ")
           .append("v.id AS variant_id, v.price, v.stock_quantity, v.thumbnail_url, ")
           .append("v.weight, v.age_range, v.flavor ")
           .append("FROM products p ")
           .append("LEFT JOIN brands b ON p.brand_id = b.id ")
           .append("LEFT JOIN categories c ON p.category_id = c.id ")
           .append("JOIN product_variants v ON v.product_id = p.id ")
           .append("WHERE p.is_active = 1 ");

        List<Object> params = new ArrayList<>();
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (!normalizedKeyword.isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE LOWER(?) ");
            params.add("%" + normalizedKeyword + "%");
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        sql.append("ORDER BY p.id DESC, v.id DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(offset);

        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    int variantId = rs.getInt("variant_id");
                    row.put("variantId", variantId);
                    row.put("img", rs.getString("thumbnail_url"));
                    row.put("name", rs.getString("product_name"));
                    row.put("brand", rs.getString("brand_name"));
                    row.put("sku", buildSku(variantId));
                    row.put("variantName", buildVariantName(
                            rs.getString("weight"),
                            rs.getString("age_range"),
                            rs.getString("flavor")
                    ));
                    row.put("quantity", rs.getInt("stock_quantity"));
                    row.put("price", rs.getDouble("price"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public int countFlashProducts(String keyword, Integer categoryId, Integer brandId) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) ")
           .append("FROM products p ")
           .append("LEFT JOIN brands b ON p.brand_id = b.id ")
           .append("LEFT JOIN categories c ON p.category_id = c.id ")
           .append("JOIN product_variants v ON v.product_id = p.id ")
           .append("WHERE p.is_active = 1 ");

        List<Object> params = new ArrayList<>();
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (!normalizedKeyword.isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE LOWER(?) ");
            params.add("%" + normalizedKeyword + "%");
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Map<String, Object>> findCampaignItems() {
        String sql = "SELECT p.name AS product_name, v.id AS variant_id, v.thumbnail_url, " +
                "COALESCE(v.original_price, v.price) AS original_price, " +
                "f.sale_price, f.quantity, f.is_active, " +
                "v.weight, v.age_range, v.flavor " +
                "FROM flash_sale_items f " +
                "JOIN product_variants v ON f.variant_id = v.id " +
                "JOIN products p ON v.product_id = p.id " +
                "WHERE p.is_active = 1 " +
                "ORDER BY f.id DESC";

        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                int variantId = rs.getInt("variant_id");
                row.put("variantId", variantId);
                row.put("img", rs.getString("thumbnail_url"));
                row.put("name", rs.getString("product_name"));
                row.put("variantSku", buildSku(variantId));
                row.put("originalPrice", rs.getDouble("original_price"));
                row.put("flashPrice", rs.getObject("sale_price"));
                row.put("flashStock", rs.getObject("quantity"));
                row.put("limitPerOrder", "");
                row.put("variantName", buildVariantName(
                        rs.getString("weight"),
                        rs.getString("age_range"),
                        rs.getString("flavor")
                ));
                row.put("isActive", rs.getInt("is_active"));
                results.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    private void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object param = params.get(i);
            int index = i + 1;
            if (param instanceof Integer) {
                ps.setInt(index, (Integer) param);
            } else {
                ps.setString(index, String.valueOf(param));
            }
        }
    }

    private String buildSku(int variantId) {
        return "V" + variantId;
    }

    private String buildVariantName(String weight, String ageRange, String flavor) {
        List<String> parts = new ArrayList<>();
        if (weight != null && !weight.isBlank()) parts.add(weight);
        if (ageRange != null && !ageRange.isBlank()) parts.add(ageRange);
        if (flavor != null && !flavor.isBlank()) parts.add(flavor);
        return parts.isEmpty() ? "Biến thể" : String.join(" - ", parts);
    }

    /**
     * Lấy toàn bộ danh sách flash sale items hiện có (kể cả hết hạn),
     * kèm thông tin sản phẩm, giá, thời gian, trạng thái.
     */
    public List<Map<String, Object>> getActiveFlashItems() {
        String sql =
            "SELECT f.id, f.variant_id, f.sale_price, f.quantity, f.sold_count, " +
            "       f.start_time, f.end_time, f.is_active, " +
            "       p.name AS product_name, v.thumbnail_url, " +
            "       COALESCE(v.original_price, v.price) AS original_price, " +
            "       v.price AS current_price, " +
            "       v.weight, v.age_range, v.flavor, " +
            "       b.name AS brand_name " +
            "FROM flash_sale_items f " +
            "JOIN product_variants v ON f.variant_id = v.id " +
            "JOIN products p ON v.product_id = p.id " +
            "LEFT JOIN brands b ON p.brand_id = b.id " +
            "WHERE p.is_active = 1 " +
            "ORDER BY f.is_active DESC, f.end_time DESC";

        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id",           rs.getInt("id"));
                row.put("variantId",    rs.getInt("variant_id"));
                row.put("img",          rs.getString("thumbnail_url"));
                row.put("name",         rs.getString("product_name"));
                row.put("brand",        rs.getString("brand_name"));
                row.put("sku",          buildSku(rs.getInt("variant_id")));
                row.put("variantName",  buildVariantName(
                        rs.getString("weight"),
                        rs.getString("age_range"),
                        rs.getString("flavor")));
                
                // Lấy giá gốc (ưu tiên original_price, nếu NULL thì dùng price)
                double orig = rs.getDouble("original_price");
                if (orig == 0) {
                    orig = rs.getDouble("current_price");
                }
                row.put("originalPrice", orig);
                
                row.put("salePrice",    rs.getObject("sale_price"));
                row.put("quantity",     rs.getObject("quantity"));
                row.put("soldCount",    rs.getInt("sold_count"));
                row.put("startTime",    rs.getTimestamp("start_time"));
                row.put("endTime",      rs.getTimestamp("end_time"));
                row.put("isActive",     rs.getInt("is_active"));

                // Tính % giảm giá
                Object salePriceObj = rs.getObject("sale_price");
                int discount = 0;
                if (salePriceObj != null && orig > 0) {
                    double sale = ((Number) salePriceObj).doubleValue();
                    if (sale < orig) {
                        discount = (int) Math.round((1 - sale / orig) * 100);
                    }
                }
                row.put("discountPct", discount);
                
                // Debug log
                System.out.println("DEBUG Flash Sale: " + rs.getString("product_name") + 
                    " | Orig: " + orig + " | Sale: " + salePriceObj + " | Discount: " + discount + "%");

                // Tính trạng thái hiển thị - CHỈ 2 TRẠNG THÁI
                java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
                java.sql.Timestamp end   = rs.getTimestamp("end_time");
                int isActive = rs.getInt("is_active");
                String statusLabel;
                
                // Nếu is_active = 0 hoặc đã hết hạn → "Đã kết thúc"
                // Ngược lại → "Đang chạy"
                if (isActive == 0 || (end != null && end.before(now))) {
                    statusLabel = "ended";
                } else {
                    statusLabel = "active";
                }
                row.put("statusLabel", statusLabel);
                results.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }
}
