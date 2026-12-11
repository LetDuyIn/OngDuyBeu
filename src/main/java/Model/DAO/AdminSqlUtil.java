package Model.DAO;




public final class AdminSqlUtil {

    
    public static final char LIKE_ESCAPE = '!';

    private AdminSqlUtil() {
    }

    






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
