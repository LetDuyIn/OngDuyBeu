package Controller;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Chống CSRF đơn giản: mỗi session có 1 token ngẫu nhiên.
 * - AdminFilter đặt token vào request attribute "csrfToken" để JSP in ra form:
 *     <input type="hidden" name="csrfToken" value="${csrfToken}">
 * - Controller gọi isValid(request) trước mọi thao tác POST thay đổi dữ liệu.
 */
public final class AdminCsrfUtil {

    public static final String SESSION_KEY = "ADMIN_CSRF_TOKEN";
    public static final String PARAM_NAME = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private AdminCsrfUtil() {
    }

    /** Lấy token của session, chưa có thì sinh mới. */
    public static String getToken(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(SESSION_KEY);
            if (token == null) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                session.setAttribute(SESSION_KEY, token);
            }
            return token;
        }
    }

    /** So sánh token gửi lên (tham số csrfToken) với token trong session. */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String expected = (String) session.getAttribute(SESSION_KEY);
        String actual = request.getParameter(PARAM_NAME);
        if (expected == null || actual == null) {
            return false;
        }
        // so sánh thời gian hằng để tránh đoán token theo thời gian phản hồi
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }
}
