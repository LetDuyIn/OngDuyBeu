package Model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Kiểm tra an toàn sự tồn tại của các cột migration (ví dụ users.is_active).
 * Dùng cache ngắn (2 giây) để tránh truy vấn information_schema liên tục nhưng vẫn
 * tự nhận ra ngay khi người dùng chạy file migration 001 mà không cần khởi động lại server.
 */
public final class AdminSchemaSupport {

    private static final long CACHE_TTL_MS = 2_000L;
    private static final String SQL_CHECK_USERS_IS_ACTIVE =
            "SELECT COUNT(*) FROM information_schema.COLUMNS "
            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'is_active'";

    private static volatile Boolean cachedHasIsActive;
    private static volatile long cachedAtMs;

    private AdminSchemaSupport() {
    }

    /** Trả về true nếu bảng users đã có cột is_active (đã chạy migration 001). */
    public static boolean hasUsersIsActiveColumn() throws SQLException {
        long now = System.currentTimeMillis();
        Boolean cached = cachedHasIsActive;
        if (cached != null && (now - cachedAtMs) < CACHE_TTL_MS) {
            return cached;
        }
        try (Connection con = DBConnection.getConnection()) {
            return hasUsersIsActiveColumn(con);
        }
    }

    /** Kiểm tra trực tiếp trên kết nối sẵn có và cập nhật cache. */
    public static boolean hasUsersIsActiveColumn(Connection con) throws SQLException {
        long now = System.currentTimeMillis();
        Boolean cached = cachedHasIsActive;
        if (cached != null && (now - cachedAtMs) < CACHE_TTL_MS) {
            return cached;
        }
        boolean exists;
        try (PreparedStatement ps = con.prepareStatement(SQL_CHECK_USERS_IS_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            exists = rs.next() && rs.getInt(1) > 0;
        }
        cachedHasIsActive = exists;
        cachedAtMs = now;
        return exists;
    }

    /** Xóa cache để lần gọi kế tiếp kiểm tra lại ngay. */
    public static void invalidateCache() {
        cachedHasIsActive = null;
        cachedAtMs = 0L;
    }
}
