package vn.edu.hcmuaf.fit.project.dao.db;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DBProperties {
    private static final Properties prop = new Properties();

    static {
        try {
            // Dùng ClassLoader để đọc file db.properties
            InputStream inStream = DBProperties.class.getClassLoader().getResourceAsStream("db.properties");

            if (inStream != null) {
                prop.load(inStream);
                inStream.close();
            } else {
                System.err.println("❌ KHÔNG TÌM THẤY FILE db.properties TRONG CLASSPATH!");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Hàm lấy giá trị an toàn, tránh NullPointerException
    private static String getProperty(String key, String defaultValue) {
        String value = prop.getProperty(key);
        return (value != null) ? value.trim() : defaultValue;
    }

    public static String host() {
        return getProperty("db.host", "localhost");
    }

    public static int post() { // Hoặc sửa lại tên hàm thành port() nếu muốn
        try {
            return Integer.parseInt(getProperty("db.port", "3306"));
        } catch (NumberFormatException e) {
            return 3306;
        }
    }

    public static String username() {
        return getProperty("db.username", "root");
    }

    public static String password() {
        return getProperty("db.password", "");
    }

    public static String dbname() {
        return getProperty("db.dbname", "");
    }

    public static String option() {
        return getProperty("db.option", "");
    }
}