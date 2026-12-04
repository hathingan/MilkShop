package vn.edu.hcmuaf.fit.project.controller.order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.dao.profile.UserAddressDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.cart.CartItem;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.profile.UserAddress;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.payment.VNPayService;
import vn.edu.hcmuaf.fit.project.services.shipping.ShippingService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "CheckoutController", value = "/thanh-toan")
public class CheckoutController extends HttpServlet {
    private final transient OrderService orderService = new OrderService();
    private final transient UserAddressDao userAddressDao = new UserAddressDao();
    private final transient UserDao userDao = new UserDao();
    private final transient VNPayService vnPayService = new VNPayService();
    private final transient ShippingService shippingService = new ShippingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");


        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("auth") : null;
        if (user == null) {
            String target = request.getRequestURI();
            if (request.getQueryString() != null) target += "?" + request.getQueryString();
            response.sendRedirect(request.getContextPath() + "/login?redirect=" + java.net.URLEncoder.encode(target, java.nio.charset.StandardCharsets.UTF_8));
            return;
        }

        Map<Integer, CartItem> cart = getCart(session);
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/gio-hang");
            return;
        }

        bindCartSummary(request, cart);
        List<UserAddress> addresses = userAddressDao.findByUserId(user.getId());
        UserAddress defaultAddress = getDefaultAddress(addresses);
        request.setAttribute("checkoutAddresses", addresses);
        request.setAttribute("checkoutAddressManageUrl",
                request.getContextPath() + "/ca-nhan/dia-chi?open=create&returnTo="
                        + java.net.URLEncoder.encode(request.getContextPath() + "/thanh-toan", java.nio.charset.StandardCharsets.UTF_8));
        if (defaultAddress != null) {
            request.setAttribute("checkoutPhone", safe(defaultAddress.getPhoneNumber()));
            request.setAttribute("checkoutAddress", formatAddress(defaultAddress));
            request.setAttribute("checkoutAddressId", defaultAddress.getId());
        } else {
            request.setAttribute("checkoutPhone", "");
            request.setAttribute("checkoutAddress", "");
            request.setAttribute("checkoutAddressId", "");
            request.setAttribute("checkoutNoAddress", true);
        }
        String receiveType = safe(request.getParameter("receive_type"));
        request.setAttribute("checkoutReceiveType", receiveType.isEmpty() ? "delivery" : receiveType);
        request.getRequestDispatcher("/JSP/order/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("auth") : null;
        Map<Integer, CartItem> cart = getCart(session);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/gio-hang");
            return;
        }

        String phone = safe(request.getParameter("phone"));
        String address = safe(request.getParameter("address"));
        String notes = safe(request.getParameter("notes"));
        Integer selectedAddressId = parsePositiveInt(request.getParameter("selectedAddressId"));
        String receiveType = safe(request.getParameter("receive_type"));
        if (receiveType.isEmpty()) receiveType = "delivery";
        String deliveryMethod = safe(request.getParameter("deliveryMethod"));
        if (deliveryMethod.isEmpty()) deliveryMethod = "standard";
        List<UserAddress> addresses = userAddressDao.findByUserId(user.getId());

        boolean isPickup = "pickup".equalsIgnoreCase(receiveType);
        request.setAttribute("checkoutAddressManageUrl",
                request.getContextPath() + "/ca-nhan/dia-chi?open=create&returnTo="
                        + java.net.URLEncoder.encode(request.getContextPath() + "/thanh-toan", java.nio.charset.StandardCharsets.UTF_8));
        if (!isPickup && selectedAddressId != null) {
            UserAddress chosen = userAddressDao.findByIdAndUser(selectedAddressId, user.getId());
            if (chosen == null) {
                bindCartSummary(request, cart);
                request.setAttribute("checkoutAddresses", addresses);
                request.setAttribute("checkoutAddressId", "");
                request.setAttribute("checkoutPhone", phone.isEmpty() ? safe(user.getPhone()) : phone);
                request.setAttribute("checkoutAddress", address.isEmpty() ? safe(user.getAddress()) : address);
                request.setAttribute("checkoutError", "Địa chỉ đã chọn không hợp lệ. Vui lòng chọn lại.");
                request.setAttribute("checkoutReceiveType", receiveType);
                request.getRequestDispatcher("/JSP/order/checkout.jsp").forward(request, response);
                return;
            }
            address = formatAddress(chosen);
        }

        if (!isPickup && selectedAddressId == null) {
            bindCartSummary(request, cart);
            request.setAttribute("checkoutAddresses", addresses);
            request.setAttribute("checkoutAddressId", "");
            request.setAttribute("checkoutPhone", "");
            request.setAttribute("checkoutAddress", "");
            request.setAttribute("checkoutError", "Bạn chưa có địa chỉ giao hàng. Vui lòng thêm địa chỉ trong Sổ địa chỉ.");
            request.setAttribute("checkoutNoAddress", addresses == null || addresses.isEmpty());
            request.setAttribute("checkoutReceiveType", receiveType);
            request.getRequestDispatcher("/JSP/order/checkout.jsp").forward(request, response);
            return;
        }

        if (phone.isEmpty() || (!isPickup && address.isEmpty())) {
            bindCartSummary(request, cart);
            request.setAttribute("checkoutAddresses", addresses);
            request.setAttribute("checkoutAddressId", selectedAddressId == null ? "" : selectedAddressId);
            request.setAttribute("checkoutPhone", phone.isEmpty() ? safe(user.getPhone()) : phone);
            request.setAttribute("checkoutAddress", address.isEmpty() ? safe(user.getAddress()) : address);
            request.setAttribute("checkoutError", isPickup
                    ? "Vui lòng nhập số điện thoại."
                    : "Vui lòng nhập đầy đủ số điện thoại và địa chỉ giao hàng.");
            request.setAttribute("checkoutReceiveType", receiveType);
            request.getRequestDispatcher("/JSP/order/checkout.jsp").forward(request, response);
            return;
        }

        String pay = safe(request.getParameter("paymentMethod"));
        boolean invoiceRequest = "1".equals(request.getParameter("invoiceRequest"));
        String cleanNotes = notes.isEmpty() ? null : notes;
        String finalDeliveryMethod = isPickup ? null : deliveryMethod;

        // Tính phí vận chuyển
        double shippingFee = 0.0;
        if (!isPickup && "express".equals(deliveryMethod)) {
            int districtId = parseIntSafe(request.getParameter("shippingDistrictId"));
            String wardCode = safe(request.getParameter("shippingWardCode"));
            // Tính tổng giá trị hàng để bảo hiểm
            long cartValue = 0;
            for (CartItem it : cart.values()) {
                if (it != null) cartValue += Math.round(it.getTotalPrice());
            }

            // Nếu frontend chưa resolve được mã GHN → server tự resolve từ tên địa chỉ
            if (districtId <= 0 && !address.isEmpty()) {
                String[] addrParts = address.split(",");
                String province = addrParts.length >= 1 ? addrParts[addrParts.length - 1].trim() : "";
                String district = addrParts.length >= 2 ? addrParts[addrParts.length - 2].trim() : "";
                String ward = addrParts.length >= 3 ? addrParts[addrParts.length - 3].trim() : "";
                ShippingService.GhnLocation loc = shippingService.resolveLocation(province, district, ward);
                if (loc != null && loc.districtId > 0) {
                    districtId = loc.districtId;
                    wardCode = loc.wardCode;
                }
            }

            if (districtId > 0) {
                ShippingService.ShippingResult shipResult =
                        shippingService.calculateFee(districtId, wardCode, 1, 500, cartValue);
                shippingFee = shipResult.fee;
            } else {
                shippingFee = 25000;
            }
        }
        // standard + pickup = miễn phí ship

        // Đồng bộ thông tin nhận hàng hiện tại để trang quản trị/chi tiết đơn dùng nhất quán.
        userDao.updatePhoneAndAddress(user.getId(), phone, isPickup ? safe(user.getAddress()) : address);

        Order created = orderService.createOrder(user.getId(), cart, cleanNotes, receiveType, finalDeliveryMethod, pay, invoiceRequest, shippingFee);
        if (created == null || created.getId() <= 0) {
            bindCartSummary(request, cart);
            request.setAttribute("checkoutAddresses", addresses);
            request.setAttribute("checkoutAddressId", selectedAddressId == null ? "" : selectedAddressId);
            request.setAttribute("checkoutPhone", phone);
            request.setAttribute("checkoutAddress", address);
            request.setAttribute("checkoutError", "Không thể tạo đơn hàng. Vui lòng thử lại.");
            request.setAttribute("checkoutReceiveType", receiveType);
            request.getRequestDispatcher("/JSP/order/checkout.jsp").forward(request, response);
            return;
        }

