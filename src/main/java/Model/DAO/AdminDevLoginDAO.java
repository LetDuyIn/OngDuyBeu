package Model.DAO;

import Model.BEAN.UserBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO tạm cho DevLoginServlet: lấy 1 user mẫu từ DB để nạp vào session khi test.
 * KHÔNG lấy cột password. Hỗ trợ đọc is_active nếu cột đã được migration tạo.
 * TODO: XÓA khi tích hợp đăng nhập thật
 */
public class AdminDevLoginDAO {

    /** Lấy user theo username (nếu có), không thì lấy user đang hoạt động đầu tiên có role tương ứng. */
    public UserBean findForDevLogin(String role, String username) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String cols = hasIsActive
                    ? "id, username, full_name, email, address, role, is_active"
                    : "id, username, full_name, email, address, role";

            if (username != null && !username.trim().isEmpty()) {
                String sql = "SELECT " + cols + " FROM users WHERE username = ? AND LOWER(TRIM(role)) = ? LIMIT 1";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, username.trim());
                    ps.setString(2, role);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? map(rs, hasIsActive) : null;
                    }
                }
            }
            // Nếu không chỉ định username, ưu tiên tài khoản đang hoạt động (is_active = 1)
            String orderBy = hasIsActive ? " ORDER BY is_active DESC, id ASC LIMIT 1" : " ORDER BY id ASC LIMIT 1";
            String sql = "SELECT " + cols + " FROM users WHERE LOWER(TRIM(role)) = ?" + orderBy;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, role);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs, hasIsActive) : null;
                }
            }
        }
    }

    private UserBean map(ResultSet rs, boolean hasIsActive) throws SQLException {
        UserBean u = new UserBean();
        u.setId(rs.getString("id"));
        u.setUsername(rs.getString("username"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setAddress(rs.getString("address"));
        u.setRole(rs.getString("role"));
        u.setActive(!hasIsActive || rs.getInt("is_active") == 1);
        return u;
    }
}
