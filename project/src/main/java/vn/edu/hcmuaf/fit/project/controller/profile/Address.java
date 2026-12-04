package vn.edu.hcmuaf.fit.project.controller.profile;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.dao.profile.UserAddressDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.profile.UserAddress;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "Address", value = "/ca-nhan/dia-chi")
public class Address extends HttpServlet {

    private final UserAddressDao userAddressDao = new UserAddressDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = resolveCurrentUser(request, response);
        if (currentUser == null) {
            return;
        }

        String returnTo = normalizeReturnTo(request, request.getParameter("returnTo"));
        request.setAttribute("returnTo", returnTo == null ? "" : returnTo);
        request.setAttribute("autoOpenAddressModal", "create".equalsIgnoreCase(safeParam(request.getParameter("open"))));
        List<UserAddress> addresses = userAddressDao.findByUserId(currentUser.getId());
        request.setAttribute("addresses", addresses);
        request.getRequestDispatcher("/JSP/profile/address.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User currentUser = resolveCurrentUser(request, response);
        if (currentUser == null) {
            return;
        }
        String returnTo = normalizeReturnTo(request, request.getParameter("returnTo"));

        String action = safeParam(request.getParameter("action"));
        if ("make-default".equals(action)) {
            handleMakeDefault(request, response, currentUser, returnTo);
            return;
        }

        Integer addressId = parsePositiveInt(request.getParameter("addressId"));
        String receiverName = safeParam(request.getParameter("fullName"));
        String phoneNumber = normalizeVietnamPhone(request.getParameter("phone")
        );
        String province = safeParam(request.getParameter("province"));
        String district = safeParam(request.getParameter("district"));
        String ward = safeParam(request.getParameter("ward"));
        String streetAddress = safeParam(request.getParameter("streetAddress"));
        boolean isDefault = "true".equalsIgnoreCase(request.getParameter("isDefault"));

        if (receiverName.isBlank() || phoneNumber.isBlank() || province.isBlank() ||
                district.isBlank() || ward.isBlank() || streetAddress.isBlank()) {
            forwardWithError("Vui lòng nhập đầy đủ thông tin bắt buộc.", request, response, currentUser, returnTo, true);
            return;
        }

        // Kiểm tra định dạng số điện thoại Việt Nam
        if (!isValidVietnamPhone(phoneNumber)) {
            request.setAttribute("formPhone", phoneNumber);

            forwardWithError(
                    "Số điện thoại không hợp lệ. Vui lòng nhập số di động Việt Nam gồm 10 chữ số.",
                    request,
                    response,
                    currentUser,
                    returnTo,
                    true
            );

            return;
        }

        UserAddress address = new UserAddress();
        address.setUserId(currentUser.getId());
        address.setReceiverName(receiverName);
        address.setPhoneNumber(phoneNumber);
        address.setProvince(province);
        address.setDistrict(district);
        address.setWard(ward);
        address.setStreetAddress(streetAddress);
        address.setDefaultAddress(isDefault);

        boolean success;
        if (addressId != null) {
            address.setId(addressId);
            UserAddress existing = userAddressDao.findByIdAndUser(addressId, currentUser.getId());
            if (existing == null) {
                forwardWithError("Địa chỉ không tồn tại hoặc đã bị xoá.", request, response, currentUser, returnTo, false);
                return;
            }
            success = userAddressDao.update(address, isDefault);
        } else {
            success = userAddressDao.insert(address, isDefault);
        }

        if (!success) {
            forwardWithError("Không thể lưu địa chỉ. Vui lòng thử lại sau.", request, response, currentUser, returnTo, addressId == null);
            return;
        }

        if (addressId == null && returnTo != null) {
            response.sendRedirect(returnTo);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/ca-nhan/dia-chi");
    }

    private void handleMakeDefault(HttpServletRequest request, HttpServletResponse response, User user, String returnTo)
            throws IOException, ServletException {
        Integer addressId = parsePositiveInt(request.getParameter("addressId"));
        if (addressId == null) {
            forwardWithError("Không xác định được địa chỉ cần đặt mặc định.", request, response, user, returnTo, false);
            return;
        }

        boolean updated = userAddressDao.setDefaultAddress(user.getId(), addressId);
        if (!updated) {
            forwardWithError("Không thể đặt địa chỉ mặc định. Vui lòng thử lại.", request, response, user, returnTo, false);
            return;
        }
        if (returnTo != null) {
            response.sendRedirect(returnTo);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/ca-nhan/dia-chi");
    }

    private User resolveCurrentUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            redirectToLogin(request, response);
            return null;
        }

        User currentUser = extractUserFromSession(session);
        if (currentUser == null) {
            redirectToLogin(request, response);
        }
        return currentUser;
    }

    private User extractUserFromSession(HttpSession session) {
        Object[] candidates = {
                session.getAttribute("auth"),
                session.getAttribute("user"),
                session.getAttribute("user_google")
        };
        for (Object candidate : candidates) {
            if (candidate instanceof User) {
                return (User) candidate;
            }
        }
        return null;
    }

    private void redirectToLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/JSP/auth/login.jsp");
    }

    private Integer parsePositiveInt(String value) {
        if (value == null) return null;
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void forwardWithError(String message, HttpServletRequest request, HttpServletResponse response, User user,
                                  String returnTo, boolean autoOpen)
            throws ServletException, IOException {
        request.setAttribute("formError", message);
        request.setAttribute("addresses", userAddressDao.findByUserId(user.getId()));
        request.setAttribute("returnTo", returnTo == null ? "" : returnTo);
        request.setAttribute("autoOpenAddressModal", autoOpen);
        request.getRequestDispatcher("/JSP/profile/address.jsp").forward(request, response);
    }

    private String safeParam(String value) {
        return value == null ? "" : value.trim();
    }

    // Chuẩn hóa số điện thoại về dạng 0xxxxxxxxx
    private String normalizeVietnamPhone(String value) {
        String phone = safeParam(value)
                .replaceAll("[\\s().-]", "");

        if (phone.startsWith("+84")) {
            phone = "0" + phone.substring(3);
        } else if (phone.startsWith("84") && phone.length() == 11) {
            phone = "0" + phone.substring(2);
        }

        return phone;
    }

    // Kiểm tra số di động Việt Nam hợp lệ về định dạng
    private boolean isValidVietnamPhone(String phone) {
        if (phone == null) {
            return false;
        }

        return phone.matches(
                "^(?:03[2-9]\\d{7}"
                        + "|05[25689]\\d{7}"
                        + "|07(?:0|[6-9])\\d{7}"
                        + "|08[1-9]\\d{7}"
                        + "|09\\d{8})$"
        );
    }

    private String normalizeReturnTo(HttpServletRequest request, String raw) {
        String value = safeParam(raw);
        if (value.isEmpty()) return null;
        String contextPath = request.getContextPath();
        if (!value.startsWith(contextPath + "/")) return null;
        return value;
    }

}