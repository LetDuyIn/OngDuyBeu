package Model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;






public class AdminAuthCheckDAO {

    public enum Status {
        ACTIVE_ADMIN,
        LOCKED,
        NOT_ADMIN_OR_DELETED
    }

    
    public Status checkAdminStatus(String userId) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) {
            return Status.NOT_ADMIN_OR_DELETED;
        }
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String sql = hasIsActive
                    ? "SELECT role, is_active FROM users WHERE id = ? LIMIT 1"
                    : "SELECT role FROM users WHERE id = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, userId.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Status.NOT_ADMIN_OR_DELETED;
                    }
                    String role = rs.getString("role");
                    if (role == null || !"admin".equalsIgnoreCase(role.trim())) {
                        return Status.NOT_ADMIN_OR_DELETED;
                    }
                    if (hasIsActive && rs.getInt("is_active") == 0) {
                        return Status.LOCKED;
                    }
                    return Status.ACTIVE_ADMIN;
                }
            }
        }
    }
}
