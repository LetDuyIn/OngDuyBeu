package Model.DAO;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Đọc cấu hình từ file db.properties (nằm trong classpath: src/main/resources).
 * Thứ tự ưu tiên: System property (-Dkey=value) > db.properties > giá trị mặc định.
 */
public final class AppConfig {

    private static final String FILE_NAME = "/db.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getResourceAsStream(FILE_NAME)) {
            if (in == null) {
                throw new IllegalStateException("Không tìm thấy file cấu hình " + FILE_NAME);
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                PROPS.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được file cấu hình " + FILE_NAME, e);
        }
    }

    private AppConfig() {
    }

    public static String get(String key, String defaultValue) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.trim().isEmpty()) {
            return fromSystem.trim();
        }
        String value = PROPS.getProperty(key);
        return value == null ? defaultValue : value.trim();
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key, null);
        return value == null || value.isEmpty() ? defaultValue : Boolean.parseBoolean(value);
    }

    /** Dev login có đang bật không (chỉ dùng khi test). TODO: XÓA khi tích hợp đăng nhập thật */
    public static boolean isDevLoginEnabled() {
        return getBoolean("dev.login.enabled", false);
    }
}
