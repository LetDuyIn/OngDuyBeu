package Model.BO;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;




public final class AdminPasswordUtil {

    private AdminPasswordUtil() {
    }

    
    public static String encode(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Mật khẩu không được null.");
        }
        return rawPassword;
    }

    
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
