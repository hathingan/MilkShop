package vn.edu.hcmuaf.fit.project.services.admin.product;

import vn.edu.hcmuaf.fit.project.dao.admin.inventory.ImportDAO;
import vn.edu.hcmuaf.fit.project.dao.admin.inventory.InventoryDAO;
import vn.edu.hcmuaf.fit.project.dao.admin.product.ProductDAO;
import vn.edu.hcmuaf.fit.project.dao.admin.product.ProductVariantDAO;
import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.admin.inventory.Import;
import vn.edu.hcmuaf.fit.project.model.admin.inventory.ImportItem;
import vn.edu.hcmuaf.fit.project.model.admin.product.Product;
import vn.edu.hcmuaf.fit.project.model.admin.product.ProductVariant;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductService {
    private final ProductDAO productDAO;
    private final ProductVariantDAO productVariantDAO;
    private final InventoryDAO inventoryDAO;
    private final ImportDAO importDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
        this.productVariantDAO = new ProductVariantDAO();
        this.inventoryDAO = new InventoryDAO();
        this.importDAO = new ImportDAO();
    }

    public int createProductWithVariants(Product product, List<ProductVariant> variants, Integer createdBy) {
        if (product == null || variants == null || variants.isEmpty()) return -1;

        Connection conn = DBConnect.getConnection();
        if (conn == null) return -1;

        try {
            conn.setAutoCommit(false);

            int productId = productDAO.insert(conn, product);
            System.out.println("ProductDAO.insert() = " + productId);
            if (productId <= 0) {
                conn.rollback();
                return -1;
            }

            List<ImportItem> openingItems = new ArrayList<>();
            double totalCost = 0.0;

            for (ProductVariant variant : variants) {
                if (variant == null) continue;
                variant.setProductId(productId);
                int variantId = productVariantDAO.insert(conn, variant);
                System.out.println("ProductVariantDAO.insert() = " + variantId);
                if (variantId <= 0) {
                    conn.rollback();
                    return -1;
                }

                Integer qty = variant.getStockQuantity();
                if (qty != null && qty > 0) {
                    double unitCost = variant.getUnitCost() == null ? 0.0 : variant.getUnitCost();
                    totalCost += unitCost * qty;
                    ImportItem item = new ImportItem();
                    item.setVariantId(variantId);
                    item.setQuantity(qty);
                    item.setUnitCost(unitCost);
                    item.setExpiryDate(null);
                    openingItems.add(item);
                }
            }

            if (!openingItems.isEmpty()) {
                Import imp = new Import();
                imp.setImportCode("OPEN-" + System.currentTimeMillis());
                imp.setSupplier(null);
                imp.setImportDate(new Date(System.currentTimeMillis()));
                imp.setTotalCost(totalCost);
                imp.setStatus("confirmed");
                imp.setNote("Opening stock");
                imp.setCreatedBy(createdBy);

                int importId = importDAO.createImport(conn, imp);
                if (importId <= 0) {
                    conn.rollback();
                    return -1;
                }

                for (ImportItem item : openingItems) {
                    item.setImportId(importId);
                }
                if (!importDAO.createImportItems(conn, openingItems)) {
                    conn.rollback();
                    return -1;
                }

                for (ImportItem item : openingItems) {
                    boolean ok = inventoryDAO.addOpeningStockTransaction(
                            conn,
                            item.getVariantId(),
                            item.getQuantity(),
                            importId,
                            createdBy,
                            "Opening stock"
                    );
                    if (!ok) {
                        conn.rollback();
                        return -1;
                    }
                }
            }

            conn.commit();
            return productId;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            e.printStackTrace();
            return -1;
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public boolean updateProductWithVariants(Product product, List<ProductVariant> variants) {
        if (product == null || variants == null || variants.isEmpty()) return false;

        Connection conn = DBConnect.getConnection();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            if (!productDAO.update(conn, product)) {
                conn.rollback();
                return false;
            }

            for (ProductVariant variant : variants) {
                if (variant == null || variant.getId() <= 0) continue;
                variant.setProductId(product.getId());
                if (!productVariantDAO.belongsToProduct(conn, variant.getId(), product.getId())) {
                    conn.rollback();
                    return false;
                }
                if (!productVariantDAO.updateEditable(conn, variant)) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
