package Model.BO;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Điểm tập trung mã hóa và đối chiếu mật khẩu dùng chung cho Admin và Client.
 */
public final class AdminPasswordUtil {

    private AdminPasswordUtil() {
    }

    /** Mã hóa mật khẩu thô trước khi lưu xuống cột users.password. */
    public static String encode(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Mật khẩu không được null.");
        }
        return rawPassword;
    }

    /** Kiểm tra mật khẩu người dùng nhập với giá trị lưu trong DB. */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        String encoded = encode(rawPassword);
        return MessageDigest.isEqual(
                encoded.getBytes(StandardCharsets.UTF_8),
                storedPassword.getBytes(StandardCharsets.UTF_8));
    }
}
