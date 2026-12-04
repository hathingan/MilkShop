package vn.edu.hcmuaf.fit.project.services;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;
import vn.edu.hcmuaf.fit.project.dao.order.OrderItemDao;
import vn.edu.hcmuaf.fit.project.dao.payment.PaymentDao;
import vn.edu.hcmuaf.fit.project.dao.product.ProductDao;
import vn.edu.hcmuaf.fit.project.model.cart.CartItem;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.order.OrderUserInfo;
import vn.edu.hcmuaf.fit.project.model.order.OrderProductDetail;
import vn.edu.hcmuaf.fit.project.model.order.OrderItem;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.model.product.Product;

import java.sql.Connection;
import java.sql.Timestamp;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import vn.edu.hcmuaf.fit.project.config.AppConfig;

public class OrderService {
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final ProductDao productDao;
    private final PaymentDao paymentDao;

    public OrderService() {
        this.orderDao = new OrderDao();
        this.orderItemDao = new OrderItemDao();
        this.productDao = new ProductDao();
        this.paymentDao = new PaymentDao();
    }

    public List<Order> getOrdersByUserId(int userId) {
        orderDao.expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
        List<Order> list = orderDao.getOrdersByUserId(userId);
        enrichSyntheticPaymentDeadline(list);
        return list;
    }

    public List<Order> getOrdersByUserId(int userId, int limit, int offset) {
        orderDao.expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
        List<Order> list = orderDao.getOrdersByUserId(userId, limit, offset);
        enrichSyntheticPaymentDeadline(list);
        return list;
    }

    public int countOrdersByUserId(int userId) {
        return orderDao.countOrdersByUserId(userId);
    }

    public List<Order> getAllOrders() {
        orderDao.expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
        List<Order> list = orderDao.getAllOrders();
        enrichSyntheticPaymentDeadline(list);
        return list;
    }

    public List<Map<String, Object>> getAllOrdersWithUserName() {
        orderDao.expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
        List<Map<String, Object>> rows = orderDao.getAllOrdersWithUserName();
        for (Map<String, Object> row : rows) {
            Object st = row.get("status");
            Object pm = row.get("paymentMethod");
            Object ps = row.get("paymentStatus");
            Timestamp upd = (Timestamp) row.get("updatedAt");
            Timestamp cr = (Timestamp) row.get("createdAt");
            row.put("paymentDueAt", computeSyntheticPaymentDeadline(
                    st == null ? null : st.toString(),
                    pm == null ? null : pm.toString(),
                    ps == null ? null : ps.toString(),
                    upd, cr));
        }
        return rows;
    }

    public Order getOrderById(int orderId) {
        orderDao.expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
        Order o = orderDao.getOrderById(orderId);
        enrichSyntheticPaymentDeadline(o);
        return o;
    }

    public boolean updateOrder(vn.edu.hcmuaf.fit.project.model.order.Order order) {
        return orderDao.updateOrder(order);
    }

    public boolean updateOrderStatus(int orderId, String status) {
        return orderDao.updateOrderStatus(orderId, status);
    }

    public boolean deleteOrder(int orderId) {
        return orderDao.deleteOrder(orderId);
    }

    /** Chuyển khoản / ví điện tử (không gồm COD). */
    public static boolean isOnlinePaymentMethod(String paymentMethod) {
        if (paymentMethod == null) return false;
        String m = paymentMethod.trim().toLowerCase(Locale.ROOT);
        return "bank".equals(m) || "vnpay".equals(m);
    }

    /**
     * Hạn thanh toán hiển thị: đơn {@code confirmed} + CK/Ví + payment chưa {@code completed},
     * không lưu cột DB — tính từ {@code updated_at} (hoặc {@code created_at}) + số ngày cấu hình.
     */
    public static Timestamp computeSyntheticPaymentDeadline(
            String orderStatus,
            String paymentMethod,
            String paymentStatus,
            Timestamp updatedAt,
            Timestamp createdAt) {
        if (orderStatus == null || !"confirmed".equalsIgnoreCase(orderStatus.trim())) {
            return null;
        }
        if (!isOnlinePaymentMethod(paymentMethod)) {
            return null;
        }
        String ps = paymentStatus == null ? "" : paymentStatus.trim().toLowerCase(Locale.ROOT);
        if ("completed".equals(ps)) {
            return null;
        }
        Timestamp base = updatedAt != null ? updatedAt : createdAt;
        if (base == null) return null;
        int days = AppConfig.orderPaymentDeadlineDays();
        return Timestamp.from(base.toInstant().plus(days, ChronoUnit.DAYS));
    }

