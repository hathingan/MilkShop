package vn.edu.hcmuaf.fit.project.model.shipping;

public final class ShippingConstants {
    private ShippingConstants() {
    }

    public static final class CarrierCode {
        public static final String GHN = "GHN";
        public static final String SPX_DEMO = "SPX_DEMO";
        public static final String GHTK_DEMO = "GHTK_DEMO";
        public static final String INTERNAL = "INTERNAL";
        public static final String PICKUP = "PICKUP";

        private CarrierCode() {
        }
    }

    public static final class TrackingStatus {
        public static final String CREATED = "created";
        public static final String SHIPPING = "shipping";
        public static final String DELIVERING = "delivering";
        public static final String DELIVERED = "delivered";
        public static final String FAILED = "failed";
        public static final String CANCELLED = "cancelled";
        public static final String READY_FOR_PICKUP = "ready_for_pickup";
        public static final String PICKED_UP_BY_CUSTOMER = "picked_up_by_customer";

        private TrackingStatus() {
        }
    }

    public static final class EventStatus {
        public static final String ORDER_PLACED = "order_placed";
        public static final String SHOP_CONFIRMED = "shop_confirmed";
        public static final String ORDER_PAID = "order_paid";
        public static final String SHIPMENT_CREATED = "shipment_created";
        public static final String CARRIER_RECEIVED = "carrier_received";
        public static final String SHIPPING = "shipping";
        public static final String DELIVERING = "delivering";
        public static final String DELIVERED = "delivered";
        public static final String PICKUP_PREPARING = "pickup_preparing";
        public static final String READY_FOR_PICKUP = "ready_for_pickup";
        public static final String PICKED_UP_BY_CUSTOMER = "picked_up_by_customer";
        public static final String FAILED = "failed";
        public static final String CANCELLED = "cancelled";

        private EventStatus() {
        }
    }
}
