package vn.edu.hcmuaf.fit.project.model.order;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private int id;
    private int orderId;
    /** Tham chiếu tới product_variants.id (schema mới — đã đổi từ product_id). */
    private int variantId;
    private int quantity;
    private double unitPrice;
    private double subtotal;
    private Integer flashSaleItemId;

    public OrderItem() {
    }

    public OrderItem(int id, int orderId, int variantId, int quantity,
                    double unitPrice, double subtotal, Integer flashSaleItemId) {
        this.id = id;
        this.orderId = orderId;
        this.variantId = variantId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.flashSaleItemId = flashSaleItemId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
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

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public Integer getFlashSaleItemId() {
        return flashSaleItemId;
    }

    public void setFlashSaleItemId(Integer flashSaleItemId) {
        this.flashSaleItemId = flashSaleItemId;
    }
}
