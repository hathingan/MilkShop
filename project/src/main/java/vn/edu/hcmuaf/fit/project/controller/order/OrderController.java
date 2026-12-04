package vn.edu.hcmuaf.fit.project.controller.order;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.PaymentService;
import vn.edu.hcmuaf.fit.project.services.shipping.ShipmentService;
import vn.edu.hcmuaf.fit.project.util.OrderGson;

import java.io.IOException;
import java.lang.reflect.Type;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import vn.edu.hcmuaf.fit.project.model.order.OrderUserInfo;

@WebServlet(name = "OrderAdmin", urlPatterns = {"/api/admin/orders", "/api/admin/orders/*"})
public class OrderController extends HttpServlet {
    /** Dùng khi so sánh ngày đặt với dateFrom/dateTo (input yyyy-MM-dd). */
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final transient OrderService orderService = new OrderService();
    private final transient PaymentService paymentService = new PaymentService();
    private final transient ShipmentService shipmentService = new ShipmentService();
    private final transient UserDao userDao = new UserDao();
    private final transient Gson gson = OrderGson.withNullSerialized();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            if (!isAdmin(request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Forbidden");
                writeJson(response, payload);
                return;
            }

            Integer orderId = parseIdFromPath(request.getPathInfo());
            if (orderId == null) {
                List<Map<String, Object>> enriched = orderService.getAllOrdersWithUserName();
                String q = request.getParameter("q");
                String statusParam = normalizeStatusFilter(request.getParameter("status"));
                LocalDate dateFrom = parseDateParam(request.getParameter("dateFrom"));
                LocalDate dateTo = parseDateParam(request.getParameter("dateTo"));

                List<Map<String, Object>> filtered = new ArrayList<>();
                for (Map<String, Object> row : enriched) {
                    if (!rowMatchesKeyword(row, q)) continue;
                    if (statusParam != null && !statusParam.equalsIgnoreCase(rowString(row, "status"))) {
                        continue;
                    }
                    if (!rowMatchesDateRange(row, dateFrom, dateTo)) continue;
                    filtered.add(row);
                }

                int size = parseSize(request.getParameter("size"));
                int total = filtered.size();
                int maxPage = total == 0 ? 0 : (total - 1) / size;
                int currentPage = parsePage(request.getParameter("page"));
                if (currentPage < 0) currentPage = 0;
                if (currentPage > maxPage) currentPage = maxPage;

                int start = currentPage * size;
                int end = Math.min(start + size, total);
                List<Map<String, Object>> pageData = start < end ? filtered.subList(start, end) : List.of();

                Map<String, Object> payload = new HashMap<>();
                payload.put("success", true);
                payload.put("count", total);
                payload.put("size", size);
                payload.put("page", maxPage);
                payload.put("currentPage", currentPage);
                payload.put("data", pageData);
                writeJson(response, payload);
                return;
            }

            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Order not found");
                writeJson(response, payload);
                return;
            }
            OrderUserInfo info = orderService.getOrderCustomerInfoByOrderId(orderId);
            if (info == null && order.getUserId() > 0) {
                User u = userDao.findById(order.getUserId());
                if (u != null) {
                    info = new OrderUserInfo();
                    info.setUserId(u.getId());
                    info.setFullName(u.getFull_name());
                    info.setPhone(u.getPhone());
                    info.setAddress(u.getAddress());
                }
            }
            String phone = "";
            String address = "";
            if (info != null) {
                if (info.getPhone() != null) phone = info.getPhone();
                if (info.getAddress() != null) address = info.getAddress();
            }

            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> orderMap = gson.fromJson(gson.toJson(order), mapType);
            orderMap.put("phone", phone);
            orderMap.put("address", address);

            Map<String, Object> data = new HashMap<>();
            data.put("order", orderMap);
            data.put("items", orderService.getOrderItemDetailsByOrderId(orderId));
            data.put("phone", phone);
            data.put("address", address);
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            payload.put("data", data);
            writeJson(response, payload);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", false);
            payload.put("message", "Server error: " + e.getClass().getSimpleName());
            payload.put("detail", e.getMessage());
            writeJson(response, payload);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            if (!isAdmin(request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Forbidden");
                writeJson(response, payload);
                return;
            }

            Integer orderId = parseIdFromPath(request.getPathInfo());
            if (orderId == null || orderId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Missing/invalid order_id in path");
                writeJson(response, payload);
                return;
            }

            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Order not found");
                writeJson(response, payload);
                return;
            }
            String previousStatus = order.getStatus();

            Map<String, Object> body = readJsonObject(request);

