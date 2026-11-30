package Model.DAO;

import Model.BEAN.AdminQuickSearchItem;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO tìm kiếm nhanh toàn cục (Ctrl+K) cho Món ăn, Tài khoản và Giao dịch.
 * Chỉ đọc, dùng PreparedStatement + ESCAPE '!', tuyệt đối không đọc cột password.
 */
public class AdminQuickSearchDAO {

    public List<AdminQuickSearchItem> search(String keyword, int limitPerGroup) throws SQLException {
        List<AdminQuickSearchItem> items = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty() || limitPerGroup <= 0) {
            return items;
        }
        String pattern = AdminSqlUtil.toContainsPattern(keyword);

        try (Connection con = DBConnection.getConnection()) {
            // 1. Món ăn
            String sqlProd = "SELECT id, name, categories FROM products "
                    + "WHERE name LIKE ? ESCAPE '!' OR id LIKE ? ESCAPE '!' ORDER BY id ASC LIMIT ?";
            try (PreparedStatement ps = con.prepareStatement(sqlProd)) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setInt(3, limitPerGroup);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String id = rs.getString("id");
                        String path = "/admin/products?action=edit&id=" + urlEnc(id);
                        items.add(new AdminQuickSearchItem(
                                "Món ăn",
                                id + " · " + rs.getString("name"),
                                rs.getString("categories"),
                                path,
                                "utensils"));
                    }
                }
            }

            // 2. Tài khoản (KHÔNG lấy cột password)
            String sqlUser = "SELECT id, username, full_name, role FROM users "
                    + "WHERE id LIKE ? ESCAPE '!' OR username LIKE ? ESCAPE '!' OR full_name LIKE ? ESCAPE '!' "
                    + "ORDER BY id ASC LIMIT ?";
            try (PreparedStatement ps = con.prepareStatement(sqlUser)) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setInt(4, limitPerGroup);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String role = rs.getString("role");
                        boolean isAdmin = role != null && "admin".equalsIgnoreCase(role.trim());
                        String base = isAdmin ? "/admin/admins" : "/admin/customers";
                        String group = isAdmin ? "Quản trị viên" : "Khách hàng";
                        String username = rs.getString("username");
                        String path = base + "?q=" + urlEnc(username);
                        items.add(new AdminQuickSearchItem(
                                group,
                                rs.getString("full_name"),
                                rs.getString("id") + " · @" + username,
                                path,
                                isAdmin ? "shield" : "users"));
                    }
                }
            }

            // 3. Giao dịch
            String sqlTx = "SELECT t.id, t.created_at, u.full_name FROM transactions t "
                    + "LEFT JOIN users u ON u.id = t.id_user "
                    + "WHERE t.id LIKE ? ESCAPE '!' OR u.full_name LIKE ? ESCAPE '!' "
                    + "ORDER BY t.created_at DESC, t.id DESC LIMIT ?";
            try (PreparedStatement ps = con.prepareStatement(sqlTx)) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setInt(3, limitPerGroup);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String id = rs.getString("id");
                        String path = "/admin/transactions?action=detail&id=" + urlEnc(id);
                        String fullName = rs.getString("full_name");
                        String sub = (fullName != null ? fullName : "Khách")
                                + " · " + String.valueOf(rs.getDate("created_at"));
                        items.add(new AdminQuickSearchItem(
                                "Giao dịch",
                                "Đơn #" + id,
                                sub,
                                path,
                                "receipt"));
                    }
                }
            }
        }
        return items;
    }

    private static String urlEnc(String v) {
        try {
            return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 not supported", e);
        }
    }
}
