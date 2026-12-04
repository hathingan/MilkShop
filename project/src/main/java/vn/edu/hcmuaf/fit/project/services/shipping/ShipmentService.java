package vn.edu.hcmuaf.fit.project.services.shipping;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;
import vn.edu.hcmuaf.fit.project.dao.payment.PaymentDao;
import vn.edu.hcmuaf.fit.project.dao.shipping.ShipmentDao;
import vn.edu.hcmuaf.fit.project.dao.shipping.ShipmentEventDao;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.model.shipping.OrderShipment;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentEvent;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentTimelineView;
import vn.edu.hcmuaf.fit.project.model.shipping.ShippingConstants;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ShipmentService {
    private static final String DEFAULT_LOCATION = "Milk Shop";

    private final ShipmentDao shipmentDao;
    private final ShipmentEventDao shipmentEventDao;
    private final OrderDao orderDao;
    private final PaymentDao paymentDao;
    private final GhnTrackingClient ghnTrackingClient;

    public ShipmentService() {
        this.shipmentDao = new ShipmentDao();
        this.shipmentEventDao = new ShipmentEventDao();
        this.orderDao = new OrderDao();
        this.paymentDao = new PaymentDao();
        this.ghnTrackingClient = new GhnTrackingClient();
    }

    public ShipmentTimelineView createAdminShipment(int orderId, String carrierCode, String carrierName) {
        if (carrierCode == null || carrierCode.isBlank()) {
            throw new IllegalArgumentException("Carrier khong duoc de trong");
        }

        OrderShipment existing = shipmentDao.findByOrderId(orderId);
        if (existing != null) {
            return buildTimelineView(existing, shipmentEventDao.findByShipmentId(existing.getId()));
        }

        String normalizedCarrierCode = carrierCode.trim().toUpperCase();
        return switch (normalizedCarrierCode) {
            case ShippingConstants.CarrierCode.GHN -> createGhnShipment(orderId, carrierName);
            case ShippingConstants.CarrierCode.PICKUP -> createPickupShipment(orderId);
            case ShippingConstants.CarrierCode.SPX_DEMO,
                 ShippingConstants.CarrierCode.GHTK_DEMO,
                 ShippingConstants.CarrierCode.INTERNAL -> createDemoShipment(orderId, normalizedCarrierCode, carrierName);
            default -> throw new IllegalArgumentException("Carrier khong duoc ho tro: " + carrierCode);
        };
    }

    public ShipmentTimelineView createDemoShipment(int orderId, String carrierCode, String carrierName) {
        validateSupportedDemoCarrier(carrierCode);
        ensureNoShipmentExists(orderId);

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                throw new IllegalStateException("Không thể kết nối cơ sở dữ liệu");
            }
            conn.setAutoCommit(false);

            Timestamp now = Timestamp.from(Instant.now());
            OrderShipment shipment = new OrderShipment();
            shipment.setOrderId(orderId);
            shipment.setCarrierCode(carrierCode);
            shipment.setCarrierName(normalizeCarrierName(carrierCode, carrierName));
            shipment.setTrackingCode(generateTrackingCode(carrierCode, orderId));
            shipment.setTrackingStatus(ShippingConstants.TrackingStatus.CREATED);

            int shipmentId = shipmentDao.create(conn, shipment);
            if (shipmentId <= 0) {
                throw new IllegalStateException("Không thể tạo tracking giao hàng");
            }

            if (!shipmentEventDao.createAll(conn, buildLifecycleSeedEvents(orderId, shipmentId, now))) {
                throw new IllegalStateException("Không thể tạo timeline mặc định");
            }

            conn.commit();
            return buildTimelineView(shipmentDao.findByOrderId(orderId), shipmentEventDao.findByShipmentId(shipmentId));
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw asIllegalState("Không thể tạo tracking giao hàng demo", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public ShipmentTimelineView createPickupShipment(int orderId) {
        ensureNoShipmentExists(orderId);

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                throw new IllegalStateException("Không thể kết nối cơ sở dữ liệu");
            }
            conn.setAutoCommit(false);

            Timestamp now = Timestamp.from(Instant.now());
            OrderShipment shipment = new OrderShipment();
            shipment.setOrderId(orderId);
            shipment.setCarrierCode(ShippingConstants.CarrierCode.PICKUP);
            shipment.setCarrierName("Nhận tại siêu thị");
            shipment.setTrackingCode(generateTrackingCode(ShippingConstants.CarrierCode.PICKUP, orderId));
            shipment.setTrackingStatus(ShippingConstants.TrackingStatus.READY_FOR_PICKUP);

            int shipmentId = shipmentDao.create(conn, shipment);
            if (shipmentId <= 0) {
                throw new IllegalStateException("Không thể tạo tracking nhận tại siêu thị");
            }

            List<ShipmentEvent> events = buildLifecycleSeedEvents(orderId, shipmentId, now);
            events.add(newEvent(shipmentId, ShippingConstants.EventStatus.READY_FOR_PICKUP,
                    "Đơn hàng sẵn sàng để nhận tại siêu thị", DEFAULT_LOCATION, now));
            if (!shipmentEventDao.createAll(conn, events)) {
                throw new IllegalStateException("Không thể tạo timeline nhận tại siêu thị");
            }

            conn.commit();
            return buildTimelineView(shipmentDao.findByOrderId(orderId), shipmentEventDao.findByShipmentId(shipmentId));
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw asIllegalState("Không thể tạo tracking nhận tại siêu thị", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public ShipmentTimelineView addEvent(int shipmentId, String eventStatus, String eventMessage,
                                         String eventLocation, Timestamp eventTime) {
        if (eventStatus == null || eventStatus.isBlank()) {
            throw new IllegalArgumentException("Trạng thái timeline không hợp lệ");
        }
        if (eventMessage == null || eventMessage.isBlank()) {
            throw new IllegalArgumentException("Nội dung timeline không được rỗng");
        }

        Connection conn = null;
        try {
            OrderShipment existing = shipmentDao.findById(shipmentId);
            if (existing == null) {
                throw new IllegalStateException("Không tìm thấy tracking giao hàng");
            }

            conn = DBConnect.getConnection();
            if (conn == null) {
                throw new IllegalStateException("Không thể kết nối cơ sở dữ liệu");
            }
            conn.setAutoCommit(false);

            Timestamp effectiveTime = eventTime != null ? eventTime : Timestamp.from(Instant.now());
            List<ShipmentEvent> existingEvents = shipmentEventDao.findByShipmentId(shipmentId);
            validateEventFlow(existing, existingEvents, eventStatus);
            if (isUniqueTimelineEventStatus(eventStatus)
                    && shipmentEventDao.existsByShipmentIdAndStatus(conn, shipmentId, eventStatus)) {
                String trackingStatus = mapEventStatusToTrackingStatus(eventStatus);
                if (trackingStatus != null && !shipmentDao.updateTrackingStatus(conn, shipmentId, trackingStatus)) {
                    throw new IllegalStateException("Không thể cập nhật trạng thái tracking");
                }
                syncOrderStatusForShipmentEvent(conn, existing, eventStatus);
                conn.commit();
                OrderShipment updated = shipmentDao.findById(shipmentId);
                return buildTimelineView(updated, shipmentEventDao.findByShipmentId(shipmentId));
            }

            ShipmentEvent event = newEvent(shipmentId, eventStatus, eventMessage,
                    defaultEventLocation(existing, eventLocation), effectiveTime);
            if (shipmentEventDao.create(conn, event) <= 0) {
                throw new IllegalStateException("Không thể thêm mốc timeline");
            }

            String trackingStatus = mapEventStatusToTrackingStatus(eventStatus);
            if (trackingStatus != null && !shipmentDao.updateTrackingStatus(conn, shipmentId, trackingStatus)) {
                throw new IllegalStateException("Không thể cập nhật trạng thái tracking");
            }
            syncOrderStatusForShipmentEvent(conn, existing, eventStatus);

            conn.commit();
            OrderShipment updated = shipmentDao.findById(shipmentId);
            return buildTimelineView(updated, shipmentEventDao.findByShipmentId(shipmentId));
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw asIllegalState("Không thể thêm mốc timeline", e);
        } finally {
            closeQuietly(conn);
        }
    }

    public ShipmentTimelineView getAdminTimeline(int orderId) {
        OrderShipment shipment = shipmentDao.findByOrderId(orderId);
        if (shipment == null) {
            return buildPendingTimelineView(orderId);
        }
        return buildTimelineView(shipment, shipmentEventDao.findByShipmentId(shipment.getId()));
    }

    public ShipmentTimelineView getCustomerTimeline(int orderId, int userId) {
        if (!shipmentDao.orderBelongsToUser(orderId, userId)) {
            throw new SecurityException("Bạn không có quyền xem tracking của đơn hàng này");
        }
        return getAdminTimeline(orderId);
    }

    public ShipmentTimelineView buildTimelineView(OrderShipment shipment, List<ShipmentEvent> events) {
        if (shipment == null) {
            return new ShipmentTimelineView(null, deduplicateTimelineEvents(events),
                    "Chưa có thông tin giao hàng", null, false, false);
        }

        List<ShipmentEvent> safeEvents = deduplicateTimelineEvents(events);
        boolean pickup = ShippingConstants.CarrierCode.PICKUP.equals(shipment.getCarrierCode());
        String displayStatus = resolveDisplayStatus(shipment, safeEvents);
        String progressStep = shipment.getTrackingStatus();
        boolean hasTracking = shipment.getTrackingCode() != null && !shipment.getTrackingCode().isBlank();
        return new ShipmentTimelineView(shipment, safeEvents, displayStatus, progressStep, pickup, hasTracking);
    }

    private ShipmentTimelineView buildPendingTimelineView(int orderId) {
        List<ShipmentEvent> events = buildLifecycleSeedEvents(orderId, 0, Timestamp.from(Instant.now()));
        String displayStatus = events.isEmpty() ? "Chưa có thông tin giao hàng" : events.get(events.size() - 1).getEventMessage();
        return new ShipmentTimelineView(null, events, displayStatus, null, false, false);
    }

    private List<ShipmentEvent> deduplicateTimelineEvents(List<ShipmentEvent> events) {
        if (events == null || events.isEmpty()) {
            return new ArrayList<>();
        }
        List<ShipmentEvent> deduplicated = new ArrayList<>();
        Set<String> seenUniqueStatuses = new HashSet<>();
        for (int i = events.size() - 1; i >= 0; i--) {
            ShipmentEvent event = events.get(i);
            String status = event != null ? event.getEventStatus() : null;
            if (isUniqueTimelineEventStatus(status) && !seenUniqueStatuses.add(status)) {
                continue;
            }
            deduplicated.add(0, event);
        }
        return deduplicated;
    }

    public String generateTrackingCode(String carrierCode, int orderId) {
        return switch (carrierCode) {
            case ShippingConstants.CarrierCode.SPX_DEMO -> "SPX-" + orderId;
            case ShippingConstants.CarrierCode.GHTK_DEMO -> "GHTK-" + orderId;
            case ShippingConstants.CarrierCode.INTERNAL -> "INT-" + orderId;
            case ShippingConstants.CarrierCode.PICKUP -> "PICKUP-" + orderId;
            default -> throw new IllegalArgumentException("Carrier không được hỗ trợ: " + carrierCode);
        };
    }

    public String mapEventStatusToTrackingStatus(String eventStatus) {
        if (eventStatus == null) {
            return null;
        }
        return switch (eventStatus) {
            case ShippingConstants.EventStatus.SHIPMENT_CREATED -> ShippingConstants.TrackingStatus.CREATED;
            case ShippingConstants.EventStatus.CARRIER_RECEIVED,
                 ShippingConstants.EventStatus.SHIPPING -> ShippingConstants.TrackingStatus.SHIPPING;
            case ShippingConstants.EventStatus.PICKUP_PREPARING -> ShippingConstants.TrackingStatus.CREATED;
            case ShippingConstants.EventStatus.DELIVERING -> ShippingConstants.TrackingStatus.DELIVERING;
            case ShippingConstants.EventStatus.DELIVERED -> ShippingConstants.TrackingStatus.DELIVERED;
            case ShippingConstants.EventStatus.READY_FOR_PICKUP -> ShippingConstants.TrackingStatus.READY_FOR_PICKUP;
            case ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER -> ShippingConstants.TrackingStatus.PICKED_UP_BY_CUSTOMER;
            default -> null;
        };
    }

    private ShipmentTimelineView createGhnShipment(int orderId, String carrierName) {
        ensureNoShipmentExists(orderId);

        GhnTrackingResult result = ghnTrackingClient.createTestShippingOrder(orderId);
        if (result == null || !result.isSuccess()) {
            String errorMessage = result != null && result.getErrorMessage() != null
                    ? result.getErrorMessage()
                    : "Khong the tao van don GHN";
            throw new IllegalStateException(errorMessage);
        }

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                throw new IllegalStateException("Khong the ket noi co so du lieu");
            }
            conn.setAutoCommit(false);

            Timestamp now = Timestamp.from(Instant.now());
            String trackingStatus = result.getMappedStatus() != null && !result.getMappedStatus().isBlank()
                    ? result.getMappedStatus()
                    : ShippingConstants.TrackingStatus.CREATED;

            OrderShipment shipment = new OrderShipment();
            shipment.setOrderId(orderId);
            shipment.setCarrierCode(ShippingConstants.CarrierCode.GHN);
            shipment.setCarrierName(normalizeCarrierName(ShippingConstants.CarrierCode.GHN, carrierName));
            shipment.setTrackingCode(result.getOrderCode());
            shipment.setTrackingStatus(trackingStatus);
            shipment.setEstimatedDeliveryTime(result.getEstimatedDeliveryTime());

            int shipmentId = shipmentDao.create(conn, shipment);
            if (shipmentId <= 0) {
                throw new IllegalStateException("Khong the tao tracking GHN");
            }

            List<ShipmentEvent> events = buildLifecycleSeedEvents(orderId, shipmentId, now);
            String message = result.getMessage() != null && !result.getMessage().isBlank()
                    ? result.getMessage()
                    : "Đơn giao hàng GHN đã được tạo";
            events.add(newEvent(shipmentId, mapTrackingStatusToEventStatus(trackingStatus),
                    message, "GHN", now));
            if (!shipmentEventDao.createAll(conn, events)) {
                throw new IllegalStateException("Khong the tao timeline GHN");
            }

            conn.commit();
            return buildTimelineView(shipmentDao.findByOrderId(orderId), shipmentEventDao.findByShipmentId(shipmentId));
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw asIllegalState("Khong the tao tracking GHN", e);
        } finally {
            closeQuietly(conn);
        }
    }

    private void validateSupportedDemoCarrier(String carrierCode) {
        if (!ShippingConstants.CarrierCode.SPX_DEMO.equals(carrierCode)
                && !ShippingConstants.CarrierCode.GHTK_DEMO.equals(carrierCode)
                && !ShippingConstants.CarrierCode.INTERNAL.equals(carrierCode)) {
            throw new IllegalArgumentException("Carrier không được hỗ trợ ở Unit 2: " + carrierCode);
        }
    }

    private void ensureNoShipmentExists(int orderId) {
        if (shipmentDao.findByOrderId(orderId) != null) {
            throw new IllegalStateException("Order đã có tracking. Không thể tạo thêm shipment cho cùng order.");
        }
    }

    private String normalizeCarrierName(String carrierCode, String carrierName) {
        if (carrierName != null && !carrierName.isBlank()) {
            return carrierName;
        }
        return switch (carrierCode) {
            case ShippingConstants.CarrierCode.GHN -> "GHN";
            case ShippingConstants.CarrierCode.SPX_DEMO -> "SPX Demo";
            case ShippingConstants.CarrierCode.GHTK_DEMO -> "GHTK Demo";
            case ShippingConstants.CarrierCode.INTERNAL -> "Giao hàng nội bộ";
            case ShippingConstants.CarrierCode.PICKUP -> "Nhan tai sieu thi";
            default -> carrierCode;
        };
    }

    private String mapTrackingStatusToEventStatus(String trackingStatus) {
        if (trackingStatus == null) {
            return ShippingConstants.EventStatus.SHIPMENT_CREATED;
        }
        return switch (trackingStatus) {
            case ShippingConstants.TrackingStatus.CREATED -> ShippingConstants.EventStatus.SHIPMENT_CREATED;
            case ShippingConstants.TrackingStatus.SHIPPING -> ShippingConstants.EventStatus.SHIPPING;
            case ShippingConstants.TrackingStatus.DELIVERING -> ShippingConstants.EventStatus.DELIVERING;
            case ShippingConstants.TrackingStatus.DELIVERED -> ShippingConstants.EventStatus.DELIVERED;
            case ShippingConstants.TrackingStatus.FAILED -> ShippingConstants.EventStatus.FAILED;
            case ShippingConstants.TrackingStatus.CANCELLED -> ShippingConstants.EventStatus.CANCELLED;
            case ShippingConstants.TrackingStatus.READY_FOR_PICKUP -> ShippingConstants.EventStatus.READY_FOR_PICKUP;
            case ShippingConstants.TrackingStatus.PICKED_UP_BY_CUSTOMER -> ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER;
            default -> ShippingConstants.EventStatus.SHIPPING;
        };
    }

    public void appendOrderConfirmedEvent(int orderId) {
        appendLifecycleEvent(orderId, ShippingConstants.EventStatus.SHOP_CONFIRMED,
                "Đơn hàng đã được xác nhận", Timestamp.from(Instant.now()));
    }

    public void appendOrderPaidEvent(int orderId, Timestamp paidAt) {
        appendLifecycleEvent(orderId, ShippingConstants.EventStatus.ORDER_PAID,
                "Đơn hàng đã được thanh toán", paidAt != null ? paidAt : Timestamp.from(Instant.now()));
    }

    public void appendOrderStatusShipmentEvent(int orderId, String orderStatus) {
        OrderShipment shipment = shipmentDao.findByOrderId(orderId);
        if (shipment == null || orderStatus == null) {
            return;
        }

        String normalizedStatus = orderStatus.trim().toLowerCase();
        String eventStatus = null;
        String message = null;
        String location = DEFAULT_LOCATION;
        if ("shipping".equals(normalizedStatus)) {
            if (ShippingConstants.CarrierCode.PICKUP.equals(shipment.getCarrierCode())) {
                eventStatus = ShippingConstants.EventStatus.READY_FOR_PICKUP;
                message = "Sẵn sàng nhận tại siêu thị";
            } else {
                eventStatus = ShippingConstants.EventStatus.DELIVERING;
                message = "Đang giao";
                location = shipment.getCarrierName();
            }
        } else if ("delivered".equals(normalizedStatus)) {
            if (ShippingConstants.CarrierCode.PICKUP.equals(shipment.getCarrierCode())) {
                eventStatus = ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER;
                message = "Khách đã nhận hàng";
            } else {
                eventStatus = ShippingConstants.EventStatus.DELIVERED;
                message = "Đã giao";
                location = shipment.getCarrierName();
            }
        }

        if (eventStatus == null || shipmentEventDao.existsByShipmentIdAndStatus(shipment.getId(), eventStatus)) {
            return;
        }
        addEvent(shipment.getId(), eventStatus, message, normalizeEventLocation(location), Timestamp.from(Instant.now()));
    }

    public void validateOrderStatusShipmentTransition(int orderId, String orderStatus) {
        if (orderStatus == null) {
            return;
        }
        String normalizedStatus = orderStatus.trim().toLowerCase();
        if (!"shipping".equals(normalizedStatus) && !"delivered".equals(normalizedStatus)) {
            return;
        }

        OrderShipment shipment = shipmentDao.findByOrderId(orderId);
        if (shipment == null) {
            throw new IllegalStateException("Cần tạo thông tin vận chuyển trước khi cập nhật trạng thái đơn");
        }

        boolean pickup = ShippingConstants.CarrierCode.PICKUP.equals(shipment.getCarrierCode());
        if ("shipping".equals(normalizedStatus)) {
            if (!pickup && !shipmentEventDao.existsByShipmentIdAndStatus(
                    shipment.getId(), ShippingConstants.EventStatus.CARRIER_RECEIVED)) {
                throw new IllegalStateException("Cần lưu mốc Đối tác đã nhận đơn trước khi tiến hành giao hàng");
            }
            return;
        }

        if (pickup) {
            if (!shipmentEventDao.existsByShipmentIdAndStatus(
                    shipment.getId(), ShippingConstants.EventStatus.READY_FOR_PICKUP)) {
                throw new IllegalStateException("Cần có mốc Sẵn sàng nhận tại siêu thị trước khi hoàn tất đơn");
            }
        } else if (!shipmentEventDao.existsByShipmentIdAndStatus(
                shipment.getId(), ShippingConstants.EventStatus.DELIVERING)) {
            throw new IllegalStateException("Cần lưu mốc Đang giao trước khi hoàn tất đơn");
        }
    }

    public ShipmentTimelineView syncGhnShipment(int orderId) {
        OrderShipment shipment = shipmentDao.findByOrderId(orderId);
        if (shipment == null) {
            throw new IllegalStateException("Đơn chưa có thông tin vận chuyển");
        }
        if (!ShippingConstants.CarrierCode.GHN.equals(shipment.getCarrierCode())) {
            throw new IllegalStateException("Chỉ đơn GHN mới dùng được đồng bộ GHN");
        }
        if (shipment.getTrackingCode() == null || shipment.getTrackingCode().isBlank()) {
            throw new IllegalStateException("Đơn GHN chưa có mã vận đơn");
        }

        GhnTrackingResult result = ghnTrackingClient.getShippingOrderDetail(shipment.getTrackingCode());
        if (result == null || !result.isSuccess()) {
            String errorMessage = result != null && result.getErrorMessage() != null
                    ? result.getErrorMessage()
                    : "Không thể đồng bộ trạng thái GHN";
            throw new IllegalStateException(errorMessage);
        }

        return applyGhnStatusUpdate(
                shipment,
                result.getMappedStatus(),
                result.getMessage(),
                null,
                result.getOrderCode(),
                "GHN"
        );
    }

    public ShipmentTimelineView syncGhnWebhook(String orderCode, String rawStatus,
                                               Timestamp eventTime, String eventLocation) {
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Mã vận đơn GHN không hợp lệ");
        }
        if (rawStatus == null || rawStatus.isBlank()) {
            throw new IllegalArgumentException("Trạng thái GHN không hợp lệ");
        }

        OrderShipment shipment = shipmentDao.findByTrackingCode(orderCode);
        if (shipment == null) {
            throw new IllegalStateException("Không tìm thấy shipment theo mã GHN: " + orderCode);
        }
        if (!ShippingConstants.CarrierCode.GHN.equals(shipment.getCarrierCode())) {
            throw new IllegalStateException("Shipment không thuộc carrier GHN");
        }

        return applyGhnStatusUpdate(
                shipment,
                ghnTrackingClient.mapRawStatus(rawStatus),
                ghnTrackingClient.mapRawStatusMessage(rawStatus),
                eventTime,
                orderCode,
                eventLocation
        );
    }

    private ShipmentTimelineView applyGhnStatusUpdate(OrderShipment shipment, String mappedStatus,
                                                      String eventMessage, Timestamp eventTime,
                                                      String trackingCode, String eventLocation) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                throw new IllegalStateException("Không thể kết nối cơ sở dữ liệu");
            }
            conn.setAutoCommit(false);

            String trackingStatus = mappedStatus != null && !mappedStatus.isBlank()
                    ? mappedStatus
                    : ShippingConstants.TrackingStatus.SHIPPING;
            String eventStatus = mapTrackingStatusToEventStatus(trackingStatus);
            Timestamp effectiveTime = eventTime != null ? eventTime : Timestamp.from(Instant.now());
            String message = eventMessage != null && !eventMessage.isBlank()
                    ? eventMessage
                    : "GHN đã cập nhật trạng thái vận chuyển";
            String location = eventLocation != null && !eventLocation.isBlank()
                    ? eventLocation.trim()
                    : "GHN";

            if (!shipmentDao.updateTrackingStatus(conn, shipment.getId(), trackingStatus)) {
                throw new IllegalStateException("Không thể cập nhật trạng thái tracking GHN");
            }
            if (trackingCode != null && !trackingCode.isBlank()
                    && !trackingCode.equals(shipment.getTrackingCode())) {
                shipmentDao.updateTrackingCode(conn, shipment.getId(), trackingCode);
            }
            if (!shipmentEventDao.existsByShipmentIdAndStatus(conn, shipment.getId(), eventStatus)) {
                ShipmentEvent event = newEvent(shipment.getId(), eventStatus, message, location, effectiveTime);
                if (shipmentEventDao.create(conn, event) <= 0) {
                    throw new IllegalStateException("Không thể thêm mốc GHN");
                }
            }

            String nextOrderStatus = mapGhnTrackingStatusToOrderStatus(trackingStatus);
            if (nextOrderStatus != null && !nextOrderStatus.isBlank()
                    && !orderDao.updateOrderStatus(conn, shipment.getOrderId(), nextOrderStatus)) {
                throw new IllegalStateException("Không thể đồng bộ trạng thái đơn theo GHN");
            }

            conn.commit();
            OrderShipment updated = shipmentDao.findByOrderId(shipment.getOrderId());
            return buildTimelineView(updated, shipmentEventDao.findByShipmentId(updated.getId()));
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw asIllegalState("Không thể đồng bộ GHN", e);
        } finally {
            closeQuietly(conn);
        }
    }

    private String normalizeEventLocation(String location) {
        return location == null || location.isBlank() ? DEFAULT_LOCATION : location.trim();
    }

    private String defaultEventLocation(OrderShipment shipment, String location) {
        if (location != null && !location.isBlank()) {
            return location.trim();
        }
        if (shipment != null && shipment.getCarrierName() != null && !shipment.getCarrierName().isBlank()) {
            return shipment.getCarrierName().trim();
        }
        if (shipment != null && shipment.getCarrierCode() != null && !shipment.getCarrierCode().isBlank()) {
            return shipment.getCarrierCode().trim();
        }
        return DEFAULT_LOCATION;
    }

    private void appendLifecycleEvent(int orderId, String eventStatus, String message, Timestamp eventTime) {
        OrderShipment shipment = shipmentDao.findByOrderId(orderId);
        if (shipment == null) {
            return;
        }
        if (shipmentEventDao.existsByShipmentIdAndStatus(shipment.getId(), eventStatus)) {
            return;
        }
        ShipmentEvent event = newEvent(shipment.getId(), eventStatus, message, DEFAULT_LOCATION, eventTime);
        shipmentEventDao.create(event);
    }

    private List<ShipmentEvent> buildLifecycleSeedEvents(int orderId, int shipmentId, Timestamp fallbackTime) {
        List<ShipmentEvent> events = new ArrayList<>();
        Order order = orderDao.getOrderById(orderId);
        Timestamp orderCreatedAt = order != null && order.getCreatedAt() != null
                ? vietnamOrderTimestamp(order.getCreatedAt())
                : fallbackTime;
        events.add(newEvent(shipmentId, ShippingConstants.EventStatus.ORDER_PLACED,
                "Đơn giao hàng đã được tạo", DEFAULT_LOCATION, orderCreatedAt));

        if (order != null && isAtLeastConfirmed(order.getStatus())) {
            Timestamp confirmedAt = order.getUpdatedAt() != null
                    ? vietnamOrderTimestamp(order.getUpdatedAt())
                    : fallbackTime;
            events.add(newEvent(shipmentId, ShippingConstants.EventStatus.SHOP_CONFIRMED,
                    "Đơn hàng đã được xác nhận", DEFAULT_LOCATION, confirmedAt));
        }

        Payment payment = paymentDao.getPaymentByOrderId(orderId);
        if (payment != null && "completed".equalsIgnoreCase(payment.getPaymentStatus())) {
            Timestamp paidAt = payment.getPaidAt() != null ? payment.getPaidAt() : fallbackTime;
            events.add(newEvent(shipmentId, ShippingConstants.EventStatus.ORDER_PAID,
                    "Đơn hàng đã được thanh toán", DEFAULT_LOCATION, paidAt));
        }
        return events;
    }

    private Timestamp vietnamOrderTimestamp(Timestamp source) {
        if (source == null) {
            return null;
        }
        return Timestamp.from(source.toInstant().plusSeconds(7 * 60 * 60L));
    }

    private boolean isAtLeastConfirmed(String status) {
        if (status == null) {
            return false;
        }
        String normalized = status.trim().toLowerCase();
        return "confirmed".equals(normalized)
                || "shipping".equals(normalized)
                || "delivered".equals(normalized);
    }

    private void syncOrderStatusForShipmentEvent(Connection conn, OrderShipment shipment,
                                                 String eventStatus) throws SQLException {
        String targetOrderStatus = mapEventStatusToOrderStatus(eventStatus);
        if (targetOrderStatus == null) {
            return;
        }
        Order order = orderDao.getOrderById(shipment.getOrderId());
        if (order == null) {
            return;
        }
        String currentOrderStatus = order.getStatus() == null ? "" : order.getStatus().trim().toLowerCase();
        if ("cancelled".equals(currentOrderStatus)) {
            return;
        }
        if ("delivered".equals(currentOrderStatus) && !"delivered".equalsIgnoreCase(targetOrderStatus)) {
            return;
        }
        if (!targetOrderStatus.equalsIgnoreCase(currentOrderStatus)) {
            if (!orderDao.updateOrderStatus(conn, shipment.getOrderId(), targetOrderStatus)) {
                throw new IllegalStateException("Không thể đồng bộ trạng thái đơn hàng");
            }
        }
    }

    private String mapEventStatusToOrderStatus(String eventStatus) {
        if (eventStatus == null) {
            return null;
        }
        return switch (eventStatus) {
            case ShippingConstants.EventStatus.DELIVERING,
                 ShippingConstants.EventStatus.READY_FOR_PICKUP -> "shipping";
            case ShippingConstants.EventStatus.DELIVERED,
                 ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER -> "delivered";
            default -> null;
        };
    }

    private String mapGhnTrackingStatusToOrderStatus(String trackingStatus) {
        if (trackingStatus == null) {
            return null;
        }
        return switch (trackingStatus) {
            case ShippingConstants.TrackingStatus.DELIVERING -> "shipping";
            case ShippingConstants.TrackingStatus.DELIVERED -> "delivered";
            case ShippingConstants.TrackingStatus.CANCELLED -> "cancelled";
            default -> null;
        };
    }

    private void validateEventFlow(OrderShipment shipment, List<ShipmentEvent> events, String eventStatus) {
        if (eventStatus == null || eventStatus.isBlank()) {
            throw new IllegalArgumentException("Trạng thái timeline không hợp lệ");
        }
        boolean pickup = ShippingConstants.CarrierCode.PICKUP.equals(shipment.getCarrierCode());
        boolean hasCarrier = shipment.getCarrierCode() != null && !shipment.getCarrierCode().isBlank();
        if (!pickup && !hasCarrier) {
            throw new IllegalStateException("Cần chọn đối tác vận chuyển trước khi cập nhật mốc vận chuyển");
        }

        if (pickup) {
            switch (eventStatus) {
                case ShippingConstants.EventStatus.CARRIER_RECEIVED,
                     ShippingConstants.EventStatus.DELIVERING,
                     ShippingConstants.EventStatus.DELIVERED -> {
                    throw new IllegalStateException("Đơn nhận tại siêu thị không dùng mốc giao hàng qua đối tác");
                }
                case ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER -> {
                    if (!hasEventStatus(events, ShippingConstants.EventStatus.READY_FOR_PICKUP)) {
                        throw new IllegalStateException("Cần có mốc Sẵn sàng nhận tại siêu thị trước khi khách nhận hàng");
                    }
                }
                default -> {
                }
            }
            return;
        }

        switch (eventStatus) {
            case ShippingConstants.EventStatus.PICKUP_PREPARING,
                 ShippingConstants.EventStatus.READY_FOR_PICKUP,
                 ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER -> {
                throw new IllegalStateException("Đơn giao hàng không dùng mốc nhận tại siêu thị");
            }
            case ShippingConstants.EventStatus.DELIVERING -> {
                if (!hasEventStatus(events, ShippingConstants.EventStatus.CARRIER_RECEIVED)) {
                    throw new IllegalStateException("Cần lưu mốc Đối tác đã nhận đơn trước khi chuyển sang Đang giao");
                }
            }
            case ShippingConstants.EventStatus.DELIVERED -> {
                if (!hasEventStatus(events, ShippingConstants.EventStatus.DELIVERING)) {
                    throw new IllegalStateException("Cần lưu mốc Đang giao trước khi chuyển sang Đã giao");
                }
            }
            default -> {
            }
        }
    }

    private boolean hasEventStatus(List<ShipmentEvent> events, String eventStatus) {
        if (events == null || eventStatus == null) {
            return false;
        }
        return events.stream().anyMatch(event -> eventStatus.equals(event.getEventStatus()));
    }

    private boolean isUniqueTimelineEventStatus(String eventStatus) {
        if (eventStatus == null || eventStatus.isBlank()) {
            return false;
        }
        return switch (eventStatus) {
            case ShippingConstants.EventStatus.ORDER_PLACED,
                 ShippingConstants.EventStatus.SHOP_CONFIRMED,
                 ShippingConstants.EventStatus.ORDER_PAID,
                 ShippingConstants.EventStatus.SHIPMENT_CREATED,
                 ShippingConstants.EventStatus.CARRIER_RECEIVED,
                 ShippingConstants.EventStatus.SHIPPING,
                 ShippingConstants.EventStatus.DELIVERING,
                 ShippingConstants.EventStatus.DELIVERED,
                 ShippingConstants.EventStatus.PICKUP_PREPARING,
                 ShippingConstants.EventStatus.READY_FOR_PICKUP,
                 ShippingConstants.EventStatus.PICKED_UP_BY_CUSTOMER,
                 ShippingConstants.EventStatus.FAILED,
                 ShippingConstants.EventStatus.CANCELLED -> true;
            default -> false;
        };
    }

    private ShipmentEvent newEvent(int shipmentId, String status, String message,
                                   String location, Timestamp eventTime) {
        ShipmentEvent event = new ShipmentEvent();
        event.setShipmentId(shipmentId);
        event.setEventStatus(status);
        event.setEventMessage(message);
        event.setEventLocation(location);
        event.setEventTime(eventTime);
        return event;
    }

    private String resolveDisplayStatus(OrderShipment shipment, List<ShipmentEvent> events) {
        if (events != null && !events.isEmpty()) {
            ShipmentEvent latest = events.get(events.size() - 1);
            if (latest.getEventMessage() != null && !latest.getEventMessage().isBlank()) {
                return latest.getEventMessage();
            }
        }
        return switch (shipment.getTrackingStatus()) {
            case ShippingConstants.TrackingStatus.CREATED -> "Đơn giao hàng đã được tạo";
            case ShippingConstants.TrackingStatus.SHIPPING -> "Đơn hàng đang được chuẩn bị giao";
            case ShippingConstants.TrackingStatus.DELIVERING -> "Đơn hàng đang được giao";
            case ShippingConstants.TrackingStatus.DELIVERED -> "Giao hàng thành công";
            case ShippingConstants.TrackingStatus.FAILED -> "Giao hàng thất bại";
            case ShippingConstants.TrackingStatus.CANCELLED -> "Tracking đã hủy";
            case ShippingConstants.TrackingStatus.READY_FOR_PICKUP -> "Đơn hàng sẵn sàng để nhận tại siêu thị";
            case ShippingConstants.TrackingStatus.PICKED_UP_BY_CUSTOMER -> "Khách đã nhận hàng";
            default -> "Đang cập nhật thông tin giao hàng";
        };
    }

    private IllegalStateException asIllegalState(String message, Exception e) {
        if (e instanceof IllegalStateException illegalStateException) {
            return illegalStateException;
        }
        if (e instanceof IllegalArgumentException illegalArgumentException) {
            return new IllegalStateException(illegalArgumentException.getMessage(), illegalArgumentException);
        }
        if (e instanceof SecurityException securityException) {
            return new IllegalStateException(securityException.getMessage(), securityException);
        }
        e.printStackTrace();
        return new IllegalStateException(message, e);
    }

    private void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(true);
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
