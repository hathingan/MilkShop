package vn.edu.hcmuaf.fit.project.controller.payment;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.services.PaymentService;
import vn.edu.hcmuaf.fit.project.services.payment.VNPayService;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Xử lý redirect từ VNPay về sau khi user thanh toán (Return URL).
 * URL: /vnpay/return
 *
 * VNPay redirect kèm các query params:
 *   vnp_TmnCode, vnp_Amount, vnp_BankCode, vnp_BankTranNo,
 *   vnp_CardType, vnp_OrderInfo, vnp_PayDate, vnp_ResponseCode,
 *   vnp_TxnRef, vnp_TransactionNo, vnp_TransactionStatus,
 *   vnp_SecureHash
 *
 * vnp_ResponseCode = "00" → thành công
 */
@WebServlet(name = "VNPayReturnServlet", urlPatterns = "/vnpay/return")
public class VNPayReturnServlet extends HttpServlet {

    private final VNPayService vnPayService = new VNPayService();
    private final PaymentService paymentService = new PaymentService();
    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // Lấy tất cả params từ VNPay
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v != null && v.length > 0) params.put(k, v[0]);
        });

        String secureHash    = params.getOrDefault("vnp_SecureHash", "");
        String responseCode  = params.getOrDefault("vnp_ResponseCode", "");
        String transactionNo = params.getOrDefault("vnp_TransactionNo", "");
        String txnRef        = params.getOrDefault("vnp_TxnRef", "");  // "orderId_timestamp"

        // Xác minh chữ ký
        boolean validSig = vnPayService.verifySignature(params, secureHash);
        if (!validSig) {
            request.setAttribute("reason", "Chữ ký không hợp lệ. Vui lòng liên hệ hỗ trợ.");
            request.getRequestDispatcher("/JSP/payment/payment-failed.jsp").forward(request, response);
            return;
        }

        // Lấy orderId từ vnp_TxnRef (format: "orderId_timestamp")
        int dbOrderId = VNPayService.extractOrderId(txnRef);
        if (dbOrderId <= 0) {
            request.setAttribute("reason", "Không xác định được đơn hàng.");
            request.getRequestDispatcher("/JSP/payment/payment-failed.jsp").forward(request, response);
            return;
        }

        Order order = orderDao.getOrderById(dbOrderId);
        if (order == null) {
            request.setAttribute("reason", "Đơn hàng không tồn tại.");
            request.getRequestDispatcher("/JSP/payment/payment-failed.jsp").forward(request, response);
            return;
        }

        if ("00".equals(responseCode)) {
            // Thanh toán thành công → cập nhật DB
            paymentService.markPaid(dbOrderId, transactionNo, "vnpay");
            request.setAttribute("order", order);
            request.getRequestDispatcher("/JSP/payment/payment-success.jsp").forward(request, response);
        } else {
            paymentService.markFailed(dbOrderId);
            request.setAttribute("order", order);
            request.setAttribute("reason", vnpResponseMessage(responseCode));
            request.getRequestDispatcher("/JSP/payment/payment-failed.jsp").forward(request, response);
        }
    }

    /** Map mã lỗi VNPay → thông báo tiếng Việt */
    private String vnpResponseMessage(String code) {
        return switch (code) {
            case "07" -> "Trừ tiền thành công nhưng giao dịch bị nghi ngờ (liên hệ VNPay).";
            case "09" -> "Thẻ/Tài khoản chưa đăng ký dịch vụ InternetBanking.";
            case "10" -> "Xác thực thông tin thẻ/tài khoản quá 3 lần.";
            case "11" -> "Đã hết hạn chờ thanh toán. Vui lòng thực hiện lại.";
            case "12" -> "Thẻ/Tài khoản bị khóa.";
            case "13" -> "Sai mật khẩu OTP. Vui lòng thực hiện lại.";
            case "24" -> "Giao dịch bị hủy.";
            case "51" -> "Tài khoản không đủ số dư.";
            case "65" -> "Tài khoản vượt hạn mức giao dịch trong ngày.";
            case "75" -> "Ngân hàng thanh toán đang bảo trì.";
            case "79" -> "Sai mật khẩu thanh toán quá số lần quy định.";
            default   -> "Thanh toán thất bại (mã lỗi: " + code + ").";
        };
    }
}
