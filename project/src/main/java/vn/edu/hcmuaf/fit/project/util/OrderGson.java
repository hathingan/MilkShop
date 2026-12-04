package vn.edu.hcmuaf.fit.project.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Gson dùng cho API đơn: {@link java.sql.Timestamp} luôn ra chuỗi {@code yyyy-MM-dd HH:mm:ss}
 * (tránh FE nhận object và mất cột hạn thanh toán).
 */
public final class OrderGson {
    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private static final JsonSerializer<Timestamp> TIMESTAMP_JSON =
            (src, typeOfSrc, context) -> {
                if (src == null) return JsonNull.INSTANCE;
                return new JsonPrimitive(TS_FMT.format(src.toInstant()));
            };

    private OrderGson() {}

    public static Gson standard() {
        return new GsonBuilder()
                .setDateFormat("yyyy-MM-dd HH:mm:ss")
                .registerTypeAdapter(Timestamp.class, TIMESTAMP_JSON)
                .create();
    }

    /** Giống {@link #standard()} nhưng bật {@code serializeNulls()} (admin). */
    public static Gson withNullSerialized() {
        return new GsonBuilder()
                .setDateFormat("yyyy-MM-dd HH:mm:ss")
                .registerTypeAdapter(Timestamp.class, TIMESTAMP_JSON)
                .serializeNulls()
                .create();
    }
}
