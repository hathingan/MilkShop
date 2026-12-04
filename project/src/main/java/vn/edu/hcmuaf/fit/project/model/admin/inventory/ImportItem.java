package vn.edu.hcmuaf.fit.project.model.admin.inventory;

import java.io.Serializable;
import java.sql.Date;

public class ImportItem implements Serializable {
    private int id;
    private int importId;
    private int variantId;
    private int quantity;
    private double unitCost;
    private Date expiryDate;

    public ImportItem() {
    }

    public ImportItem(int id, int importId, int variantId, int quantity, double unitCost, Date expiryDate) {
        this.id = id;
        this.importId = importId;
        this.variantId = variantId;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.expiryDate = expiryDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getImportId() {
        return importId;
    }

    public void setImportId(int importId) {
        this.importId = importId;
    }

    public int getVariantId() {
        return variantId;
    }

    public void setVariantId(int variantId) {
        this.variantId = variantId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(double unitCost) {
        this.unitCost = unitCost;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }
}
