package Model.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lớp tạo kết nối JDBC tới database duybeudb.
 * Thông tin kết nối đọc từ db.properties (không hard-code trong code).
 * Cách dùng (luôn đóng bằng try-with-resources):
 *   try (Connection con = DBConnection.getConnection();
 *        PreparedStatement ps = con.prepareStatement(sql)) { ... }
 */
public final class DBConnection {

    private static final String URL = AppConfig.get("db.url",
            "jdbc:mysql://localhost:3306/duybeudb?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh");
    private static final String USER = AppConfig.get("db.user", "root");
    private static final String PASSWORD = AppConfig.get("db.password", "");

    static {
        String driver = AppConfig.get("db.driver", "com.mysql.cj.jdbc.Driver");
        try {
            // Nạp driver để DriverManager nhận diện (cần thiết khi chạy trong Tomcat)
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Không tìm thấy JDBC driver: " + driver, e);
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