            boolean replaceItems = body.containsKey("items");
            List<OrderService.AdminOrderLine> itemLines = null;
            if (replaceItems) {
                Object rawItems = body.get("items");
                if (!(rawItems instanceof List)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "items must be an array");
                    writeJson(response, payload);
                    return;
                }
                List<?> rawList = (List<?>) rawItems;
                itemLines = new ArrayList<>();
                for (Object el : rawList) {
                    if (!(el instanceof Map)) {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        Map<String, Object> payload = new HashMap<>();
                        payload.put("success", false);
                        payload.put("message", "Each item must be an object with productId and quantity");
                        writeJson(response, payload);
                        return;
                    }
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) el;
                    Object pid = m.get("productId");
                    Object qty = m.get("quantity");
                    if (!(pid instanceof Number) || !(qty instanceof Number)) {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        Map<String, Object> payload = new HashMap<>();
                        payload.put("success", false);
                        payload.put("message", "productId and quantity must be numbers");
                        writeJson(response, payload);
                        return;
                    }
                    itemLines.add(new OrderService.AdminOrderLine(((Number) pid).intValue(), ((Number) qty).intValue()));
                }
                if (itemLines.isEmpty()) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Cần ít nhất một dòng sản phẩm");
                    writeJson(response, payload);
                    return;
                }
            }

            if (body.containsKey("phone") || body.containsKey("address")) {
                int uid = order.getUserId();
                if (uid <= 0) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Đơn hàng không gắn người dùng hợp lệ");
                    writeJson(response, payload);
                    return;
                }
                User customer = userDao.findById(uid);
                if (customer == null) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Không tìm thấy người dùng");
                    writeJson(response, payload);
                    return;
                }
                if (body.containsKey("phone") && body.get("phone") != null && !(body.get("phone") instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "phone must be a string");
                    writeJson(response, payload);
                    return;
                }
                if (body.containsKey("address") && body.get("address") != null && !(body.get("address") instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "address must be a string");
                    writeJson(response, payload);
                    return;
                }
            }

            // Supported fields for update: status, notes, totalAmount, shippingFee, discountAmount, finalAmount,
            // receiveType, deliveryMethod, paymentMethod, invoiceRequest
            if (body.containsKey("status")) {
                Object v = body.get("status");
                if (v != null && !(v instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "status must be a string");
                    writeJson(response, payload);
                    return;
                }
                order.setStatus((String) v);
            }
            if (body.containsKey("notes")) {
                Object v = body.get("notes");
                if (v != null && !(v instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "notes must be a string or null");
                    writeJson(response, payload);
                    return;
                }
                order.setNotes((String) v);
            }
            if (body.containsKey("receiveType")) {
                Object v = body.get("receiveType");
                if (v != null && !(v instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "receiveType must be a string or null");
                    writeJson(response, payload);
                    return;
                }
                order.setReceiveType((String) v);
            }
            if (body.containsKey("deliveryMethod")) {
                Object v = body.get("deliveryMethod");
                if (v != null && !(v instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "deliveryMethod must be a string or null");
                    writeJson(response, payload);
                    return;
                }
                order.setDeliveryMethod((String) v);
            }
            if (body.containsKey("paymentMethod")) {
                Object v = body.get("paymentMethod");
                if (v != null && !(v instanceof String)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "paymentMethod must be a string or null");
                    writeJson(response, payload);
                    return;
                }
                order.setPaymentMethod((String) v);
            }
            if (body.containsKey("invoiceRequest")) {
                Object v = body.get("invoiceRequest");
                if (v == null) {
                    order.setInvoiceRequest(false);
                } else if (v instanceof Boolean) {
                    order.setInvoiceRequest((Boolean) v);
                } else if (v instanceof Number) {
                    order.setInvoiceRequest(((Number) v).intValue() != 0);
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "invoiceRequest must be a boolean (or 0/1)");
                    writeJson(response, payload);
                    return;
                }
            }
            if (body.containsKey("totalAmount") && !replaceItems) {
                Object v = body.get("totalAmount");
                if (!(v instanceof Number)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "totalAmount must be a number");
                    writeJson(response, payload);
                    return;
                }
                order.setTotalAmount(((Number) v).doubleValue());
            }
            if (body.containsKey("shippingFee")) {
                Object v = body.get("shippingFee");
                if (!(v instanceof Number)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "shippingFee must be a number");
                    writeJson(response, payload);
                    return;
                }
                order.setShippingFee(((Number) v).doubleValue());
            }
            if (body.containsKey("discountAmount")) {
                Object v = body.get("discountAmount");
                if (!(v instanceof Number)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "discountAmount must be a number");
                    writeJson(response, payload);
                    return;
                }
                order.setDiscountAmount(((Number) v).doubleValue());
            }
            if (body.containsKey("finalAmount") && !replaceItems) {
                Object v = body.get("finalAmount");
                if (!(v instanceof Number)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "finalAmount must be a number");
                    writeJson(response, payload);
                    return;
                }
                order.setFinalAmount(((Number) v).doubleValue());
            }

            String newStatusLower = order.getStatus() == null ? "" : order.getStatus().trim().toLowerCase(Locale.ROOT);
            if ("shipping".equals(newStatusLower) && OrderService.isOnlinePaymentMethod(order.getPaymentMethod())) {
                Payment payRow = paymentService.getPaymentByOrderId(orderId);
                if (payRow == null || !"completed".equalsIgnoreCase(payRow.getPaymentStatus())) {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Đơn chuyển khoản / ví chỉ chuyển sang «Đang giao» sau khi thanh toán đã hoàn tất.");
                    writeJson(response, payload);
                    return;
                }
            }

            boolean deferShipmentValidation = Boolean.TRUE.equals(body.get("deferShipmentValidation"));
            boolean skipShipmentAutoEvent = Boolean.TRUE.equals(body.get("skipShipmentAutoEvent"));
            if (!deferShipmentValidation
                    && !skipShipmentAutoEvent
                    && (becameStatus(previousStatus, order.getStatus(), "shipping")
                    || becameStatus(previousStatus, order.getStatus(), "delivered"))) {
                try {
                    shipmentService.validateOrderStatusShipmentTransition(orderId, order.getStatus());
                } catch (IllegalStateException ex) {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", ex.getMessage());
                    writeJson(response, payload);
                    return;
                }
            }

            boolean ok;
            if (replaceItems) {
                ok = orderService.adminReplaceOrderItems(orderId, itemLines, order);
                if (!ok) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Không thể cập nhật sản phẩm (kiểm tra mã SP hoặc dữ liệu)");
                    writeJson(response, payload);
                    return;
                }
                order = orderService.getOrderById(orderId);
            } else {
                ok = orderService.updateOrder(order);
                if (!ok) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Update failed");
                    writeJson(response, payload);
                    return;
                }
            }

            if (body.containsKey("phone") || body.containsKey("address")) {
                int uid = order.getUserId();
                User customer = userDao.findById(uid);
                if (customer == null) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Không tìm thấy người dùng để cập nhật SĐT / địa chỉ");
                    writeJson(response, payload);
                    return;
                }
                String newPhone = body.containsKey("phone") ? (String) body.get("phone") : customer.getPhone();
                String newAddress = body.containsKey("address") ? (String) body.get("address") : customer.getAddress();
                boolean userOk = userDao.updatePhoneAndAddress(uid, newPhone, newAddress);
                if (!userOk) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("success", false);
                    payload.put("message", "Cập nhật SĐT / địa chỉ thất bại");
                    writeJson(response, payload);
                    return;
                }
            }

            if (becameConfirmed(previousStatus, order.getStatus())) {
                shipmentService.appendOrderConfirmedEvent(order.getId());
            }
            if (!skipShipmentAutoEvent
                    && (becameStatus(previousStatus, order.getStatus(), "shipping")
                    || becameStatus(previousStatus, order.getStatus(), "delivered"))) {
                shipmentService.appendOrderStatusShipmentEvent(order.getId(), order.getStatus());
            }

            // Tăng sold_count khi đơn chuyển sang delivered
            if (order != null && "delivered".equalsIgnoreCase(order.getStatus())) {
                orderService.incrementSoldCountForOrder(order.getId());
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            payload.put("data", order);
            writeJson(response, payload);
        } catch (IllegalStateException e) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", false);
            payload.put("message", e.getMessage());
            writeJson(response, payload);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", false);
            payload.put("message", "Server error: " + e.getClass().getSimpleName());
            payload.put("detail", e.getMessage());
            writeJson(response, payload);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            if (!isAdmin(request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Forbidden");
                writeJson(response, payload);
                return;
            }

            Integer orderId = parseIdFromPath(request.getPathInfo());
            if (orderId == null || orderId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Missing/invalid order_id in path");
                writeJson(response, payload);
                return;
            }

            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Order not found");
                writeJson(response, payload);
                return;
            }

            boolean cancelled = orderService.cancelOrderAndRestoreStock(orderId);
            if (!cancelled) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                Map<String, Object> payload = new HashMap<>();
                payload.put("success", false);
                payload.put("message", "Cancel order failed");
                writeJson(response, payload);
                return;
            }
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            payload.put("cancelled", true);
            payload.put("order_id", orderId);
            writeJson(response, payload);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", false);
            payload.put("message", "Server error: " + e.getClass().getSimpleName());
            payload.put("detail", e.getMessage());
            writeJson(response, payload);
        }
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }

    private Integer parseIdFromPath(String pathInfo) {
        if (pathInfo == null) return null;
        String trimmed = pathInfo.trim();
        if (trimmed.isEmpty() || "/".equals(trimmed)) return null;
        if (trimmed.startsWith("/")) trimmed = trimmed.substring(1);
        int slash = trimmed.indexOf('/');
        if (slash >= 0) trimmed = trimmed.substring(0, slash);
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, Object> readJsonObject(HttpServletRequest request) throws IOException {
        String json = request.getReader().lines().reduce("", (a, b) -> a + b);
        if (json == null || json.isBlank()) return new HashMap<>();
        Type type = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> map = gson.fromJson(json, type);
        return map == null ? new HashMap<>() : map;
    }

    private boolean isAdmin(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) return false;
        Object authObj = session.getAttribute("auth");
        if (!(authObj instanceof User)) return false;
        User user = (User) authObj;
        return user.getRole() != null && user.getRole().equalsIgnoreCase("admin");
    }

    private int parsePage(String page) {
        if (page == null || page.isBlank()) return 0;
        try {
            return Integer.parseInt(page.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseSize(String size) {
        if (size == null || size.isBlank()) return 10;
        try {
            int v = Integer.parseInt(size.trim());
            if (v == 20 || v == 50) return v;
        } catch (NumberFormatException ignored) {
        }
        return 10;
    }

    private static String normalizeStatusFilter(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String t = raw.trim().toLowerCase(Locale.ROOT);
        if ("pending".equals(t) || "confirmed".equals(t) || "shipping".equals(t)
                || "delivered".equals(t) || "cancelled".equals(t)) {
            return t;
        }
        return null;
    }

    private static LocalDate parseDateParam(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Giá trị chuỗi từ map (key có thể map tới null — getOrDefault không thay thế null). */
    private static String rowString(Map<String, Object> row, String key) {
        Object v = row.get(key);
        if (v == null) return "";
        return String.valueOf(v).trim();
    }

    private static boolean becameConfirmed(String previousStatus, String currentStatus) {
        return becameStatus(previousStatus, currentStatus, "confirmed");
    }

    private static boolean becameStatus(String previousStatus, String currentStatus, String targetStatus) {
        String prev = previousStatus == null ? "" : previousStatus.trim().toLowerCase(Locale.ROOT);
        String cur = currentStatus == null ? "" : currentStatus.trim().toLowerCase(Locale.ROOT);
        String target = targetStatus == null ? "" : targetStatus.trim().toLowerCase(Locale.ROOT);
        return !target.equals(prev) && target.equals(cur);
    }

    private static boolean rowMatchesKeyword(Map<String, Object> row, String q) {
        if (q == null || q.isBlank()) return true;
        String needle = q.trim().toLowerCase(Locale.ROOT);
        String oc = rowString(row, "orderCode").toLowerCase(Locale.ROOT);
        String un = rowString(row, "userName").toLowerCase(Locale.ROOT);
        String ph = rowString(row, "phone").toLowerCase(Locale.ROOT);
        return oc.contains(needle) || un.contains(needle) || ph.contains(needle);
    }

    private static boolean rowMatchesDateRange(Map<String, Object> row, LocalDate from, LocalDate to) {
        if (from == null && to == null) return true;
        LocalDate d = extractLocalDate(row.get("createdAt"));
        if (d == null) return false;
        if (from != null && d.isBefore(from)) return false;
        if (to != null && d.isAfter(to)) return false;
        return true;
    }

    private static LocalDate extractLocalDate(Object createdAt) {
        if (createdAt == null) return null;
        if (createdAt instanceof Timestamp ts) {
            return ts.toInstant().atZone(APP_ZONE).toLocalDate();
        }
        if (createdAt instanceof java.util.Date d) {
            return d.toInstant().atZone(APP_ZONE).toLocalDate();
        }
        if (createdAt instanceof LocalDateTime ldt) {
            return ldt.atZone(APP_ZONE).toLocalDate();
        }
        if (createdAt instanceof LocalDate ld) {
            return ld;
        }
        return null;
    }
}

