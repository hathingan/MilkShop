package vn.edu.hcmuaf.fit.project.model.shipping;

import java.sql.Timestamp;

public class ShipmentEvent {
    private int id;
    private int shipmentId;
    private String eventStatus;
    private String eventMessage;
    private String eventLocation;
    private Timestamp eventTime;
    private Timestamp createdAt;

    public ShipmentEvent() {
    }

    public ShipmentEvent(int id, int shipmentId, String eventStatus, String eventMessage,
                         String eventLocation, Timestamp eventTime, Timestamp createdAt) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.eventStatus = eventStatus;
        this.eventMessage = eventMessage;
        this.eventLocation = eventLocation;
        this.eventTime = eventTime;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(int shipmentId) {
        this.shipmentId = shipmentId;
    }

    public String getEventStatus() {
        return eventStatus;
    }

    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }

    public String getEventMessage() {
        return eventMessage;
    }

    public void setEventMessage(String eventMessage) {
        this.eventMessage = eventMessage;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public void setEventLocation(String eventLocation) {
        this.eventLocation = eventLocation;
    }

    public Timestamp getEventTime() {
        return eventTime;
    }

    public void setEventTime(Timestamp eventTime) {
        this.eventTime = eventTime;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
