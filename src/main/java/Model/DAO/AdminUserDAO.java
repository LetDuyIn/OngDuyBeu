package Model.DAO;

import Model.BEAN.AdminCustomerView;
import Model.BEAN.UserBean;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * DAO quản lý tài khoản (bảng users) cho khu vực quản trị v2 (/admin/customers & /admin/admins).
 *
 * Quy tắc bảo mật & an toàn dữ liệu:
 * - TUYỆT ĐỐI KHÔNG dùng SELECT * trên bảng users, KHÔNG đọc hay trả về cột password.
 * - Luôn kiểm tra AdminSchemaSupport.hasUsersIsActiveColumn(con) trước khi chạm cột is_active.
 * - Mọi câu lệnh LIKE đều dùng AdminSqlUtil.toContainsPattern + ESCAPE '!'.
 * - Khóa/Mở khóa và Xóa vĩnh viễn chạy trong 1 JDBC transaction có khóa dòng (FOR UPDATE).
 */
public class AdminUserDAO {

    private static final String ROLE_ADMIN = "admin";
    private static final String ROLE_USER = "user";

    private static final String BASE_COLUMNS = "id, username, full_name, email, address, role";
    private static final String BASE_COLUMNS_WITH_ACTIVE = "id, username, full_name, email, address, role, is_active";

    private static final Pattern AUTO_ID_PATTERN = Pattern.compile("^U[0-9]+$");
    private static final String FALLBACK_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_INSERT_ATTEMPTS = 4;

    /** Bộ đếm số tài khoản theo trạng thái cho các chip lọc (Tất cả / Hoạt động / Đã khóa). */
    public static final class StatusCounts {
        private final int total;
        private final int active;
        private final int locked;

        public StatusCounts(int total, int active, int locked) {
            this.total = total;
            this.active = active;
            this.locked = locked;
        }

        public int getTotal() {
            return total;
        }

        public int getActive() {
            return active;
        }

        public int getLocked() {
            return locked;
        }
    }

    public enum InsertOutcome {
        SUCCESS,
        DUPLICATE_USERNAME
    }

    public enum StatusChangeCode {
        SUCCESS,
        NOT_FOUND,
        SCHEMA_MISSING,
        SELF_FORBIDDEN,
        LAST_ADMIN
    }

    public static final class StatusChangeOutcome {
        private final StatusChangeCode code;
        private final UserBean user;

        public StatusChangeOutcome(StatusChangeCode code, UserBean user) {
            this.code = code;
            this.user = user;
        }

        public StatusChangeCode getCode() {
            return code;
        }

        public UserBean getUser() {
            return user;
        }
    }

    public enum HardDeleteCode {
        DELETED,
        NOT_FOUND,
        SELF_FORBIDDEN,
        USERNAME_MISMATCH,
        HAS_TRANSACTIONS,
        LAST_ADMIN
    }

    public static final class HardDeleteOutcome {
        private final HardDeleteCode code;
        private final UserBean user;
        private final int transactionCount;

        public HardDeleteOutcome(HardDeleteCode code, UserBean user, int transactionCount) {
            this.code = code;
            this.user = user;
            this.transactionCount = transactionCount;
        }

        public HardDeleteCode getCode() {
            return code;
        }

        public UserBean getUser() {
            return user;
        }

        public int getTransactionCount() {
            return transactionCount;
        }
    }