    private static void enrichSyntheticPaymentDeadline(Order o) {
        if (o == null) return;
        o.setPaymentDueAt(computeSyntheticPaymentDeadline(
                o.getStatus(),
                o.getPaymentMethod(),
                o.getPaymentStatus(),
                o.getUpdatedAt(),
                o.getCreatedAt()));
    }

    private static void enrichSyntheticPaymentDeadline(List<Order> list) {
        if (list == null) return;
        for (Order o : list) {
            enrichSyntheticPaymentDeadline(o);
        }
    }

    public OrderUserInfo getOrderCustomerInfoByOrderId(int orderId) {
        return orderDao.getOrderCustomerInfoByOrderId(orderId);
    }

    public List<OrderProductDetail> getOrderItemDetailsByOrderId(int orderId) {
        return orderItemDao.getOrderItemDetailsByOrderId(orderId);
    }

    /**
     * Thay toàn bộ dòng hàng, tính lại tổng tiền theo giá sản phẩm hiện tại.
     * finalAmount = totalAmount + shippingFee - discountAmount
     */
    public boolean adminReplaceOrderItems(int orderId, List<AdminOrderLine> lines, Order orderPatch) {
        if (lines == null || lines.isEmpty()) return false;
        LinkedHashMap<Integer, Integer> merged = new LinkedHashMap<>();
        for (AdminOrderLine line : lines) {
            if (line.quantity <= 0) continue;
            int prev = merged.getOrDefault(line.productId, 0);
            merged.put(line.productId, prev + line.quantity);
        }
        if (merged.isEmpty()) return false;

        List<OrderItem> newItems = new ArrayList<>();
        double totalAmount = 0.0;
        for (Map.Entry<Integer, Integer> e : merged.entrySet()) {
            Product p = productDao.getProductById(e.getKey());
            if (p == null) return false;
            // Schema mới: order_items.variant_id, không phải product_id.
            // Lấy variant rẻ nhất (đã JOIN sẵn trong SELECT_BASE).
            int variantId = p.getVariantId();
            if (variantId <= 0) return false;
            double unit = p.getPrice();
            int qty = e.getValue();
            double sub = unit * qty;
            totalAmount += sub;
            OrderItem oi = new OrderItem();
            oi.setOrderId(orderId);
            oi.setVariantId(variantId);
            oi.setQuantity(qty);
            oi.setUnitPrice(unit);
            oi.setSubtotal(sub);
            oi.setFlashSaleItemId(null);
            newItems.add(oi);
        }

        double shippingFee = orderPatch.getShippingFee();
        double discountAmount = orderPatch.getDiscountAmount();
        double finalAmount = Math.max(0.0, totalAmount + shippingFee - discountAmount);
        orderPatch.setTotalAmount(totalAmount);
        orderPatch.setFinalAmount(finalAmount);

        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return false;
            conn.setAutoCommit(false);
            orderItemDao.deleteOrderItemsByOrderId(conn, orderId);
            if (!orderItemDao.createOrderItems(conn, newItems)) {
                conn.rollback();
                return false;
            }
            if (!orderDao.updateOrder(conn, orderPatch)) {
                conn.rollback();
                return false;
            }
            conn.commit();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static final class AdminOrderLine {
        public final int productId;
        public final int quantity;

        public AdminOrderLine(int productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
    /**
     * Tạo đơn hàng — entry point chính.
     * Trừ tồn kho (stock) ngay trong transaction để tránh oversell.
     * Nếu sản phẩm thuộc flash sale → cập nhật sold_count của flash_sale_items.
     */
    public Order createOrder(int userId, Map<Integer, CartItem> cart, String notes,
                             String receiveType, String deliveryMethod,
                             String paymentMethod, boolean invoiceRequest,
                             double shippingFeeParam) {
        if (userId <= 0 || cart == null || cart.isEmpty()) return null;

        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem it : cart.values()) {
            if (it == null || it.getProduct() == null) continue;
            int qty = Math.max(it.getQuantity(), 0);
            if (qty == 0) continue;
            int variantId = it.getProduct().getVariantId();
            if (variantId <= 0) continue;
            totalAmount += it.getPrice() * qty;

            OrderItem oi = new OrderItem();
            oi.setVariantId(variantId);
            oi.setQuantity(qty);
            oi.setUnitPrice(it.getPrice());
            oi.setSubtotal(it.getPrice() * qty);
            oi.setFlashSaleItemId(null);
            orderItems.add(oi);
        }
        double shippingFee = Math.max(0.0, shippingFeeParam);
        double discountAmount = 0.0;
        double finalAmount = Math.max(0.0, totalAmount + shippingFee - discountAmount);

        String orderCode = generateOrderCode();
        String status = "pending";
        String safeNotes = notes == null ? null : notes.trim();
        if (orderItems.isEmpty()) return null;

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderCode(orderCode);
        order.setStatus(status);
        order.setTotalAmount(totalAmount);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);
        order.setNotes(safeNotes);
        order.setReceiveType(receiveType == null ? null : receiveType.trim());
        order.setDeliveryMethod(deliveryMethod == null ? null : deliveryMethod.trim());
        order.setPaymentMethod(paymentMethod == null ? null : paymentMethod.trim());
        order.setInvoiceRequest(invoiceRequest);

        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return null;
            conn.setAutoCommit(false);

            // 1. Trừ tồn kho — nếu không đủ stock → rollback
            if (!deductStock(conn, orderItems)) {
                conn.rollback();
                return null;
            }

            // 2. Cập nhật flash sale sold_count (nếu có)
            updateFlashSaleSoldCount(conn, orderItems);

            // 3. Tạo đơn hàng
            int orderId = orderDao.createOrder(conn, order);
            if (orderId <= 0) { conn.rollback(); return null; }

            for (OrderItem oi : orderItems) { oi.setOrderId(orderId); }
            boolean ok = orderItemDao.createOrderItems(conn, orderItems);
            if (!ok) { conn.rollback(); return null; }

            // 4. Tạo payment record
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPaymentMethod(order.getPaymentMethod());
            payment.setPaymentStatus("pending");
            payment.setAmount(finalAmount);
            payment.setPaymentGateway(resolveGateway(order.getPaymentMethod()));
            int paymentId = paymentDao.createPayment(conn, payment);
            if (paymentId <= 0) { conn.rollback(); return null; }

            conn.commit();
            order.setId(orderId);
            return order;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Overload không có phí ship (mặc định = 0). */
    public Order createOrder(int userId, Map<Integer, CartItem> cart, String notes,
                             String receiveType, String deliveryMethod,
                             String paymentMethod, boolean invoiceRequest) {
        return createOrder(userId, cart, notes, receiveType, deliveryMethod, paymentMethod, invoiceRequest, 0.0);
    }

    /** Overload đơn giản nhất (dùng cho test/legacy). */
    public Order createOrder(int userId, Map<Integer, CartItem> cart, String notes) {
        return createOrder(userId, cart, notes, null, null, null, false, 0.0);
    }

    /**
     * Hoàn lại tồn kho khi hủy đơn.
     * Gọi khi khách hủy đơn (pending) hoặc admin hủy đơn.
     */
    public boolean cancelOrderAndRestoreStock(int orderId) {
        Order order = orderDao.getOrderById(orderId);
        if (order == null) return false;

        List<OrderItem> items = orderItemDao.getOrderItemsByOrderId(orderId);

        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return false;
            conn.setAutoCommit(false);

            // Hoàn stock
            for (OrderItem oi : items) {
                String sql = "UPDATE product_variants SET stock_quantity = COALESCE(stock_quantity, 0) + ? WHERE id = ?";
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, oi.getQuantity());
                    ps.setInt(2, oi.getVariantId());
                    ps.executeUpdate();
                }
                // Hoàn flash sale sold_count nếu có
                if (oi.getFlashSaleItemId() != null) {
                    String fsSql = "UPDATE flash_sale_items SET sold_count = GREATEST(0, sold_count - ?) WHERE id = ?";
                    try (java.sql.PreparedStatement ps = conn.prepareStatement(fsSql)) {
                        ps.setInt(1, oi.getQuantity());
                        ps.setInt(2, oi.getFlashSaleItemId());
                        ps.executeUpdate();
                    }
                }
            }

            // Cập nhật trạng thái đơn
            String sql = "UPDATE orders SET status = 'cancelled' WHERE id = ?";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Tăng sold_count của product_variants khi đơn hàng hoàn thành (delivered/completed).
     * Gọi 1 lần khi admin chuyển status sang delivered.
     */
    public void incrementSoldCountForOrder(int orderId) {
        List<OrderItem> items = orderItemDao.getOrderItemsByOrderId(orderId);
        if (items == null || items.isEmpty()) return;

        String sql = "UPDATE product_variants SET sold_count = COALESCE(sold_count, 0) + ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return;
            for (OrderItem oi : items) {
                try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, oi.getQuantity());
                    ps.setInt(2, oi.getVariantId());
                    ps.executeUpdate();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── Private helpers ────────────────────────────────────────────────

    /**
     * Trừ stock trong transaction. Dùng WHERE stock_quantity >= ? để tránh oversell.
     * Trả false nếu bất kỳ variant nào không đủ hàng.
     */
    private boolean deductStock(Connection conn, List<OrderItem> items) throws java.sql.SQLException {
        String sql = "UPDATE product_variants SET stock_quantity = stock_quantity - ? " +
                     "WHERE id = ? AND COALESCE(stock_quantity, 0) >= ?";
        for (OrderItem oi : items) {
            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, oi.getQuantity());
                ps.setInt(2, oi.getVariantId());
                ps.setInt(3, oi.getQuantity());
                int affected = ps.executeUpdate();
                if (affected == 0) {
                    // Không đủ tồn kho
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Cập nhật sold_count cho flash_sale_items (nếu variant đang trong flash sale active).
     * Không fail transaction nếu không tìm thấy flash sale — chỉ là bonus.
     */
    private void updateFlashSaleSoldCount(Connection conn, List<OrderItem> items) throws java.sql.SQLException {
        String findSql = "SELECT id FROM flash_sale_items WHERE variant_id = ? AND is_active = 1 " +
                         "AND (start_time IS NULL OR start_time <= NOW()) " +
                         "AND (end_time IS NULL OR end_time >= NOW()) LIMIT 1";
        String updateSql = "UPDATE flash_sale_items SET sold_count = sold_count + ? WHERE id = ?";

        for (OrderItem oi : items) {
            try (java.sql.PreparedStatement findPs = conn.prepareStatement(findSql)) {
                findPs.setInt(1, oi.getVariantId());
                try (java.sql.ResultSet rs = findPs.executeQuery()) {
                    if (rs.next()) {
                        int flashSaleItemId = rs.getInt("id");
                        oi.setFlashSaleItemId(flashSaleItemId);
                        try (java.sql.PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                            updatePs.setInt(1, oi.getQuantity());
                            updatePs.setInt(2, flashSaleItemId);
                            updatePs.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    /**
     * Sinh mã đơn hàng unique: ORD + timestamp + 4 ký tự random.
     */
    private static String generateOrderCode() {
        String base = "ORD" + System.currentTimeMillis();
        int rand = (int) (Math.random() * 10000);
        return base + String.format("%04d", rand);
    }

    private static String resolveGateway(String paymentMethod) {
        if (paymentMethod == null) return null;
        String m = paymentMethod.trim().toLowerCase();
        if ("cod".equals(m))    return "cash";
        if ("bank".equals(m))   return "mock_bank";
        if ("vnpay".equals(m))  return "vnpay";
        return m;
    }
}

