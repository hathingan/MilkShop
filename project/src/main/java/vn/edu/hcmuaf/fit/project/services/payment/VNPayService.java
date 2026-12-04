package vn.edu.hcmuaf.fit.project.services.payment;

import vn.edu.hcmuaf.fit.project.config.AppConfig;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Tích hợp VNPay Payment Gateway (v2.1.0).
 * Tài liệu: https://sandbox.vnpayment.vn/apis/docs/thanh-toan-pay/pay.html
 */
public class VNPayService {

    private final String tmnCode;
    private final String hashSecret;
    private final String vnpUrl;
    private final String returnUrl;

    public VNPayService() {
        this.tmnCode    = AppConfig.get("vnpay.tmn_code",    "8X9WHAIS");
        this.hashSecret = AppConfig.get("vnpay.hash_secret", "5JUOMM1HOCVP7G3IPV024KPKS98IMDOQ");
        this.vnpUrl     = AppConfig.get("vnpay.url",         "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
        this.returnUrl  = AppConfig.get("vnpay.return_url",  "https://princess-untrained-unmasked.ngrok-free.dev/project/vnpay/return");
        System.out.println("[VNPay] tmnCode = " + this.tmnCode);
        System.out.println("[VNPay] vnpUrl = " + this.vnpUrl);
        System.out.println("[VNPay] returnUrl = " + this.returnUrl);
    }

    public static class CreateResult {
        public final boolean success;
        public final String payUrl;
        public final String errorMessage;

        private CreateResult(boolean success, String payUrl, String errorMessage) {
            this.success      = success;
            this.payUrl       = payUrl;
            this.errorMessage = errorMessage;
        }

        public static CreateResult ok(String payUrl) { return new CreateResult(true,  payUrl, null); }
        public static CreateResult fail(String msg)  { return new CreateResult(false, null,   msg);  }
    }

    public CreateResult createPayment(int orderId, String orderCode,
                                      long amount, String orderInfo, String ipAddr) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
            fmt.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
            String now = fmt.format(new Date());

            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
            cal.add(Calendar.MINUTE, 15);
            String vnpExpireDate = fmt.format(cal.getTime());

            // vnp_TxnRef = orderId_timestamp — unique mỗi lần
            String vnpTxnRef = orderId + "_" + now;

            // orderInfo chỉ chữ/số/khoảng trắng
            String safeOrderInfo = "Thanh toan " + orderCode;

            String ip = (ipAddr == null || ipAddr.isBlank()) ? "127.0.0.1" : ipAddr;

            // Build params — TreeMap tự sắp xếp alphabet
            Map<String, String> params = new TreeMap<>();
            params.put("vnp_Version",    "2.1.0");
            params.put("vnp_Command",    "pay");
            params.put("vnp_TmnCode",    tmnCode);
            params.put("vnp_Amount",     String.valueOf(amount * 100));
            params.put("vnp_CurrCode",   "VND");
            params.put("vnp_TxnRef",     vnpTxnRef);
            params.put("vnp_OrderInfo",  safeOrderInfo);
            params.put("vnp_OrderType",  "other");
            params.put("vnp_Locale",     "vn");
            params.put("vnp_ReturnUrl",  returnUrl);
            params.put("vnp_IpAddr",     ip);
            params.put("vnp_CreateDate", now);
            params.put("vnp_ExpireDate", vnpExpireDate);

            // ── Chuỗi hash: key=urlEncode(value)&key=urlEncode(value) ──
            // Theo đúng tài liệu VNPay: value phải được encode khi hash
            StringBuilder hashData = new StringBuilder();
            StringBuilder query    = new StringBuilder();

            for (Map.Entry<String, String> entry : params.entrySet()) {
                String key = entry.getKey();
                String val = entry.getValue();
                if (val == null || val.isEmpty()) continue;

                String encodedVal = URLEncoder.encode(val, StandardCharsets.UTF_8);

                if (hashData.length() > 0) hashData.append('&');
                hashData.append(key).append('=').append(encodedVal);

                if (query.length() > 0) query.append('&');
                query.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                     .append('=').append(encodedVal);
            }

            String secureHash = hmacSHA512(hashSecret, hashData.toString());
            String payUrl = vnpUrl + "?" + query + "&vnp_SecureHash=" + secureHash;

            return CreateResult.ok(payUrl);

        } catch (Exception e) {
            return CreateResult.fail("Lỗi tạo URL VNPay: " + e.getMessage());
        }
    }

    public boolean verifySignature(Map<String, String> params, String receivedHash) {
        try {
            Map<String, String> sorted = new TreeMap<>(params);
            sorted.remove("vnp_SecureHash");
            sorted.remove("vnp_SecureHashType");

            StringBuilder hashData = new StringBuilder();
            for (Map.Entry<String, String> entry : sorted.entrySet()) {
                String val = entry.getValue();
                if (val == null || val.isEmpty()) continue;
                if (hashData.length() > 0) hashData.append('&');
                // Khi verify: value từ VNPay đã được decode bởi servlet container
                // nên encode lại trước khi hash
                hashData.append(entry.getKey()).append('=')
                        .append(URLEncoder.encode(val, StandardCharsets.UTF_8));
            }

            String expected = hmacSHA512(hashSecret, hashData.toString());
            return expected.equalsIgnoreCase(receivedHash);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Lấy orderId từ vnp_TxnRef (format: "orderId_timestamp")
     */
    public static int extractOrderId(String txnRef) {
        if (txnRef == null || txnRef.isBlank()) return -1;
        int idx = txnRef.indexOf('_');
        String idPart = idx > 0 ? txnRef.substring(0, idx) : txnRef;
        try {
            int v = Integer.parseInt(idPart.trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String hmacSHA512(String key, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA512");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
