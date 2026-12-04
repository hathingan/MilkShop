package vn.edu.hcmuaf.fit.project.dao.admin.product;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.admin.product.ProductVariant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductVariantDAO {
    public int insert(Connection conn, ProductVariant variant) throws SQLException {
        if (conn == null) return -1;
        String sql = "INSERT INTO product_variants " +
                     "(product_id, price, original_price, unit_cost, stock_quantity, min_stock, " +
                     "sold_count, weight, age_range, flavor, thumbnail_url) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (variant.getProductId() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, variant.getProductId());
            }
            if (variant.getPrice() == null) {
                ps.setNull(2, Types.DECIMAL);
            } else {
                ps.setDouble(2, variant.getPrice());
            }
            if (variant.getOriginalPrice() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, variant.getOriginalPrice());
            }
            if (variant.getUnitCost() == null) {
                ps.setNull(4, Types.DECIMAL);
            } else {
                ps.setDouble(4, variant.getUnitCost());
            }
            if (variant.getStockQuantity() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, variant.getStockQuantity());
            }
            ps.setInt(6, variant.getMinStock());
            if (variant.getSoldCount() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, variant.getSoldCount());
            }
            ps.setString(8, variant.getWeight());
            ps.setString(9, variant.getAgeRange());
            ps.setString(10, variant.getFlavor());
            ps.setString(11, variant.getThumbnailUrl());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public ProductVariant findById(int id) {
        String sql = "SELECT id, product_id, price, original_price, unit_cost, stock_quantity, " +
                     "min_stock, sold_count, weight, age_range, flavor, thumbnail_url " +
                     "FROM product_variants WHERE id = ?";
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

    public List<ProductVariant> findByProductId(int productId) {
        String sql = "SELECT id, product_id, price, original_price, unit_cost, stock_quantity, " +
                     "min_stock, sold_count, weight, age_range, flavor, thumbnail_url " +
                     "FROM product_variants WHERE product_id = ? ORDER BY id ASC";
        List<ProductVariant> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean belongsToProduct(Connection conn, int variantId, int productId) throws SQLException {
        if (conn == null) return false;
        String sql = "SELECT 1 FROM product_variants WHERE id = ? AND product_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean update(ProductVariant variant) {
        String sql = "UPDATE product_variants SET product_id = ?, price = ?, original_price = ?, " +
                     "unit_cost = ?, stock_quantity = ?, min_stock = ?, sold_count = ?, " +
                     "weight = ?, age_range = ?, flavor = ?, thumbnail_url = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (variant.getProductId() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, variant.getProductId());
            }
            if (variant.getPrice() == null) {
                ps.setNull(2, Types.DECIMAL);
            } else {
                ps.setDouble(2, variant.getPrice());
            }
            if (variant.getOriginalPrice() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, variant.getOriginalPrice());
            }
            if (variant.getUnitCost() == null) {
                ps.setNull(4, Types.DECIMAL);
            } else {
                ps.setDouble(4, variant.getUnitCost());
            }
            if (variant.getStockQuantity() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, variant.getStockQuantity());
            }
            ps.setInt(6, variant.getMinStock());
            if (variant.getSoldCount() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, variant.getSoldCount());
            }
            ps.setString(8, variant.getWeight());
            ps.setString(9, variant.getAgeRange());
            ps.setString(10, variant.getFlavor());
            ps.setString(11, variant.getThumbnailUrl());
            ps.setInt(12, variant.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateEditable(Connection conn, ProductVariant variant) throws SQLException {
        if (conn == null) return false;
        String sql = "UPDATE product_variants SET product_id = ?, price = ?, original_price = ?, " +
                     "unit_cost = COALESCE(?, unit_cost), weight = ?, age_range = ?, flavor = ?, thumbnail_url = ? " +
                     "WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (variant.getProductId() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, variant.getProductId());
            }
            if (variant.getPrice() == null) {
                ps.setNull(2, Types.DECIMAL);
            } else {
                ps.setDouble(2, variant.getPrice());
            }
            if (variant.getOriginalPrice() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, variant.getOriginalPrice());
            }
            if (variant.getUnitCost() == null) {
                ps.setNull(4, Types.DECIMAL);
            } else {
                ps.setDouble(4, variant.getUnitCost());
            }
            ps.setString(5, variant.getWeight());
            ps.setString(6, variant.getAgeRange());
            ps.setString(7, variant.getFlavor());
            ps.setString(8, variant.getThumbnailUrl());
            ps.setInt(9, variant.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM product_variants WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private ProductVariant mapRow(ResultSet rs) throws SQLException {
        ProductVariant variant = new ProductVariant();
        variant.setId(rs.getInt("id"));

        int productId = rs.getInt("product_id");
        if (!rs.wasNull()) variant.setProductId(productId);

        variant.setPrice(
                rs.getBigDecimal("price") != null
                        ? rs.getBigDecimal("price").doubleValue()
                        : null
        );

        variant.setOriginalPrice(
                rs.getBigDecimal("original_price") != null
                        ? rs.getBigDecimal("original_price").doubleValue()
                        : null
        );

        variant.setUnitCost(
                rs.getBigDecimal("unit_cost") != null
                        ? rs.getBigDecimal("unit_cost").doubleValue()
                        : null
        );

        Integer stockQuantity = (Integer) rs.getObject("stock_quantity");
        variant.setStockQuantity(stockQuantity);

        variant.setMinStock(rs.getInt("min_stock"));

        Integer soldCount = (Integer) rs.getObject("sold_count");
        variant.setSoldCount(soldCount);

        variant.setWeight(rs.getString("weight"));
        variant.setAgeRange(rs.getString("age_range"));
        variant.setFlavor(rs.getString("flavor"));
        variant.setThumbnailUrl(rs.getString("thumbnail_url"));
        return variant;
    }
}
