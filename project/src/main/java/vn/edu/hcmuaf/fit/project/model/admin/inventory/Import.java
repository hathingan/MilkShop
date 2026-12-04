package vn.edu.hcmuaf.fit.project.model.admin.inventory;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

public class Import implements Serializable {
    private int id;
    private String importCode;
    private String supplier;
    private Date importDate;
    private double totalCost;
    private String status;
    private String note;
    private Integer createdBy;
    private Timestamp createdAt;

    public Import() {
    }

    public Import(int id, String importCode, String supplier, Date importDate, double totalCost,
                  String status, String note, Integer createdBy, Timestamp createdAt) {
        this.id = id;
        this.importCode = importCode;
        this.supplier = supplier;
        this.importDate = importDate;
        this.totalCost = totalCost;
        this.status = status;
        this.note = note;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImportCode() {
        return importCode;
    }

    public void setImportCode(String importCode) {
        this.importCode = importCode;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public Date getImportDate() {
        return importDate;
    }

    public void setImportDate(Date importDate) {
        this.importDate = importDate;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
