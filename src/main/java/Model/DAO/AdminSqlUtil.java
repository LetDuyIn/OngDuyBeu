package Model.DAO;

/**
 * Tiện ích SQL dùng chung cho các DAO của admin.
 */
public final class AdminSqlUtil {

    /** Ký tự escape dùng trong mệnh đề LIKE: luôn viết "LIKE ? ESCAPE '!'" */
    public static final char LIKE_ESCAPE = '!';

    private AdminSqlUtil() {
    }

    /**
     * Biến từ khóa người dùng nhập thành mẫu "%từ khóa%" an toàn cho LIKE.
     * Các ký tự đặc biệt của LIKE (%, _) và chính ký tự escape (!) được escape,
     * nên người dùng gõ "%" sẽ tìm đúng ký tự "%" chứ không phải "mọi thứ".
     * Dấu "\" không cần escape vì đã dùng ESCAPE '!' (khi đó "\" là ký tự thường).
     * Câu SQL phải viết: "... LIKE ? ESCAPE '!'"
     */
    public static String toContainsPattern(String keyword) {
        String k = keyword == null ? "" : keyword.trim();
        StringBuilder sb = new StringBuilder(k.length() + 8);
        sb.append('%');
        for (char ch : k.toCharArray()) {
            if (ch == LIKE_ESCAPE || ch == '%' || ch == '_') {
                sb.append(LIKE_ESCAPE);
            }
            sb.append(ch);
        }
        sb.append('%');
        return sb.toString();
    }
}
