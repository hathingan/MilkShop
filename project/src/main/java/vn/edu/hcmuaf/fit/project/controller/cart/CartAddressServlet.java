package vn.edu.hcmuaf.fit.project.controller.cart;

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
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name = "CartAddressServlet", urlPatterns = {"/cart/address"})
public class CartAddressServlet extends HttpServlet {

    private final UserAddressDao userAddressDao = new UserAddressDao();

    /** GET /cart/address — trả JSON danh sách địa chỉ của user */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        User user = resolveUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("{\"error\":\"Chưa đăng nhập\"}");
            return;
        }
        List<UserAddress> addresses = userAddressDao.findByUserId(user.getId());
        PrintWriter out = response.getWriter();
        out.print("[");
        for (int i = 0; i < addresses.size(); i++) {
            UserAddress a = addresses.get(i);
            if (i > 0) out.print(",");
            out.print("{");
            out.print("\"id\":" + a.getId() + ",");
            out.print("\"receiverName\":" + jsonStr(a.getReceiverName()) + ",");
            out.print("\"phoneNumber\":" + jsonStr(a.getPhoneNumber()) + ",");
            out.print("\"province\":" + jsonStr(a.getProvince()) + ",");
            out.print("\"district\":" + jsonStr(a.getDistrict()) + ",");
            out.print("\"ward\":" + jsonStr(a.getWard()) + ",");
            out.print("\"streetAddress\":" + jsonStr(a.getStreetAddress()) + ",");
            out.print("\"isDefault\":" + a.isDefaultAddress());
            out.print("}");
        }
        out.print("]");
    }

    /** POST /cart/address — thêm địa chỉ mới và lưu DB */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        User user = resolveUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("{\"success\":false,\"message\":\"Chưa đăng nhập\"}");
            return;
        }

        String action = trim(request.getParameter("action"));

        // Đặt địa chỉ mặc định
        if ("make-default".equals(action)) {
            Integer addressId = parsePositiveInt(request.getParameter("addressId"));
            if (addressId == null) {
                response.getWriter().print("{\"success\":false,\"message\":\"Thiếu addressId\"}");
                return;
            }
            boolean ok = userAddressDao.setDefaultAddress(user.getId(), addressId);
            // Cập nhật session
            if (ok) updateSessionAddress(request, user.getId(), addressId);
            response.getWriter().print("{\"success\":" + ok + "}");
            return;
        }

        // Thêm địa chỉ mới
        String receiverName  = trim(request.getParameter("fullName"));
        String phone         = trim(request.getParameter("phone"));
        String province      = trim(request.getParameter("province"));
        String district      = trim(request.getParameter("district"));
        String ward          = trim(request.getParameter("ward"));
        String streetAddress = trim(request.getParameter("streetAddress"));
        boolean isDefault    = "true".equalsIgnoreCase(request.getParameter("isDefault"));

        if (receiverName.isEmpty() || phone.isEmpty() || province.isEmpty()
                || district.isEmpty() || ward.isEmpty() || streetAddress.isEmpty()) {
            response.getWriter().print("{\"success\":false,\"message\":\"Vui lòng nhập đầy đủ thông tin\"}");
            return;
        }

        UserAddress addr = new UserAddress();
        addr.setUserId(user.getId());
        addr.setReceiverName(receiverName);
        addr.setPhoneNumber(phone);
        addr.setProvince(province);
        addr.setDistrict(district);
        addr.setWard(ward);
        addr.setStreetAddress(streetAddress);
        addr.setDefaultAddress(isDefault);

        boolean ok = userAddressDao.insert(addr, isDefault);
        if (!ok) {
            response.getWriter().print("{\"success\":false,\"message\":\"Không thể lưu địa chỉ\"}");
            return;
        }

        // Nếu đặt mặc định → cập nhật session
        if (isDefault) {
            List<UserAddress> all = userAddressDao.findByUserId(user.getId());
            for (UserAddress a : all) {
                if (a.isDefaultAddress()) {
                    updateSessionAddressFromObj(request, a);
                    break;
                }
            }
        }

        // Trả lại danh sách mới
        List<UserAddress> updated = userAddressDao.findByUserId(user.getId());
        PrintWriter out = response.getWriter();
        out.print("{\"success\":true,\"addresses\":[");
        for (int i = 0; i < updated.size(); i++) {
            UserAddress a = updated.get(i);
            if (i > 0) out.print(",");
            out.print("{");
            out.print("\"id\":" + a.getId() + ",");
            out.print("\"receiverName\":" + jsonStr(a.getReceiverName()) + ",");
            out.print("\"phoneNumber\":" + jsonStr(a.getPhoneNumber()) + ",");
            out.print("\"province\":" + jsonStr(a.getProvince()) + ",");
            out.print("\"district\":" + jsonStr(a.getDistrict()) + ",");
            out.print("\"ward\":" + jsonStr(a.getWard()) + ",");
            out.print("\"streetAddress\":" + jsonStr(a.getStreetAddress()) + ",");
            out.print("\"isDefault\":" + a.isDefaultAddress());
            out.print("}");
        }
        out.print("]}");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private User resolveUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        for (String key : new String[]{"auth", "user", "user_google"}) {
            Object obj = session.getAttribute(key);
            if (obj instanceof User) return (User) obj;
        }
        return null;
    }

    private void updateSessionAddress(HttpServletRequest request, int userId, int addressId) {
        UserAddress a = userAddressDao.findByIdAndUser(addressId, userId);
        if (a != null) updateSessionAddressFromObj(request, a);
    }

    private void updateSessionAddressFromObj(HttpServletRequest request, UserAddress a) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        User user = resolveUser(request);
        if (user == null) return;
        String fullAddr = a.getStreetAddress() + ", " + a.getWard() + ", "
                + a.getDistrict() + ", " + a.getProvince();
        user.setAddress(fullAddr);
        user.setPhone(a.getPhoneNumber());
        // Cập nhật lại session
        for (String key : new String[]{"auth", "user", "user_google"}) {
            if (session.getAttribute(key) instanceof User) {
                session.setAttribute(key, user);
            }
        }
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }

    private Integer parsePositiveInt(String s) {
        if (s == null) return null;
        try { int v = Integer.parseInt(s.trim()); return v > 0 ? v : null; }
        catch (NumberFormatException e) { return null; }
    }

    private String jsonStr(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
}
