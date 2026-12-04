package vn.edu.hcmuaf.fit.project.model.shipping;

import java.util.ArrayList;
import java.util.List;

public class ShipmentTimelineView {
    private OrderShipment shipment;
    private List<ShipmentEvent> events = new ArrayList<>();
    private String currentDisplayStatus;
    private String progressStep;
    private boolean pickupOrder;
    private boolean hasTracking;

    public ShipmentTimelineView() {
    }

    public ShipmentTimelineView(OrderShipment shipment, List<ShipmentEvent> events,
                                String currentDisplayStatus, String progressStep,
                                boolean pickupOrder, boolean hasTracking) {
        this.shipment = shipment;
        setEvents(events);
        this.currentDisplayStatus = currentDisplayStatus;
        this.progressStep = progressStep;
        this.pickupOrder = pickupOrder;
        this.hasTracking = hasTracking;
    }

    public OrderShipment getShipment() {
        return shipment;
    }

    public void setShipment(OrderShipment shipment) {
        this.shipment = shipment;
    }

    public List<ShipmentEvent> getEvents() {
        return events;
    }

    public void setEvents(List<ShipmentEvent> events) {
        this.events = events != null ? events : new ArrayList<>();
    }

    public String getCurrentDisplayStatus() {
        return currentDisplayStatus;
    }

    public void setCurrentDisplayStatus(String currentDisplayStatus) {
        this.currentDisplayStatus = currentDisplayStatus;
    }

    public String getProgressStep() {
        return progressStep;
    }

    public void setProgressStep(String progressStep) {
        this.progressStep = progressStep;
    }

    public boolean isPickupOrder() {
        return pickupOrder;
    }

    public void setPickupOrder(boolean pickupOrder) {
        this.pickupOrder = pickupOrder;
    }

    public boolean isHasTracking() {
        return hasTracking;
    }

    public void setHasTracking(boolean hasTracking) {
        this.hasTracking = hasTracking;
    }
}
