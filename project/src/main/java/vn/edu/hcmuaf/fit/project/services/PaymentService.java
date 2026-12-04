package vn.edu.hcmuaf.fit.project.services;

import vn.edu.hcmuaf.fit.project.config.AppConfig;
import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;
import vn.edu.hcmuaf.fit.project.dao.payment.PaymentDao;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.services.shipping.ShipmentService;

import java.sql.Connection;
import java.sql.Timestamp;

public class PaymentService {
    private final PaymentDao paymentDao;
    private final OrderDao orderDao;
    private final ShipmentService shipmentService;

    public PaymentService() {
        this.paymentDao = new PaymentDao();
        this.orderDao = new OrderDao();
        this.shipmentService = new ShipmentService();
    }

    public Payment getPaymentByOrderId(int orderId) {
        return paymentDao.getPaymentByOrderId(orderId);
    }

    /**
     * Đánh dấu thanh toán thành công.
     * - payments: completed + transaction_id + paid_at
     * - Chuyển khoản / ví: chỉ khi đơn đã {@code confirmed} (chỉ cập nhật payment, không đổi trạng thái đơn).
     * - COD: {@code pending} → {@code confirmed} kèm payment completed.
     */
//    public boolean markPaid(int orderId, String transactionId, String gateway) {
//        if (orderId <= 0) return false;
//        orderDao.expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
//
//        Payment existing = paymentDao.getPaymentByOrderId(orderId);
//        if (existing != null && "completed".equalsIgnoreCase(existing.getPaymentStatus())) {
//            return true;
//        }
//
//        Order preview = orderDao.getOrderById(orderId);
//        if (preview == null) return false;
//        boolean online = OrderService.isOnlinePaymentMethod(preview.getPaymentMethod());
//        String st0 = preview.getStatus() == null ? "" : preview.getStatus().trim().toLowerCase();
//        if (online && !"confirmed".equals(st0)) {
//            return false;
//        }
//
//        try (Connection conn = DBConnect.getConnection()) {
//            if (conn == null) return false;
//            conn.setAutoCommit(false);
//            try {
//                Order order = orderDao.getOrderById(orderId);
//                if (order == null) {
//                    conn.rollback();
//                    return false;
//                }
//                online = OrderService.isOnlinePaymentMethod(order.getPaymentMethod());
//                String currentStatus = order.getStatus() == null ? "" : order.getStatus().trim().toLowerCase();
//                if (online && !"confirmed".equals(currentStatus)) {
//                    conn.rollback();
//                    return false;
//                }
//
//                Timestamp paidAt = new Timestamp(System.currentTimeMillis());
//                boolean pay = paymentDao.updatePaymentStatusByOrderId(
//                        conn, orderId, "completed", transactionId, paidAt);
//                if (!pay) {
//                    conn.rollback();
//                    return false;
//                }
//
//                if (!online && "pending".equals(currentStatus)) {
//                    order.setStatus("confirmed");
//                    order.setPaymentDueAt(null);
//                    if (!orderDao.updateOrder(conn, order)) {
//                        conn.rollback();
//                        return false;
//                    }
//                }
//
//                conn.commit();
//                shipmentService.appendOrderPaidEvent(orderId, paidAt);
//                return true;
//            } catch (Exception ex) {
//                try { conn.rollback(); } catch (Exception ignored) {}
//                ex.printStackTrace();
//                return false;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//    }

    public boolean markPaid(int orderId, String transactionId, String gateway) {
        if (orderId <= 0) return false;

        orderDao.expireOverdueAwaitingPayment(
                AppConfig.orderPaymentDeadlineDays()
        );

        Payment existing = paymentDao.getPaymentByOrderId(orderId);

        // đã thanh toán rồi thì không cập nhật lại
        if (existing != null
                && "completed".equalsIgnoreCase(existing.getPaymentStatus())) {
            return true;
        }

        Order preview = orderDao.getOrderById(orderId);

        if (preview == null) {
            return false;
        }

        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                Order order = orderDao.getOrderById(orderId);

                if (order == null) {
                    conn.rollback();
                    return false;
                }

                Timestamp paidAt =
                        new Timestamp(System.currentTimeMillis());

                // cập nhật payment -> completed
                boolean pay = paymentDao.updatePaymentStatusByOrderId(
                        conn,
                        orderId,
                        "completed",
                        transactionId,
                        paidAt
                );

                if (!pay) {
                    conn.rollback();
                    return false;
                }

                conn.commit();

                // ghi nhận sự kiện đã thanh toán
                shipmentService.appendOrderPaidEvent(
                        orderId,
                        paidAt
                );

                return true;

            } catch (Exception ex) {
                try {
                    conn.rollback();
                } catch (Exception ignored) {
                }

                ex.printStackTrace();
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Đánh dấu thanh toán thất bại / huỷ (callback). Payment về failed; đơn giữ nguyên trạng thái để thử lại.
     */
    public boolean markFailed(int orderId) {
        if (orderId <= 0) return false;
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return false;
            return paymentDao.updatePaymentStatusByOrderId(conn, orderId, "failed", null, null);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
