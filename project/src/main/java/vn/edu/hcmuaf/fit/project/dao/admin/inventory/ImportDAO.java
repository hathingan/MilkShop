package vn.edu.hcmuaf.fit.project.dao.admin.inventory;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.admin.inventory.Import;
import vn.edu.hcmuaf.fit.project.model.admin.inventory.ImportItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ImportDAO {

    public int saveImport(Import imp, List<ImportItem> items, boolean confirm) throws SQLException {
        if (imp == null || items == null || items.isEmpty()) return -1;
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) return -1;
            conn.setAutoCommit(false);

            for (ImportItem item : items) {
                if (!variantExists(conn, item.getVariantId())) {
                    throw new SQLException("Variant khong ton tai: " + item.getVariantId());
                }
            }

            imp.setStatus("draft");
            if (imp.getImportCode() == null || imp.getImportCode().isBlank()
                    || importCodeExists(conn, imp.getImportCode())) {
                imp.setImportCode(generateNextImportCode(conn));
            }

            int importId = createImport(conn, imp);
            if (importId <= 0) {
                throw new SQLException("Khong tao duoc phieu nhap");
            }

            for (ImportItem item : items) {
                item.setImportId(importId);
            }
            createImportItems(conn, items);

            if (confirm) {
                for (ImportItem item : items) {
                    increaseStock(conn, item.getVariantId(), item.getQuantity(), item.getUnitCost());
                    addImportTransaction(conn, item.getVariantId(), item.getQuantity(), importId,
                            imp.getNote(), imp.getCreatedBy());
                }
                markConfirmed(conn, importId);
            }

            conn.commit();
            return importId;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } finally {
                    conn.close();
                }
            }
        }
    }

    public String generateNextImportCode() {
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return fallbackImportCode();
            return generateNextImportCode(conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return fallbackImportCode();
        }
    }

    public String generateNextImportCode(Connection conn) throws SQLException {
        String prefix = "PN-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = """
            SELECT import_code
            FROM imports
            WHERE import_code LIKE ?
            ORDER BY import_code DESC
            LIMIT 1
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next()) {
                    String code = rs.getString("import_code");
                    int dash = code == null ? -1 : code.lastIndexOf('-');
                    if (dash >= 0 && dash + 1 < code.length()) {
                        try {
                            next = Integer.parseInt(code.substring(dash + 1)) + 1;
                        } catch (NumberFormatException ignored) {
                            next = 1;
                        }
                    }
                }
                return prefix + String.format("%02d", next);
            }
        }
    }

    public int createImport(Import imp) {
        try (Connection conn = DBConnect.getConnection()) {
            return createImport(conn, imp);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public int createImport(Connection conn, Import imp) throws SQLException {
        if (conn == null) return -1;
        String sql = "INSERT INTO imports (import_code, supplier, import_date, total_cost, status, note, created_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindImport(ps, imp);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public int createImportItem(ImportItem item) {
        String sql = "INSERT INTO import_items (import_id, variant_id, quantity, unit_cost, expiry_date) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindImportItem(ps, item);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean createImportItems(List<ImportItem> items) {
        try (Connection conn = DBConnect.getConnection()) {
            return createImportItems(conn, items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean createImportItems(Connection conn, List<ImportItem> items) throws SQLException {
        if (conn == null || items == null || items.isEmpty()) return false;
        String sql = "INSERT INTO import_items (import_id, variant_id, quantity, unit_cost, expiry_date) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (ImportItem item : items) {
                bindImportItem(ps, item);
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            return results.length == items.size();
        }
    }

    public Import getImportById(int id) {
        String sql = "SELECT id, import_code, supplier, import_date, total_cost, status, note, created_by, created_at " +
                     "FROM imports WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapImport(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<ImportItem> getImportItemsByImportId(int importId) {
        String sql = "SELECT id, import_id, variant_id, quantity, unit_cost, expiry_date " +
                     "FROM import_items WHERE import_id = ? ORDER BY id ASC";
        List<ImportItem> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, importId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapImportItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateImport(Import imp) {
        try (Connection conn = DBConnect.getConnection()) {
            return updateImport(conn, imp);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateImport(Connection conn, Import imp) throws SQLException {
        String sql = "UPDATE imports SET import_code = ?, supplier = ?, import_date = ?, total_cost = ?, " +
                     "status = ?, note = ?, created_by = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindImport(ps, imp);
            ps.setInt(8, imp.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int importId, String status) {
        String sql = "UPDATE imports SET status = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, importId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean confirmImport(int importId) {
        return updateStatus(importId, "confirmed");
    }

    public String getStatusForUpdate(Connection conn, int importId) throws SQLException {
        String sql = "SELECT status FROM imports WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, importId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("status") : null;
            }
        }
    }

    public void deleteImportItems(Connection conn, int importId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM import_items WHERE import_id = ?")) {
            ps.setInt(1, importId);
            ps.executeUpdate();
        }
    }

    public boolean variantExists(Connection conn, int variantId) throws SQLException {
        String sql = """
            SELECT 1
            FROM product_variants pv
            JOIN products p ON p.id = pv.product_id
            WHERE pv.id = ? AND p.is_active = 1
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean markConfirmed(Connection conn, int importId) throws SQLException {
        String sql = "UPDATE imports SET status = 'confirmed' WHERE id = ? AND status = 'draft'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, importId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean increaseStock(Connection conn, int variantId, int quantity, double unitCost) throws SQLException {
        String sql = """
            UPDATE product_variants
            SET stock_quantity = COALESCE(stock_quantity, 0) + ?,
                unit_cost = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setDouble(2, unitCost);
            ps.setInt(3, variantId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean addImportTransaction(Connection conn, int variantId, int quantity, int importId,
                                        String note, Integer createdBy) throws SQLException {
        String sql = """
            INSERT INTO inventory_transactions
              (variant_id, type, quantity, ref_import_id, note, created_by)
            VALUES (?, 'import', ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            ps.setInt(2, quantity);
            ps.setInt(3, importId);
            if (note == null || note.isBlank()) ps.setString(4, "Nhập hàng"); else ps.setString(4, note);
            if (createdBy == null || createdBy <= 0) ps.setNull(5, Types.INTEGER); else ps.setInt(5, createdBy);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Map<String, Object>> searchVariants(String keyword, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 30));
        StringBuilder sql = new StringBuilder("""
            SELECT pv.id AS variantId,
                   CONCAT('VAR-', pv.id) AS sku,
                   p.name AS productName,
                   b.name AS brandName,
                   c.name AS categoryName,
                   pv.weight,
                   pv.age_range AS ageRange,
                   pv.flavor,
                   pv.thumbnail_url AS thumbnailUrl,
                   COALESCE(pv.stock_quantity, 0) AS stockQuantity,
                   pv.min_stock AS minStock,
                   pv.price,
                   pv.unit_cost AS unitCost
            FROM product_variants pv
            JOIN products p ON p.id = pv.product_id
            LEFT JOIN brands b ON b.id = p.brand_id
            LEFT JOIN categories c ON c.id = p.category_id
            WHERE p.is_active = 1
            """);
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("""
                AND (
                    LOWER(p.name) LIKE LOWER(?)
                    OR CAST(pv.id AS CHAR) LIKE ?
                    OR LOWER(COALESCE(pv.weight, '')) LIKE LOWER(?)
                    OR LOWER(COALESCE(pv.age_range, '')) LIKE LOWER(?)
                    OR LOWER(COALESCE(pv.flavor, '')) LIKE LOWER(?)
                )
                """);
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY p.name ASC, pv.id ASC LIMIT ?");
        params.add(safeLimit);
        return query(sql.toString(), params);
    }

    private void bindImport(PreparedStatement ps, Import imp) throws SQLException {
        ps.setString(1, imp.getImportCode());
        ps.setString(2, imp.getSupplier());
        ps.setDate(3, imp.getImportDate());
        ps.setDouble(4, imp.getTotalCost());
        ps.setString(5, imp.getStatus() != null ? imp.getStatus() : "draft");
        ps.setString(6, imp.getNote());
        if (imp.getCreatedBy() == null) ps.setNull(7, Types.INTEGER); else ps.setInt(7, imp.getCreatedBy());
    }

    private void bindImportItem(PreparedStatement ps, ImportItem item) throws SQLException {
        ps.setInt(1, item.getImportId());
        ps.setInt(2, item.getVariantId());
        ps.setInt(3, item.getQuantity());
        ps.setDouble(4, item.getUnitCost());
        if (item.getExpiryDate() == null) ps.setNull(5, Types.DATE); else ps.setDate(5, item.getExpiryDate());
    }

    private Import mapImport(ResultSet rs) throws SQLException {
        Import imp = new Import();
        imp.setId(rs.getInt("id"));
        imp.setImportCode(rs.getString("import_code"));
        imp.setSupplier(rs.getString("supplier"));
        imp.setImportDate(rs.getDate("import_date"));
        imp.setTotalCost(rs.getDouble("total_cost"));
        imp.setStatus(rs.getString("status"));
        imp.setNote(rs.getString("note"));
        int createdBy = rs.getInt("created_by");
        if (!rs.wasNull()) imp.setCreatedBy(createdBy);
        imp.setCreatedAt(rs.getTimestamp("created_at"));
        return imp;
    }

    private ImportItem mapImportItem(ResultSet rs) throws SQLException {
        ImportItem item = new ImportItem();
        item.setId(rs.getInt("id"));
        item.setImportId(rs.getInt("import_id"));
        item.setVariantId(rs.getInt("variant_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitCost(rs.getDouble("unit_cost"));
        item.setExpiryDate(rs.getDate("expiry_date"));
        return item;
    }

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
        } catch (SQLException e) {
            e.printStackTrace();
        }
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

    private boolean importCodeExists(Connection conn, String importCode) throws SQLException {
        String sql = "SELECT 1 FROM imports WHERE import_code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, importCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String fallbackImportCode() {
        return "PN-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-01";
    }
}
