package vn.edu.hcmuaf.fit.project.services.payment;

import vn.edu.hcmuaf.fit.project.config.AppConfig;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Ký / verify chữ ký HMAC-SHA256 cho flow thanh toán mô phỏng.
 * Pattern giống VNPay: sort param theo key, nối "k=v&k=v", ký HMAC với secret.
 * Sau này chuyển sang VNPay thật: chỉ cần đổi thuật toán sang HMAC-SHA512
 * và đổi secret thành vnp_HashSecret, thay tên tham số.
 */
public final class MockPaymentSignature {
    private static final String HMAC_ALGO = "HmacSHA256";
    private static final String SIG_PARAM = "sig";

    private MockPaymentSignature() {}

    /**
     * Sinh query string đã ký. Ví dụ kết quả:
     * orderId=123&orderCode=ORD...&amount=240000&status=success&ts=...&sig=....
     */
    public static String signQuery(Map<String, String> params) {
        TreeMap<String, String> sorted = new TreeMap<>(params);
        sorted.remove(SIG_PARAM);
        String data = buildRawString(sorted);
        String sig = hmac(data, AppConfig.mockPaymentSecret());

        StringBuilder qs = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (!first) qs.append('&');
            qs.append(urlEncode(e.getKey())).append('=').append(urlEncode(e.getValue()));
            first = false;
        }
        qs.append('&').append(SIG_PARAM).append('=').append(sig);
        return qs.toString();
    }

    /**
     * Verify map params (đã bao gồm "sig"). Trả true nếu hợp lệ.
     */
    public static boolean verify(Map<String, String> params) {
        if (params == null) return false;
        String sig = params.get(SIG_PARAM);
        if (sig == null || sig.isEmpty()) return false;
        TreeMap<String, String> sorted = new TreeMap<>(params);
        sorted.remove(SIG_PARAM);
        String data = buildRawString(sorted);
        String expected = hmac(data, AppConfig.mockPaymentSecret());
        return constantTimeEquals(expected, sig);
    }

    private static String buildRawString(TreeMap<String, String> sorted) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (!first) sb.append('&');
            sb.append(e.getKey()).append('=').append(e.getValue() == null ? "" : e.getValue());
            first = false;
        }
        return sb.toString();
    }

    private static String hmac(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGO));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(raw.length * 2);
            for (byte b : raw) hex.append(String.format(Locale.ROOT, "%02x", b));
            return hex.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC error", ex);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int res = 0;
        for (int i = 0; i < a.length(); i++) res |= a.charAt(i) ^ b.charAt(i);
        return res == 0;
    }

    private static String urlEncode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