//        if (session != null) session.removeAttribute("cart");
//
//        // Xóa giỏ hàng trong DB
//        new vn.edu.hcmuaf.fit.project.dao.cart.CartDao().clearCart(user.getId());
//
//        // ── Luôn redirect về trang đặt hàng thành công ──────────────────
//        // Nếu VNPay → user sẽ thanh toán sau từ trang chi tiết đơn hàng.
//        response.sendRedirect(request.getContextPath() + "/dat-hang-thanh-cong?orderId=" + created.getId());
//    }

        if (session != null) {
            session.removeAttribute("cart");
        }

// xóa giỏ hàng trong db
        new vn.edu.hcmuaf.fit.project.dao.cart.CartDao().clearCart(user.getId());

// nếu chọn vnpay thì chuyển thẳng sang trang thanh toán
        if ("vnpay".equalsIgnoreCase(pay)) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/thanh-toan/vnpay?orderId="
                            + created.getId()
            );
            return;
        }

// các phương thức thanh toán khác
        response.sendRedirect(
                request.getContextPath()
                        + "/dat-hang-thanh-cong?orderId="
                        + created.getId()
        );
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        if (session == null) return null;
        Object o = session.getAttribute("cart");
        if (o instanceof Map) return (Map<Integer, CartItem>) o;
        return null;
    }



    private void bindCartSummary(HttpServletRequest request, Map<Integer, CartItem> cart) {
        List<CartItem> items = new ArrayList<>();
        int totalQuantity = 0;
        double totalAmount = 0.0;
        if (cart != null && !cart.isEmpty()) {
            for (CartItem item : cart.values()) {
                if (item == null || item.getProduct() == null) continue;
                items.add(item);
                totalQuantity += Math.max(item.getQuantity(), 0);
                totalAmount += item.getTotalPrice();
            }
        }
        request.setAttribute("cartItems", items);
        request.setAttribute("cartTotalQuantity", totalQuantity);
        request.setAttribute("cartTotalAmount", totalAmount);
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private int parseIntSafe(String s) {
        if (s == null || s.isBlank()) return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Integer parsePositiveInt(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            int v = Integer.parseInt(s.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private UserAddress getDefaultAddress(List<UserAddress> addresses) {
        if (addresses == null || addresses.isEmpty()) return null;
        for (UserAddress a : addresses) {
            if (a != null && a.isDefaultAddress()) return a;
        }
        return addresses.get(0);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) ip = ip.split(",")[0].trim();
        return ip == null ? "127.0.0.1" : ip;
    }

    private String formatAddress(UserAddress a) {
        if (a == null) return "";
        String[] parts = {
                safe(a.getStreetAddress()),
                safe(a.getWard()),
                safe(a.getDistrict()),
                safe(a.getProvince())
        };
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(p);
        }
        return sb.toString();
    }
}

