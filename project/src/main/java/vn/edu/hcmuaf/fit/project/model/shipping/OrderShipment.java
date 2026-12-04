package vn.edu.hcmuaf.fit.project.model.shipping;

import java.sql.Timestamp;

public class OrderShipment {
    private int id;
    private int orderId;
    private String carrierCode;
    private String carrierName;
    private String trackingCode;
    private String trackingStatus;
    private Timestamp estimatedDeliveryTime;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public OrderShipment() {
    }

    public OrderShipment(int id, int orderId, String carrierCode, String carrierName,
                         String trackingCode, String trackingStatus,
                         Timestamp estimatedDeliveryTime, Timestamp createdAt,
                         Timestamp updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.carrierCode = carrierCode;
        this.carrierName = carrierName;
        this.trackingCode = trackingCode;
        this.trackingStatus = trackingStatus;
        this.estimatedDeliveryTime = estimatedDeliveryTime;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getCarrierCode() {
        return carrierCode;
    }

    public void setCarrierCode(String carrierCode) {
        this.carrierCode = carrierCode;
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public void setTrackingCode(String trackingCode) {
        this.trackingCode = trackingCode;
    }

    public String getTrackingStatus() {
        return trackingStatus;
    }

    public void setTrackingStatus(String trackingStatus) {
        this.trackingStatus = trackingStatus;
    }

    public Timestamp getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public void setEstimatedDeliveryTime(Timestamp estimatedDeliveryTime) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
