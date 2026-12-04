package Model.DAO;

import Model.BEAN.UserBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO phục vụ xác thực đăng nhập/đăng ký (bảng users).
 */
public class AuthDAO {

    private final AdminUserDAO adminUserDAO = new AdminUserDAO();

    /** Tìm tài khoản theo username để kiểm tra đăng nhập (có đọc password để BO đối chiếu). */
    public UserBean findByUsernameForLogin(String username) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String cols = hasIsActive
                    ? "id, username, password, full_name, email, address, role, is_active"
                    : "id, username, password, full_name, email, address, role";
            String sql = "SELECT " + cols + " FROM users WHERE LOWER(TRIM(username)) = LOWER(?) LIMIT 1";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    UserBean user = new UserBean();
                    user.setId(rs.getString("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setAddress(rs.getString("address"));
                    user.setRole(rs.getString("role"));
                    user.setActive(!hasIsActive || rs.getInt("is_active") != 0);
                    return user;
                }
            }
        }
    }

    public boolean existsByUsername(String username) throws SQLException {
        return adminUserDAO.existsByUsername(username, null);
    }

    public AdminUserDAO.InsertOutcome registerCustomer(UserBean user, String encodedPassword) throws SQLException {
        return adminUserDAO.insert(user, encodedPassword);
    }
}
