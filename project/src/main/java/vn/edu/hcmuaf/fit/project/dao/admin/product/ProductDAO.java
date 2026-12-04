package vn.edu.hcmuaf.fit.project.dao.admin.product;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.admin.product.Product;

import java.sql.*;

public class ProductDAO {
    private static final int LOW_STOCK_THRESHOLD = 5;

    private static final String ADMIN_SELECT_BASE =
            "SELECT p.id, p.name, p.slug, p.description, " +
            "b.name AS brand_name, b.origin, c.name AS category_name, " +
            "v.id AS variant_id, v.price AS current_price, v.original_price, " +
            "v.stock_quantity, v.sold_count, v.thumbnail_url " +
            "FROM products p " +
            "LEFT JOIN brands b ON p.brand_id = b.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "LEFT JOIN product_variants v ON v.id = (" +
            "  SELECT id FROM product_variants WHERE product_id = p.id ORDER BY price ASC LIMIT 1" +
            ") ";
    public int insert(Connection conn, Product product) throws SQLException {
        if (conn == null) return -1;
        String sql = "INSERT INTO products (name, slug, category_id, brand_id, description, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getSlug());
            if (product.getCategoryId() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, product.getCategoryId());
            }
            if (product.getBrandId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, product.getBrandId());
            }
            ps.setString(5, product.getDescription());
            ps.setInt(6, product.getIsActive());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Product findById(int id) {
        String sql = "SELECT id, name, slug, category_id, brand_id, description, is_active, created_at " +
                     "FROM products WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Product product) {
        String sql = "UPDATE products SET name = ?, slug = ?, category_id = ?, brand_id = ?, " +
                     "description = ?, is_active = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getSlug());
            if (product.getCategoryId() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, product.getCategoryId());
            }
            if (product.getBrandId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, product.getBrandId());
            }
            ps.setString(5, product.getDescription());
            ps.setInt(6, product.getIsActive());
            ps.setInt(7, product.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Connection conn, Product product) throws SQLException {
        if (conn == null) return false;
        String sql = "UPDATE products SET name = ?, slug = ?, category_id = ?, brand_id = ?, " +
                     "description = ?, is_active = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getSlug());
            if (product.getCategoryId() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, product.getCategoryId());
            }
            if (product.getBrandId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, product.getBrandId());
            }
            ps.setString(5, product.getDescription());
            ps.setInt(6, product.getIsActive());
            ps.setInt(7, product.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) {
        String sql = "UPDATE products SET is_active = 0 WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public java.util.List<vn.edu.hcmuaf.fit.project.model.product.Product> findFilteredProducts(
            String keyword, Integer categoryId, String status, int pageSize, int offset) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        String normalizedStatus = normalizeStatus(status);

        StringBuilder sql = new StringBuilder();
        sql.append(ADMIN_SELECT_BASE).append("WHERE p.is_active = 1 ");

        java.util.List<Object> params = new java.util.ArrayList<>();
        if (!normalizedKeyword.isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE LOWER(?) ");
            params.add("%" + normalizedKeyword + "%");
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        appendStatusFilter(sql, params, normalizedStatus);

        sql.append("ORDER BY p.id DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(offset);

        java.util.List<vn.edu.hcmuaf.fit.project.model.product.Product> list = new java.util.ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapListRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countFilteredProducts(String keyword, Integer categoryId, String status) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        String normalizedStatus = normalizeStatus(status);

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM products p ")
                .append("LEFT JOIN brands b ON p.brand_id = b.id ")
                .append("LEFT JOIN categories c ON p.category_id = c.id ")
                .append("LEFT JOIN product_variants v ON v.id = (")
                .append("  SELECT id FROM product_variants WHERE product_id = p.id ORDER BY price ASC LIMIT 1")
                .append(") ")
                .append("WHERE p.is_active = 1 ");

        java.util.List<Object> params = new java.util.ArrayList<>();
        if (!normalizedKeyword.isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE LOWER(?) ");
            params.add("%" + normalizedKeyword + "%");
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        appendStatusFilter(sql, params, normalizedStatus);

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

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setSlug(rs.getString("slug"));

        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) product.setCategoryId(categoryId);

        int brandId = rs.getInt("brand_id");
        if (!rs.wasNull()) product.setBrandId(brandId);

        product.setDescription(rs.getString("description"));
        product.setIsActive(rs.getInt("is_active"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        return product;
    }

    private vn.edu.hcmuaf.fit.project.model.product.Product mapListRow(ResultSet rs) throws SQLException {
        vn.edu.hcmuaf.fit.project.model.product.Product product =
                new vn.edu.hcmuaf.fit.project.model.product.Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("current_price"),
                        rs.getDouble("original_price"),
                        rs.getString("thumbnail_url"),
                        rs.getString("brand_name"),
                        rs.getString("origin"),
                        rs.getString("category_name"),
                        rs.getInt("stock_quantity"),
                        rs.getInt("sold_count")
                );

        String slug = rs.getString("slug");
        if (slug != null) product.setSlug(slug);

        String description = rs.getString("description");
        product.setDescription(description != null && !description.isEmpty()
                ? description
                : "Mô tả sản phẩm đang cập nhật...");

        return product;
    }

    private void bindParams(PreparedStatement ps, java.util.List<Object> params) throws SQLException {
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

    private String normalizeStatus(String status) {
        if (status == null) return null;
        String normalized = status.trim().toLowerCase();
        return switch (normalized) {
            case "in_stock", "low_stock", "out_stock" -> normalized;
            default -> null;
        };
    }

    private void appendStatusFilter(StringBuilder sql, java.util.List<Object> params, String status) {
        if (status == null || status.isEmpty()) return;
        switch (status) {
            case "in_stock" -> {
                sql.append("AND COALESCE(v.stock_quantity, 0) > ? ");
                params.add(LOW_STOCK_THRESHOLD);
            }
            case "low_stock" -> {
                sql.append("AND COALESCE(v.stock_quantity, 0) > 0 AND COALESCE(v.stock_quantity, 0) <= ? ");
                params.add(LOW_STOCK_THRESHOLD);
            }
            case "out_stock" -> sql.append("AND COALESCE(v.stock_quantity, 0) <= 0 ");
            default -> { }
        }
    }

//    private void appendStatusFilter(StringBuilder sql, java.util.List<Object> params, String status) {
//        if (status == null || status.isEmpty()) return;
//        switch (status) {
//            case "in_stock" -> sql.append("AND COALESCE(v.stock_quantity, 0) > 0 ");
//            case "low_stock" -> {
//                sql.append("AND COALESCE(v.stock_quantity, 0) > 0 AND COALESCE(v.stock_quantity, 0) <= ? ");
//                params.add(LOW_STOCK_THRESHOLD);
//            }
//            case "out_stock" -> sql.append("AND COALESCE(v.stock_quantity, 0) = 0 ");
//            default -> { }
//        }
//    }
}


