package Model.DAO;

import Model.BEAN.UserBean;
import Model.BO.AdminPasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

/**
 * DAO cho khách hàng tự xem, sửa thông tin, đổi mật khẩu và xóa tài khoản của chính mình.
 */
public class ClientAccountDAO {

    public enum PasswordChangeOutcome {
        SUCCESS,
        WRONG_PASSWORD,
        NOT_FOUND
    }

    public enum SelfDeleteCode {
        DELETED,
        NOT_FOUND,
        WRONG_PASSWORD,
        USERNAME_MISMATCH,
        HAS_TRANSACTIONS,
        LAST_ADMIN
    }

    public static final class SelfDeleteOutcome {
        private final SelfDeleteCode code;
        private final int transactionCount;

        public SelfDeleteOutcome(SelfDeleteCode code, int transactionCount) {
            this.code = code;
            this.transactionCount = transactionCount;
        }

        public SelfDeleteCode getCode() { return code; }
        public int getTransactionCount() { return transactionCount; }
    }

    /** Lấy thông tin tài khoản hiện tại (không bao gồm password). */
    public UserBean findById(String userId) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String cols = hasIsActive
                    ? "id, username, full_name, email, address, role, is_active"
                    : "id, username, full_name, email, address, role";
            String sql = "SELECT " + cols + " FROM users WHERE id = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, userId.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    UserBean user = new UserBean();
                    user.setId(rs.getString("id"));
                    user.setUsername(rs.getString("username"));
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

    /** Đếm số đơn hàng của user để thông báo trước khi xóa tài khoản. */
    public int countTransactions(String userId) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM transactions WHERE id_user = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Cập nhật họ tên, email, địa chỉ của chính user. */
    public boolean updateProfile(String userId, String fullName, String email, String address)
            throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, address = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setString(4, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Kiểm tra mật khẩu cũ và cập nhật mật khẩu mới trong 1 transaction. */
    public PasswordChangeOutcome changePassword(String userId, String currentRawPassword, String newEncodedPassword)
            throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean prevAutoCommit = con.getAutoCommit();
            boolean committed = false;
            con.setAutoCommit(false);
            try {
                String selectSql = "SELECT password FROM users WHERE id = ? FOR UPDATE";
                String storedPassword;
                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setString(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return PasswordChangeOutcome.NOT_FOUND;
                        }
                        storedPassword = rs.getString("password");
                    }
                }

                if (!AdminPasswordUtil.matches(currentRawPassword, storedPassword)) {
                    return PasswordChangeOutcome.WRONG_PASSWORD;
                }

                String updateSql = "UPDATE users SET password = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setString(1, newEncodedPassword);
                    ps.setString(2, userId);
                    if (ps.executeUpdate() != 1) {
                        return PasswordChangeOutcome.NOT_FOUND;
                    }
                }

                con.commit();
                committed = true;
                return PasswordChangeOutcome.SUCCESS;
            } catch (SQLException e) {
                rollbackQuietly(con, e);
                throw e;
            } finally {
                if (!committed) {
                    rollbackQuietly(con, null);
                }
                restoreAutoCommitQuietly(con, prevAutoCommit);
            }
        }
    }

    /**
     * Xóa vĩnh viễn tài khoản của chính user đang đăng nhập trong 1 JDBC transaction:
     * - Kiểm tra mật khẩu hiện tại & xác nhận tên đăng nhập.
     * - Nếu là admin: bảo đảm vẫn còn ít nhất 1 admin hoạt động khác.
     * - Nếu đã có đơn hàng (transactions): từ chối để bảo toàn lịch sử hóa đơn.
     */
    public SelfDeleteOutcome deleteOwnAccount(String userId, String currentRawPassword, String confirmUsername)
            throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            boolean prevAutoCommit = con.getAutoCommit();
            boolean committed = false;
            con.setAutoCommit(false);
            try {
                String selectSql = "SELECT id, username, password, role FROM users WHERE id = ? FOR UPDATE";
                String dbUsername;
                String storedPassword;
                String role;
                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setString(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return new SelfDeleteOutcome(SelfDeleteCode.NOT_FOUND, 0);
                        }
                        dbUsername = rs.getString("username");
                        storedPassword = rs.getString("password");
                        role = rs.getString("role");
                    }
                }

                if (!AdminPasswordUtil.matches(currentRawPassword, storedPassword)) {
                    return new SelfDeleteOutcome(SelfDeleteCode.WRONG_PASSWORD, 0);
                }

                String entered = confirmUsername == null ? "" : confirmUsername.trim();
                if (dbUsername == null || !dbUsername.equals(entered)) {
                    return new SelfDeleteOutcome(SelfDeleteCode.USERNAME_MISMATCH, 0);
                }

                if (role != null && "admin".equalsIgnoreCase(role.trim())) {
                    int otherActiveAdmins = countOtherActiveAdminsForUpdate(con, hasIsActive, userId);
                    if (otherActiveAdmins < 1) {
                        return new SelfDeleteOutcome(SelfDeleteCode.LAST_ADMIN, 0);
                    }
                }

                int txCount = countTransactionsForUpdate(con, userId);
                if (txCount > 0) {
                    return new SelfDeleteOutcome(SelfDeleteCode.HAS_TRANSACTIONS, txCount);
                }

                String deleteSql = "DELETE FROM users WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(deleteSql)) {
                    ps.setString(1, userId);
                    if (ps.executeUpdate() != 1) {
                        return new SelfDeleteOutcome(SelfDeleteCode.NOT_FOUND, 0);
                    }
                }

                con.commit();
                committed = true;
                return new SelfDeleteOutcome(SelfDeleteCode.DELETED, 0);
            } catch (SQLException e) {
                rollbackQuietly(con, e);
                throw e;
            } finally {
                if (!committed) {
                    rollbackQuietly(con, null);
                }
                restoreAutoCommitQuietly(con, prevAutoCommit);
            }
        }
    }

    private int countOtherActiveAdminsForUpdate(Connection con, boolean hasIsActive, String excludeId)
            throws SQLException {
        String sql = "SELECT id" + (hasIsActive ? ", is_active" : "")
                + " FROM users WHERE LOWER(TRIM(role)) = 'admin' ORDER BY id ASC FOR UPDATE";
        int count = 0;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                if (excludeId.equals(id)) {
                    continue;
                }
                if (!hasIsActive || rs.getInt("is_active") != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countTransactionsForUpdate(Connection con, String userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE id_user = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void rollbackQuietly(Connection con, SQLException primary) {
        try {
            con.rollback();
        } catch (SQLException rollbackEx) {
            if (primary != null) {
                primary.addSuppressed(rollbackEx);
            }
        }
    }

    private void restoreAutoCommitQuietly(Connection con, boolean prevAutoCommit) {
        try {
            con.setAutoCommit(prevAutoCommit);
        } catch (SQLException ignored) {
        }
    }
}
