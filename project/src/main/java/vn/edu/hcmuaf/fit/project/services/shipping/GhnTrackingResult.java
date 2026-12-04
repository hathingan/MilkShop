package vn.edu.hcmuaf.fit.project.services.shipping;

import java.sql.Timestamp;

public class GhnTrackingResult {
    private final boolean success;
    private final String orderCode;
    private final String rawStatus;
    private final String mappedStatus;
    private final String message;
    private final Timestamp estimatedDeliveryTime;
    private final String errorMessage;

    private GhnTrackingResult(boolean success, String orderCode, String rawStatus,
                              String mappedStatus, String message,
                              Timestamp estimatedDeliveryTime, String errorMessage) {
        this.success = success;
        this.orderCode = orderCode;
        this.rawStatus = rawStatus;
        this.mappedStatus = mappedStatus;
        this.message = message;
        this.estimatedDeliveryTime = estimatedDeliveryTime;
        this.errorMessage = errorMessage;
    }

    public static GhnTrackingResult success(String orderCode, String rawStatus,
                                            String mappedStatus, String message,
                                            Timestamp estimatedDeliveryTime) {
        return new GhnTrackingResult(true, orderCode, rawStatus, mappedStatus,
                message, estimatedDeliveryTime, null);
    }

    public static GhnTrackingResult failure(String errorMessage) {
        return new GhnTrackingResult(false, null, null, null, null, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public String getRawStatus() {
        return rawStatus;
    }

    public String getMappedStatus() {
        return mappedStatus;
    }

    public String getMessage() {
        return message;
    }

    public Timestamp getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
