package Model.DAO;

import Model.BEAN.AdminTransactionItemView;
import Model.BEAN.AdminTransactionView;
import Model.BEAN.UserBean;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO chỉ đọc cho khu vực quản trị giao dịch (transactions + transactions_contents).
 * Luôn dùng PreparedStatement, try-with-resources, không SELECT * và không lấy cột password.
 */
public class AdminTransactionDAO {

    private static final String BASE_SELECT =
            "SELECT t.id, t.id_user, t.created_at, t.address, t.total_amount, "
            + "u.id AS matched_user_id, u.full_name, u.username "
            + "FROM transactions t "
            + "LEFT JOIN users u ON u.id = t.id_user";

    /** Đếm tổng số đơn hàng thỏa mãn điều kiện lọc để phục vụ phân trang. */
    public int count(String keyword, Date fromDate, Date toDate, String userId) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = buildWhereClause(keyword, fromDate, toDate, userId, params);
        String sql = "SELECT COUNT(*) FROM transactions t LEFT JOIN users u ON u.id = t.id_user" + where;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Lấy danh sách đơn hàng theo trang, sắp xếp mới nhất lên đầu. */
    public List<AdminTransactionView> findPage(String keyword, Date fromDate, Date toDate,
                                               String userId, int offset, int limit) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = buildWhereClause(keyword, fromDate, toDate, userId, params);
        String sql = BASE_SELECT + where + " ORDER BY t.created_at DESC, t.id DESC LIMIT ? OFFSET ?";

        List<AdminTransactionView> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int nextIndex = bindParams(ps, params);
            ps.setInt(nextIndex++, limit);
            ps.setInt(nextIndex, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransactionRow(rs));
                }
            }
        }
        return list;
    }

    /** Lấy danh sách đơn hàng phục vụ xuất CSV (chỉ đọc, giới hạn tối đa limit dòng, không lấy password). */
    public List<AdminTransactionView> findAllForExport(String keyword, Date fromDate, Date toDate,
                                                       String userId, int limit) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = buildWhereClause(keyword, fromDate, toDate, userId, params);
        String sql = BASE_SELECT + where + " ORDER BY t.created_at DESC, t.id DESC LIMIT ?";

        List<AdminTransactionView> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int nextIndex = bindParams(ps, params);
            ps.setInt(nextIndex, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransactionRow(rs));
                }
            }
        }
        return list;
    }

    /** Lấy chi tiết một đơn hàng kèm danh sách món; trả về null nếu không tồn tại. */
    public AdminTransactionView findById(String id) throws SQLException {
        String sql = BASE_SELECT + " WHERE t.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                AdminTransactionView view = mapTransactionRow(rs);
                view.setItems(findItemsByTransactionId(con, view.getId()));
                return view;
            }
        }
    }

    /** Lấy thông tin tóm tắt người dùng (chỉ id, username, full_name) để hiển thị banner đang lọc. */
    public UserBean findUserSummary(String userId) throws SQLException {
        String sql = "SELECT id, username, full_name FROM users WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserBean user = new UserBean();
                user.setId(rs.getString("id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                return user;
            }
        }
    }

    private List<AdminTransactionItemView> findItemsByTransactionId(Connection con, String transactionId)
            throws SQLException {
        // Chỉ lấy unit_price_at_time từ transactions_contents, tuyệt đối không lấy products.price
        String sql = "SELECT tc.id_transactions, tc.id_products, tc.quantity, tc.unit_price_at_time, "
                + "p.id AS matched_product_id, p.name AS product_name, p.is_available "
                + "FROM transactions_contents tc "
                + "LEFT JOIN products p ON p.id = tc.id_products "
                + "WHERE tc.id_transactions = ? "
                + "ORDER BY tc.id_products ASC";

        List<AdminTransactionItemView> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapItemRow(rs));
                }
            }
        }
        return items;
    }

    private String buildWhereClause(String keyword, Date fromDate, Date toDate,
                                    String userId, List<Object> params) {
        List<String> conditions = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            conditions.add("(t.id LIKE ? ESCAPE '!' OR u.full_name LIKE ? ESCAPE '!' OR u.username LIKE ? ESCAPE '!')");
            String pattern = AdminSqlUtil.toContainsPattern(keyword);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (fromDate != null) {
            conditions.add("t.created_at >= ?");
            params.add(fromDate);
        }
        if (toDate != null) {
            conditions.add("t.created_at <= ?");
            params.add(toDate);
        }
        if (userId != null && !userId.isEmpty()) {
            conditions.add("t.id_user = ?");
            params.add(userId);
        }
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int index = 1;
        for (Object param : params) {
            if (param instanceof Date) {
                ps.setDate(index++, (Date) param);
            } else {
                ps.setString(index++, String.valueOf(param));
            }
        }
        return index;
    }

    private AdminTransactionView mapTransactionRow(ResultSet rs) throws SQLException {
        AdminTransactionView view = new AdminTransactionView();
        view.setId(rs.getString("id"));
        view.setIdUser(rs.getString("id_user"));
        view.setCreatedAt(rs.getDate("created_at"));
        view.setAddress(rs.getString("address"));
        view.setTotalAmount(rs.getInt("total_amount"));

        boolean userExists = rs.getString("matched_user_id") != null;
        view.setUserExists(userExists);
        if (userExists) {
            view.setUserFullName(rs.getString("full_name"));
            view.setUsername(rs.getString("username"));
        }
        return view;
    }

    private AdminTransactionItemView mapItemRow(ResultSet rs) throws SQLException {
        AdminTransactionItemView item = new AdminTransactionItemView();
        item.setIdTransactions(rs.getString("id_transactions"));
        item.setIdProducts(rs.getString("id_products"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPriceAtTime(rs.getInt("unit_price_at_time"));

        boolean productExists = rs.getString("matched_product_id") != null;
        item.setProductExists(productExists);
        if (productExists) {
            item.setProductName(rs.getString("product_name"));
            item.setProductAvailable(rs.getInt("is_available") == 1);
        }
        return item;
    }
}
