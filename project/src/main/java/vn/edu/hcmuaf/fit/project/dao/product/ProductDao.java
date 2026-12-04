package vn.edu.hcmuaf.fit.project.dao.product;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;
import vn.edu.hcmuaf.fit.project.model.product.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    /**
     * SELECT_BASE: lấy sản phẩm JOIN với variant rẻ nhất (giá thấp nhất).
     * Schema mới: bảng products không còn current_price/thumbnail_url/stock_quantity...
     * Tất cả thông tin giá/ảnh/tồn kho đều nằm trong product_variants.
     */
    private static final String SELECT_BASE =
            "SELECT p.id, p.name, p.slug, p.description, " +
            "b.name AS brand_name,b.origin, c.name AS category_name, c.slug AS category_slug, " +
            "v.id AS variant_id, " +
            "v.price AS current_price, v.original_price, v.stock_quantity, v.sold_count, " +
            "v.thumbnail_url, v.age_range, v.weight, v.flavor " +
            "FROM products p " +
            "LEFT JOIN brands b ON p.brand_id = b.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "LEFT JOIN product_variants v ON v.id = (" +
            "  SELECT id FROM product_variants WHERE product_id = p.id ORDER BY price ASC LIMIT 1" +
            ") ";

    // Danh sách sản phẩm mới
    public List<Product> getNewProduct() {
        String sql = SELECT_BASE + "WHERE p.is_active = 1 ORDER BY p.id DESC LIMIT 20";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> getNewProduct(int pageSize, int offset) {
        String sql = SELECT_BASE + "WHERE p.is_active = 1 ORDER BY p.id DESC LIMIT ? OFFSET ?";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getNewProductCount() {
        String sql = "SELECT COUNT(*) FROM products p WHERE p.is_active = 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Flash sale theo schema mới:
     * flash_sale_items (variant_id, sale_price, quantity, sold_count, start_time, end_time, is_active)
     * Lọc is_active = 1, lọc theo thời gian nếu start_time/end_time đã được set.
     * Nếu chưa set thời gian → hiển thị tất cả item đang active.
     */
    public List<Product> getFlashSaleProduct() {
        String sql =
            "SELECT p.id, p.name, p.slug, p.description, " +
            "b.name AS brand_name,b.origin, c.name AS category_name, c.slug AS category_slug, " +
            "v.id AS variant_id, " +
            "f.sale_price AS current_price, v.price AS original_price, " +
            "f.quantity AS stock_quantity, f.sold_count, f.end_time, " +
            "v.thumbnail_url, v.age_range, v.weight, v.flavor " +
            "FROM flash_sale_items f " +
            "JOIN product_variants v ON f.variant_id = v.id " +
            "JOIN products p ON v.product_id = p.id " +
            "LEFT JOIN brands b ON p.brand_id = b.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "WHERE p.is_active = 1 AND f.is_active = 1 AND f.sale_price IS NOT NULL " +
            "AND (f.start_time IS NULL OR f.start_time <= NOW()) " +
            "AND (f.end_time IS NULL OR f.end_time >= NOW()) " +
            "ORDER BY f.sold_count DESC LIMIT 10";

        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = mapRow(rs);
                // Set end_time để JSP hiển thị countdown
                try {
                    Timestamp endTime = rs.getTimestamp("end_time");
                    if (endTime != null) p.setEndTime(endTime);
                } catch (SQLException ignored) {}
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    // Sữa người lớn
    public List<Product> getAdultMilkProduct() {
        String sql = SELECT_BASE + "WHERE p.is_active = 1 AND c.slug = 'sua-cho-nguoi-lon' LIMIT 10";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> getAdultMilkProduct(int pageSize, int offset) {
        String sql = SELECT_BASE + "WHERE p.is_active = 1 AND c.slug = 'sua-cho-nguoi-lon' ORDER BY p.id DESC LIMIT ? OFFSET ?";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getAdultMilkProductCount() {
        String sql = "SELECT COUNT(*) FROM products p " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.is_active = 1 AND c.slug = 'sua-cho-nguoi-lon'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product(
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

        try {
            int variantId = rs.getInt("variant_id");
            if (!rs.wasNull()) p.setVariantId(variantId);
        } catch (SQLException ignored) {}

        String slug = rs.getString("slug");
        if (slug != null) p.setSlug(slug);

        String categorySlug = rs.getString("category_slug");
        if (categorySlug != null) p.setCategorySlug(categorySlug);

        // Lấy thông tin đặc tính từ variant trực tiếp (không còn JSON specs)
        String ageRange = rs.getString("age_range");
        if (ageRange != null) p.setAge(ageRange);

        String weight = rs.getString("weight");
        if (weight != null) p.setWeight(weight);

        String flavor = rs.getString("flavor");
        if (flavor != null) p.setFlavor(flavor);

        // Description từ bảng products
        String description = rs.getString("description");
        p.setDescription(description != null && !description.isEmpty()
                ? description
                : "Mô tả sản phẩm đang cập nhật...");

        return p;
    }

    // Lấy sản phẩm theo id
    public Product getProductById(int id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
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

    public Product getProductBySlug(String slug) {
        String sql = SELECT_BASE + "WHERE p.slug = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, slug);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Lấy product theo variant_id (dùng khi load giỏ hàng từ DB).
     */
    public Product getProductByVariantId(int variantId) {
        String sql = "SELECT p.id, p.name, p.slug, p.description, " +
                "b.name AS brand_name, c.name AS category_name, c.slug AS category_slug, " +
                "v.id AS variant_id, " +
                "v.price AS current_price, v.original_price, v.stock_quantity, v.sold_count, " +
                "v.thumbnail_url, v.age_range, v.weight, v.flavor " +
                "FROM product_variants v " +
                "JOIN products p ON p.id = v.product_id " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE v.id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Kiểm tra variant có đang trong flash sale active không.
     * Trả về FlashSaleInfo (sale_price, end_time, quantity, sold_count) hoặc null.
     */
    public FlashSaleInfo getActiveFlashSale(int variantId) {
        String sql = "SELECT f.id, f.sale_price, f.quantity, f.sold_count, f.end_time " +
                     "FROM flash_sale_items f " +
                     "WHERE f.variant_id = ? AND f.is_active = 1 " +
                     "AND f.sale_price IS NOT NULL " +
                     "AND (f.start_time IS NULL OR f.start_time <= NOW()) " +
                     "AND (f.end_time IS NULL OR f.end_time >= NOW()) " +
                     "LIMIT 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    FlashSaleInfo info = new FlashSaleInfo();
                    info.flashSaleItemId = rs.getInt("id");
                    info.salePrice = rs.getDouble("sale_price");
                    info.quantity = rs.getInt("quantity");
                    info.soldCount = rs.getInt("sold_count");
                    info.endTime = rs.getTimestamp("end_time");
                    return info;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Thông tin flash sale cho 1 variant. */
    public static class FlashSaleInfo {
        public int flashSaleItemId;
        public double salePrice;
        public int quantity;
        public int soldCount;
        public java.sql.Timestamp endTime;
    }

    /** Danh sách sản phẩm cho admin (chọn trong đơn), giới hạn 500 */
    public List<Product> getProductsForAdminPicker() {
        String sql = SELECT_BASE + "WHERE p.is_active = 1 ORDER BY p.name ASC LIMIT 500";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tất cả sản phẩm (có sort)
    public List<Product> getAllProducts(String sort, int pageSize, int offset) {
        String order = buildOrder(sort);
        String sql = SELECT_BASE + "WHERE p.is_active = 1 " + order + " LIMIT ? OFFSET ?";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getAllProductsCount() {
        String sql = "SELECT COUNT(*) FROM products p WHERE p.is_active = 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Lọc theo category slug
    public List<Product> getProductsByCategory(String categorySlug, String sort, int pageSize, int offset) {
        String order = buildOrder(sort);
        String sql = SELECT_BASE + "WHERE p.is_active = 1 AND c.slug = ? " + order + " LIMIT ? OFFSET ?";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorySlug);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getProductsByCategoryCount(String categorySlug) {
        String sql = "SELECT COUNT(*) FROM products p " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.is_active = 1 AND c.slug = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorySlug);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Lọc theo brand slug
    public List<Product> getProductsByBrand(String brandSlug, String sort, int pageSize, int offset) {
        String order = buildOrder(sort);
        String sql = SELECT_BASE + "WHERE p.is_active = 1 AND b.slug = ? " + order + " LIMIT ? OFFSET ?";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brandSlug);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getProductsByBrandCount(String brandSlug) {
        String sql = "SELECT COUNT(*) FROM products p " +
                     "LEFT JOIN brands b ON p.brand_id = b.id " +
                     "WHERE p.is_active = 1 AND b.slug = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brandSlug);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Product> searchProducts(String keyword, String sort, int pageSize, int offset) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (normalizedKeyword.isEmpty()) {
            return new ArrayList<>();
        }

        String order = buildOrder(sort);
        String sql = SELECT_BASE +
                "WHERE p.is_active = 1 AND (LOWER(p.name) LIKE LOWER(?) OR LOWER(b.name) LIKE LOWER(?)) " +
                order + " LIMIT ? OFFSET ?";

        String likeKeyword = "%" + normalizedKeyword + "%";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, likeKeyword);
            ps.setString(2, likeKeyword);
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int searchProductsCount(String keyword) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (normalizedKeyword.isEmpty()) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM products p " +
                     "LEFT JOIN brands b ON p.brand_id = b.id " +
                     "WHERE p.is_active = 1 AND (LOWER(p.name) LIKE LOWER(?) OR LOWER(b.name) LIKE LOWER(?))";

        String likeKeyword = "%" + normalizedKeyword + "%";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, likeKeyword);
            ps.setString(2, likeKeyword);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Wrapper để tương thích code cũ
    public List<Product> getAllProducts(String sort) {
        return getAllProducts(sort, 40, 0);
    }

    public List<Product> getProductsByCategory(String categorySlug, String sort) {
        return getProductsByCategory(categorySlug, sort, 40, 0);
    }

    public List<Product> getProductsByBrand(String brandSlug, String sort) {
        return getProductsByBrand(brandSlug, sort, 40, 0);
    }

    public List<Product> searchProducts(String keyword, String sort) {
        return searchProducts(keyword, sort, 40, 0);
    }

    private String buildOrder(String sort) {
        if (sort == null) return "ORDER BY p.id DESC";
        return switch (sort) {
            case "bestseller" -> "ORDER BY v.sold_count DESC";
            case "price_asc"  -> "ORDER BY v.price ASC";
            case "price_desc" -> "ORDER BY v.price DESC";
            default           -> "ORDER BY p.id DESC";
        };
    }

    public List<Product> getRelatedProducts(String categoryName) {
         if (categoryName == null) return new ArrayList<>();
         String sql = SELECT_BASE + "WHERE c.name = ? AND p.is_active = 1 ORDER BY RAND() LIMIT 4";
         List<Product> list = new ArrayList<>();
         try (Connection conn = DBConnect.getConnection();
              PreparedStatement ps = conn.prepareStatement(sql)) {
             ps.setString(1, categoryName);
             try (ResultSet rs = ps.executeQuery()) {
                 while (rs.next()) {
                     list.add(mapRow(rs));
                 }
             }
         } catch (SQLException e) {
             e.printStackTrace();
         }
         return list;
    }
}