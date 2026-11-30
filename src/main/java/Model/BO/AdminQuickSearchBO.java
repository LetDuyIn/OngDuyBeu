package Model.BO;

import Model.BEAN.AdminQuickSearchItem;
import Model.DAO.AdminQuickSearchDAO;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Nghiệp vụ tìm kiếm nhanh toàn cục cho thanh tìm nhanh (Ctrl+K).
 */
public class AdminQuickSearchBO {

    private static final int DEFAULT_LIMIT_PER_GROUP = 4;
    private static final int MAX_QUERY_LENGTH = 80;

    private final AdminQuickSearchDAO dao = new AdminQuickSearchDAO();

    public List<AdminQuickSearchItem> search(String rawQuery) throws SQLException {
        if (rawQuery == null) {
            return Collections.emptyList();
        }
        String q = rawQuery.trim();
        if (q.isEmpty()) {
            return Collections.emptyList();
        }
        if (q.length() > MAX_QUERY_LENGTH) {
            q = q.substring(0, MAX_QUERY_LENGTH);
        }
        return dao.search(q, DEFAULT_LIMIT_PER_GROUP);
    }
}