    /**
     * Đếm số tài khoản theo trạng thái (tất cả / hoạt động / đã khóa) cho một vai trò và từ khóa tìm kiếm.
     * Chạy trong 1 câu SQL duy nhất; an toàn khi chưa chạy migration 001.
     */
    public StatusCounts countByStatus(String role, String keyword) throws SQLException {
        String normalizedRole = normalizeFixedRole(role);
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            StringBuilder sql = new StringBuilder();
            if (hasIsActive) {
                sql.append("SELECT COUNT(*) AS total_count, ")
                   .append("COALESCE(SUM(CASE WHEN is_active = 1 THEN 1 ELSE 0 END), 0) AS active_count, ")
                   .append("COALESCE(SUM(CASE WHEN is_active = 0 THEN 1 ELSE 0 END), 0) AS locked_count ")
                   .append("FROM users WHERE LOWER(TRIM(role)) = ?");
            } else {
                sql.append("SELECT COUNT(*) AS total_count FROM users WHERE LOWER(TRIM(role)) = ?");
            }
            List<String> params = new ArrayList<>();
            params.add(normalizedRole);
            appendKeywordFilter(sql, params, keyword, "");

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                bindStringParams(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return new StatusCounts(0, 0, 0);
                    }
                    int total = rs.getInt("total_count");
                    if (!hasIsActive) {
                        return new StatusCounts(total, total, 0);
                    }
                    int active = rs.getInt("active_count");
                    int locked = rs.getInt("locked_count");
                    return new StatusCounts(total, active, locked);
                }
            }
        }
    }

    /**
     * Lấy một trang Khách hàng (role = 'user') kèm số đơn & tổng chi tiêu bằng 1 câu SQL LEFT JOIN duy nhất.
     * Không phát sinh N+1 query.
     */
    public List<AdminCustomerView> findCustomerPage(String keyword, String status, int offset, int limit)
            throws SQLException {
        List<AdminCustomerView> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT u.id, u.username, u.full_name, u.email, u.address, u.role");
            if (hasIsActive) {
                sql.append(", u.is_active");
            }
            sql.append(", COALESCE(tx.order_count, 0) AS order_count, COALESCE(tx.total_spent, 0) AS total_spent ")
               .append("FROM users u ")
               .append("LEFT JOIN (")
               .append("SELECT id_user, COUNT(*) AS order_count, COALESCE(SUM(total_amount), 0) AS total_spent ")
               .append("FROM transactions GROUP BY id_user")
               .append(") tx ON tx.id_user = u.id ")
               .append("WHERE LOWER(TRIM(u.role)) = ?");

            List<String> params = new ArrayList<>();
            params.add(ROLE_USER);
            appendKeywordFilter(sql, params, keyword, "u.");
            appendStatusFilter(sql, status, hasIsActive, "u.");
            sql.append(" ORDER BY u.id ASC LIMIT ? OFFSET ?");

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                int nextIdx = bindStringParams(ps, params);
                ps.setInt(nextIdx, limit);
                ps.setInt(nextIdx + 1, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapCustomer(rs, hasIsActive));
                    }
                }
            }
        }
        return list;
    }

    /**
     * Lấy một trang Quản trị viên (role = 'admin'), không truy vấn bảng transactions và không lấy password.
     */
    public List<UserBean> findAdminPage(String keyword, String status, int offset, int limit) throws SQLException {
        List<UserBean> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            StringBuilder sql = new StringBuilder("SELECT ")
                    .append(hasIsActive ? BASE_COLUMNS_WITH_ACTIVE : BASE_COLUMNS)
                    .append(" FROM users WHERE LOWER(TRIM(role)) = ?");

            List<String> params = new ArrayList<>();
            params.add(ROLE_ADMIN);
            appendKeywordFilter(sql, params, keyword, "");
            appendStatusFilter(sql, status, hasIsActive, "");
            sql.append(" ORDER BY id ASC LIMIT ? OFFSET ?");

            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                int nextIdx = bindStringParams(ps, params);
                ps.setInt(nextIdx, limit);
                ps.setInt(nextIdx + 1, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapUser(rs, hasIsActive));
                    }
                }
            }
        }
        return list;
    }

    /** Tìm một tài khoản theo mã id (không đọc password). */
    public UserBean findById(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String sql = "SELECT " + (hasIsActive ? BASE_COLUMNS_WITH_ACTIVE : BASE_COLUMNS)
                    + " FROM users WHERE id = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapUser(rs, hasIsActive) : null;
                }
            }
        }
    }

    /** Kiểm tra username đã tồn tại chưa (so sánh không phân biệt hoa thường). */
    public boolean existsByUsername(String username, String excludeId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return existsByUsername(con, username, excludeId);
        }
    }

    /** Đếm số đơn hàng của một tài khoản để kiểm tra điều kiện xóa vĩnh viễn. */
    public int countTransactionsByUserId(String userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE id_user = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Đếm tổng số quản trị viên đang hoạt động (is_active = 1 nếu đã có cột migration). */
    public int countActiveAdmins() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String sql = hasIsActive
                    ? "SELECT COUNT(*) FROM users WHERE LOWER(TRIM(role)) = 'admin' AND is_active = 1"
                    : "SELECT COUNT(*) FROM users WHERE LOWER(TRIM(role)) = 'admin'";
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Thêm tài khoản mới với mã tự sinh dạng U005, U010...
     * Nếu trùng khóa chính khi ghi đồng thời (SQLState 23000) sẽ tự thử lại và fallback sang U + 8 ký tự ngẫu nhiên.
     * Nếu trùng username (trên DB đã có UNIQUE(username) hoặc kiểm tra trước khi insert) trả về DUPLICATE_USERNAME.
     */
    public InsertOutcome insert(UserBean user, String encodedPassword) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            if (existsByUsername(con, user.getUsername(), null)) {
                return InsertOutcome.DUPLICATE_USERNAME;
            }
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            String sql = hasIsActive
                    ? "INSERT INTO users (id, username, password, full_name, email, address, role, is_active) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                    : "INSERT INTO users (id, username, password, full_name, email, address, role) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            for (int attempt = 1; attempt <= MAX_INSERT_ATTEMPTS; attempt++) {
                String candidateId = (attempt <= 2) ? generateNextId(con) : generateFallbackId();
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, candidateId);
                    ps.setString(2, user.getUsername());
                    ps.setString(3, encodedPassword);
                    ps.setString(4, user.getFullName());
                    ps.setString(5, user.getEmail());
                    ps.setString(6, user.getAddress());
                    ps.setString(7, user.getRole());
                    if (hasIsActive) {
                        ps.setInt(8, user.isActive() ? 1 : 0);
                    }
                    ps.executeUpdate();
                    user.setId(candidateId);
                    user.setPassword(null);
                    return InsertOutcome.SUCCESS;
                } catch (SQLException e) {
                    if ("23000".equals(e.getSQLState())) {
                        // Phân biệt trùng username với trùng khóa chính id
                        if (existsByUsername(con, user.getUsername(), null)) {
                            return InsertOutcome.DUPLICATE_USERNAME;
                        }
                        if (attempt < MAX_INSERT_ATTEMPTS) {
                            continue;
                        }
                    }
                    throw e;
                }
            }
            throw new SQLException("Không thể sinh mã tài khoản duy nhất sau nhiều lần thử.");
        }
    }

    /** Cập nhật hồ sơ (full_name, email, address); không cho đổi username hay role. */
    public boolean updateProfile(String id, String expectedRole, String fullName, String email, String address)
            throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, address = ? "
                + "WHERE id = ? AND LOWER(TRIM(role)) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setString(4, id);
            ps.setString(5, normalizeFixedRole(expectedRole));
            return ps.executeUpdate() > 0;
        }
    }

    /** Cập nhật mật khẩu đã mã hóa cho tài khoản khớp đúng vai trò của route. */
    public boolean updatePassword(String id, String expectedRole, String encodedPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id = ? AND LOWER(TRIM(role)) = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, encodedPassword);
            ps.setString(2, id);
            ps.setString(3, normalizeFixedRole(expectedRole));
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Khóa (active=false) hoặc Mở khóa (active=true) tài khoản trong 1 JDBC transaction.
     * Kiểm tra khóa dòng (FOR UPDATE) để ngăn tự khóa chính mình hoặc khóa quản trị viên hoạt động cuối cùng.
     */
    public StatusChangeOutcome setActiveStatus(String targetId, String expectedRole, boolean active,
                                               String currentAdminId) throws SQLException {
        String normalizedRole = normalizeFixedRole(expectedRole);
        try (Connection con = DBConnection.getConnection()) {
            if (!AdminSchemaSupport.hasUsersIsActiveColumn(con)) {
                return new StatusChangeOutcome(StatusChangeCode.SCHEMA_MISSING, null);
            }

            boolean prevAutoCommit = con.getAutoCommit();
            boolean committed = false;
            con.setAutoCommit(false);
            try {
                UserBean target;
                int otherActiveAdmins = 0;

                if (ROLE_ADMIN.equals(normalizedRole)) {
                    // Khóa tất cả dòng admin theo thứ tự id ASC để tránh deadlock và race condition
                    AdminLockSnapshot snapshot = lockAllAdmins(con, true, targetId);
                    target = snapshot.target;
                    otherActiveAdmins = snapshot.otherActiveAdmins;
                } else {
                    target = lockSingleUser(con, true, targetId, normalizedRole);
                }

                if (target == null) {
                    return new StatusChangeOutcome(StatusChangeCode.NOT_FOUND, null);
                }

                if (!active) {
                    if (currentAdminId != null && target.getId().equals(currentAdminId)) {
                        return new StatusChangeOutcome(StatusChangeCode.SELF_FORBIDDEN, target);
                    }
                    if (ROLE_ADMIN.equals(normalizedRole) && target.isActive() && otherActiveAdmins < 1) {
                        return new StatusChangeOutcome(StatusChangeCode.LAST_ADMIN, target);
                    }
                }

                String updateSql = "UPDATE users SET is_active = ? WHERE id = ? AND LOWER(TRIM(role)) = ?";
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, active ? 1 : 0);
                    ps.setString(2, target.getId());
                    ps.setString(3, normalizedRole);
                    ps.executeUpdate();
                }

                target.setActive(active);
                con.commit();
                committed = true;
                return new StatusChangeOutcome(StatusChangeCode.SUCCESS, target);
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
     * Xóa vĩnh viễn tài khoản trong 1 JDBC transaction duy nhất:
     * 1. Khóa dòng (FOR UPDATE), xác minh tồn tại và đúng vai trò của route.
     * 2. Cấm tự xóa chính mình và yêu cầu confirmUsername khớp chính xác username mục tiêu.
     * 3. Kiểm tra transactions WHERE id_user = ?; có >= 1 đơn hàng -> rollback & từ chối.
     * 4. Nếu là admin: bảo đảm còn >= 1 admin hoạt động khác -> mới cho phép DELETE.
     */
    public HardDeleteOutcome hardDeleteInTransaction(String targetId, String expectedRole,
                                                     String confirmUsername, String currentAdminId)
            throws SQLException {
        String normalizedRole = normalizeFixedRole(expectedRole);
        try (Connection con = DBConnection.getConnection()) {
            boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn(con);
            boolean prevAutoCommit = con.getAutoCommit();
            boolean committed = false;
            con.setAutoCommit(false);
            try {
                UserBean target;
                int otherActiveAdmins = 0;

                if (ROLE_ADMIN.equals(normalizedRole)) {
                    // Khóa toàn bộ các dòng admin theo id ASC bằng FOR UPDATE để tránh xóa đồng thời admin cuối cùng
                    AdminLockSnapshot snapshot = lockAllAdmins(con, hasIsActive, targetId);
                    target = snapshot.target;
                    otherActiveAdmins = snapshot.otherActiveAdmins;
                } else {
                    target = lockSingleUser(con, hasIsActive, targetId, normalizedRole);
                }

                if (target == null) {
                    return new HardDeleteOutcome(HardDeleteCode.NOT_FOUND, null, 0);
                }

                if (currentAdminId != null && target.getId().equals(currentAdminId)) {
                    return new HardDeleteOutcome(HardDeleteCode.SELF_FORBIDDEN, target, 0);
                }

                String entered = confirmUsername == null ? "" : confirmUsername.trim();
                if (target.getUsername() == null || !target.getUsername().equals(entered)) {
                    return new HardDeleteOutcome(HardDeleteCode.USERNAME_MISMATCH, target, 0);
                }

                int txCount = countTransactionsForUpdate(con, target.getId());
                if (txCount > 0) {
                    return new HardDeleteOutcome(HardDeleteCode.HAS_TRANSACTIONS, target, txCount);
                }

                if (ROLE_ADMIN.equals(normalizedRole) && otherActiveAdmins < 1) {
                    return new HardDeleteOutcome(HardDeleteCode.LAST_ADMIN, target, 0);
                }

                String deleteSql = "DELETE FROM users WHERE id = ? AND LOWER(TRIM(role)) = ?";
                int deleted;
                try (PreparedStatement ps = con.prepareStatement(deleteSql)) {
                    ps.setString(1, target.getId());
                    ps.setString(2, normalizedRole);
                    deleted = ps.executeUpdate();
                }

                if (deleted != 1) {
                    return new HardDeleteOutcome(HardDeleteCode.NOT_FOUND, null, 0);
                }

                con.commit();
                committed = true;
                return new HardDeleteOutcome(HardDeleteCode.DELETED, target, 0);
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

    private static final class AdminLockSnapshot {
        final UserBean target;
        final int otherActiveAdmins;

        AdminLockSnapshot(UserBean target, int otherActiveAdmins) {
            this.target = target;
            this.otherActiveAdmins = otherActiveAdmins;
        }
    }

    private AdminLockSnapshot lockAllAdmins(Connection con, boolean hasIsActive, String targetId)
            throws SQLException {
        String sql = "SELECT " + (hasIsActive ? BASE_COLUMNS_WITH_ACTIVE : BASE_COLUMNS)
                + " FROM users WHERE LOWER(TRIM(role)) = 'admin' ORDER BY id ASC FOR UPDATE";
        UserBean target = null;
        int otherActiveAdmins = 0;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UserBean row = mapUser(rs, hasIsActive);
                if (targetId != null && targetId.equals(row.getId())) {
                    target = row;
                } else if (row.isActive()) {
                    otherActiveAdmins++;
                }
            }
        }
        return new AdminLockSnapshot(target, otherActiveAdmins);
    }

    private UserBean lockSingleUser(Connection con, boolean hasIsActive, String targetId, String expectedRole)
            throws SQLException {
        String sql = "SELECT " + (hasIsActive ? BASE_COLUMNS_WITH_ACTIVE : BASE_COLUMNS)
                + " FROM users WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, targetId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserBean user = mapUser(rs, hasIsActive);
                String actualRole = user.getRole() == null ? "" : user.getRole().trim().toLowerCase(Locale.ROOT);
                return expectedRole.equals(actualRole) ? user : null;
            }
        }
    }

    private int countTransactionsForUpdate(Connection con, String userId) throws SQLException {
        // Locking read (FOR UPDATE) tránh đọc snapshot cũ trong InnoDB REPEATABLE READ khi xóa tài khoản
        String sql = "SELECT COUNT(*) FROM transactions WHERE id_user = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private boolean existsByUsername(Connection con, String username, String excludeId) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        boolean hasExclude = excludeId != null && !excludeId.trim().isEmpty();
        String sql = hasExclude
                ? "SELECT 1 FROM users WHERE LOWER(TRIM(username)) = LOWER(?) AND id <> ? LIMIT 1"
                : "SELECT 1 FROM users WHERE LOWER(TRIM(username)) = LOWER(?) LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            if (hasExclude) {
                ps.setString(2, excludeId.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String generateNextId(Connection con) throws SQLException {
        // Chỉ xét các mã khớp ^U[0-9]+$ để tìm số lớn nhất rồi cộng 1
        String sql = "SELECT id FROM users WHERE id LIKE 'U%'";
        long maxNumber = 0L;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                if (id != null && AUTO_ID_PATTERN.matcher(id).matches()) {
                    try {
                        long num = Long.parseLong(id.substring(1));
                        if (num > maxNumber) {
                            maxNumber = num;
                        }
                    } catch (NumberFormatException ignored) {
                        // Bỏ qua mã có phần số vượt quá phạm vi long
                    }
                }
            }
        }
        if (maxNumber == Long.MAX_VALUE) {
            return generateFallbackId();
        }
        String candidate = String.format("U%03d", maxNumber + 1L);
        return candidate.length() <= 50 ? candidate : generateFallbackId();
    }

    private String generateFallbackId() {
        StringBuilder sb = new StringBuilder(9);
        sb.append('U');
        for (int i = 0; i < 8; i++) {
            sb.append(FALLBACK_CHARS.charAt(RANDOM.nextInt(FALLBACK_CHARS.length())));
        }
        return sb.toString();
    }

    private void appendKeywordFilter(StringBuilder sql, List<String> params, String keyword, String aliasPrefix) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = AdminSqlUtil.toContainsPattern(keyword);
            sql.append(" AND (")
               .append(aliasPrefix).append("id LIKE ? ESCAPE '!' OR ")
               .append(aliasPrefix).append("username LIKE ? ESCAPE '!' OR ")
               .append(aliasPrefix).append("full_name LIKE ? ESCAPE '!' OR ")
               .append(aliasPrefix).append("email LIKE ? ESCAPE '!')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
    }

    private void appendStatusFilter(StringBuilder sql, String status, boolean hasIsActive, String aliasPrefix) {
        if (!hasIsActive || status == null) {
            return;
        }
        if ("active".equals(status)) {
            sql.append(" AND ").append(aliasPrefix).append("is_active = 1");
        } else if ("locked".equals(status)) {
            sql.append(" AND ").append(aliasPrefix).append("is_active = 0");
        }
    }

    private int bindStringParams(PreparedStatement ps, List<String> params) throws SQLException {
        int index = 1;
        for (String param : params) {
            ps.setString(index++, param);
        }
        return index;
    }

    private String normalizeFixedRole(String role) {
        if (role != null && ROLE_ADMIN.equalsIgnoreCase(role.trim())) {
            return ROLE_ADMIN;
        }
        return ROLE_USER;
    }

    private UserBean mapUser(ResultSet rs, boolean hasIsActive) throws SQLException {
        UserBean user = new UserBean();
        user.setId(rs.getString("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(null);
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setAddress(rs.getString("address"));
        user.setRole(rs.getString("role"));
        user.setActive(!hasIsActive || rs.getInt("is_active") != 0);
        return user;
    }

    private AdminCustomerView mapCustomer(ResultSet rs, boolean hasIsActive) throws SQLException {
        AdminCustomerView view = new AdminCustomerView();
        view.setId(rs.getString("id"));
        view.setUsername(rs.getString("username"));
        view.setFullName(rs.getString("full_name"));
        view.setEmail(rs.getString("email"));
        view.setAddress(rs.getString("address"));
        view.setRole(rs.getString("role"));
        view.setActive(!hasIsActive || rs.getInt("is_active") != 0);
        view.setOrderCount(rs.getInt("order_count"));
        view.setTotalSpent(rs.getLong("total_spent"));
        return view;
    }

    private void rollbackQuietly(Connection con, SQLException primary) {
        try {
            con.rollback();
        } catch (SQLException suppressed) {
            if (primary != null) {
                primary.addSuppressed(suppressed);
            }
        }
    }

    private void restoreAutoCommitQuietly(Connection con, boolean prevAutoCommit) {
        try {
            con.setAutoCommit(prevAutoCommit);
        } catch (SQLException ignored) {
            // Bỏ qua lỗi khi khôi phục autoCommit ngay trước lúc đóng kết nối
        }
    }
}
