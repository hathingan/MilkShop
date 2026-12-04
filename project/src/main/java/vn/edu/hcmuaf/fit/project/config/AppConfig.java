package vn.edu.hcmuaf.fit.project.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Cấu hình ứng dụng.
 * Ưu tiên: .env (project root) > db.properties (classpath).
 * Các secret (VNPay, GHN) nên đặt trong .env và KHÔNG commit vào git.
 */
public final class AppConfig {
    private static final Properties PROPS = new Properties();

    static {
        // 1. Load db.properties từ classpath (cấu hình chung, không chứa secret)
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) PROPS.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 2. Load .env file — ghi đè các key trùng từ db.properties
        loadEnvFile();
    }

    /**
     * Tìm và load file .env theo thứ tự:
     * - System property "app.env.path" (nếu set)
     * - Thư mục làm việc hiện tại (user.dir)
     * - Thư mục cha của user.dir (trường hợp chạy từ subdirectory)
     * - Thư mục gốc project (dựa trên vị trí classpath resources)
     */
    private static void loadEnvFile() {
        Path envPath = null;

        // Cho phép override đường dẫn .env qua system property
        String customPath = System.getProperty("app.env.path");
        if (customPath != null && !customPath.isBlank()) {
            Path p = Paths.get(customPath.trim());
            if (Files.isRegularFile(p)) envPath = p;
        }

        // Tìm trong working directory
        if (envPath == null) {
            Path p = Paths.get(System.getProperty("user.dir", "."), ".env");
            if (Files.isRegularFile(p)) envPath = p;
        }

        // Tìm trong thư mục cha (khi Tomcat chạy từ bin/ hoặc project root khác)
        if (envPath == null) {
            Path parent = Paths.get(System.getProperty("user.dir", ".")).getParent();
            if (parent != null) {
                Path p = parent.resolve(".env");
                if (Files.isRegularFile(p)) envPath = p;
            }
        }

        // Tìm dựa trên classpath — db.properties nằm trong src/main/resources
        // → project root là 4 cấp lên từ classes/ (build/classes/main/ → project/)
        if (envPath == null) {
            try {
                java.net.URL res = AppConfig.class.getClassLoader().getResource("db.properties");
                if (res != null) {
                    Path resPath = Paths.get(res.toURI()).getParent(); // thư mục chứa db.properties
                    // Thử các cấp cha để tìm .env
                    Path search = resPath;
                    for (int i = 0; i < 6 && search != null; i++) {
                        Path candidate = search.resolve(".env");
                        if (Files.isRegularFile(candidate)) {
                            envPath = candidate;
                            break;
                        }
                        search = search.getParent();
                    }
                }
            } catch (Exception ignored) {
            }
        }

        if (envPath == null) {
            System.out.println("[AppConfig] .env file not found. Searched: user.dir=" 
                    + System.getProperty("user.dir"));
            return;
        }

        System.out.println("[AppConfig] Loading .env from: " + envPath.toAbsolutePath());

        try (BufferedReader reader = Files.newBufferedReader(envPath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Bỏ qua comment và dòng trống
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                // Loại bỏ dấu ngoặc kép bao quanh value (nếu có)
                if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                PROPS.setProperty(key, value);
            }
        } catch (IOException e) {
            System.err.println("[AppConfig] Không thể đọc .env tại: " + envPath + " — " + e.getMessage());
        }
    }

    private AppConfig() {}

    public static String get(String key, String fallback) {
        String v = PROPS.getProperty(key);
        return (v == null || v.isBlank()) ? fallback : v.trim();

    }

    /** Debug: kiểm tra .env đã load chưa (chỉ log key, không log value). */
    public static boolean hasKey(String key) {
        return PROPS.containsKey(key);
    }

    public static String mockPaymentSecret() {
        return get("mock.payment.secret", "suabottot-demo-secret");
    }

    public static String mockBankName() {
        return get("mock.bank.name", "DEMO BANK");
    }

    public static String mockBankAccountNo() {
        return get("mock.bank.account_no", "1903 6666 8888");
    }

    public static String mockBankAccountName() {
        return get("mock.bank.account_name", "CONG TY TNHH SUABOTTOT");
    }

    public static String mockBankBin() {
        return get("mock.bank.bin", "970422");
    }

    /**
     * Số ngày kể từ {@code updated_at} của đơn (đã xác nhận + CK/Ví + payment pending) đến khi hết hạn thanh toán.
     * Mặc định 3 ngày; tối thiểu 1.
     */
    public static int orderPaymentDeadlineDays() {
        String v = get("order.payment.deadline.days", "3");
        try {
            int n = Integer.parseInt(v.trim());
            return Math.max(1, n);
        } catch (NumberFormatException e) {
            return 3;
        }
    }
}
