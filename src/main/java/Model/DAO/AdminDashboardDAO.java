package Model.DAO;

import Model.BEAN.AdminDailyRevenuePoint;
import Model.BEAN.AdminDashboardStats;
import Model.BEAN.AdminRecentTransaction;
import Model.BEAN.AdminTopProduct;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO truy vấn số liệu thống kê, doanh thu theo ngày, top món bán chạy và đơn hàng gần đây (/admin).
 */
public class AdminDashboardDAO {

    private static final String SQL_AVAILABLE_PRODUCTS =
            "SELECT COUNT(*) FROM products WHERE is_available = 1";
    private static final String SQL_HIDDEN_PRODUCTS =
            "SELECT COUNT(*) FROM products WHERE is_available = 0";
    private static final String SQL_CUSTOMER_COUNT =
            "SELECT COUNT(*) FROM users WHERE LOWER(TRIM(role)) = 'user'";
    private static final String SQL_ADMIN_COUNT =
            "SELECT COUNT(*) FROM users WHERE LOWER(TRIM(role)) = 'admin'";
    private static final String SQL_TRANSACTION_SUMMARY =
            "SELECT COUNT(*) AS tx_count, COALESCE(SUM(total_amount), 0) AS total_revenue FROM transactions";
    private static final String SQL_PERIOD_SUMMARY =
            "SELECT COUNT(*) AS tx_count, COALESCE(SUM(total_amount), 0) AS total_revenue "
            + "FROM transactions WHERE created_at BETWEEN ? AND ?";
    private static final String SQL_DAILY_REVENUE =
            "SELECT created_at, COUNT(*) AS order_count, COALESCE(SUM(total_amount), 0) AS revenue "
            + "FROM transactions "
            + "WHERE created_at BETWEEN ? AND ? "
            + "GROUP BY created_at "
            + "ORDER BY created_at ASC";
    private static final String SQL_TOP_PRODUCTS =
            "SELECT tc.id_products, "
            + "p.id AS matched_product_id, "
            + "p.name AS product_name, "
            + "p.is_available, "
            + "SUM(tc.quantity) AS total_quantity, "
            + "SUM(CAST(tc.quantity AS SIGNED) * CAST(tc.unit_price_at_time AS SIGNED)) AS total_revenue "
            + "FROM transactions_contents tc "
            + "INNER JOIN transactions t ON t.id = tc.id_transactions "
            + "LEFT JOIN products p ON p.id = tc.id_products "
            + "GROUP BY tc.id_products, p.id, p.name, p.is_available "
            + "ORDER BY total_quantity DESC, total_revenue DESC, tc.id_products ASC "
            + "LIMIT ?";
    private static final String SQL_RECENT_TRANSACTIONS =
            "SELECT t.id, t.id_user, t.created_at, t.total_amount, u.full_name, u.username "
            + "FROM transactions t "
            + "LEFT JOIN users u ON u.id = t.id_user "
            + "ORDER BY t.created_at DESC, t.id DESC "
            + "LIMIT ?";

    /**
     * Lấy 6 chỉ số KPI tổng hợp (không tính so sánh kỳ).
     */
    public AdminDashboardStats getStats() throws SQLException {
        return getStats(null, null, null, null);
    }

    /**
     * Lấy 6 chỉ số KPI tổng hợp kèm số đơn và doanh thu của kỳ hiện tại / kỳ trước.
     */
    public AdminDashboardStats getStats(LocalDate currentStart, LocalDate currentEnd,
                                        LocalDate prevStart, LocalDate prevEnd) throws SQLException {
        AdminDashboardStats stats = new AdminDashboardStats();
        try (Connection con = DBConnection.getConnection()) {
            stats.setAvailableProducts(queryCount(con, SQL_AVAILABLE_PRODUCTS));
            stats.setHiddenProducts(queryCount(con, SQL_HIDDEN_PRODUCTS));
            stats.setCustomerCount(queryCount(con, SQL_CUSTOMER_COUNT));
            stats.setAdminCount(queryCount(con, SQL_ADMIN_COUNT));

            try (PreparedStatement ps = con.prepareStatement(SQL_TRANSACTION_SUMMARY);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTransactionCount(rs.getInt("tx_count"));
                    stats.setTotalRevenue(rs.getLong("total_revenue"));
                }
            }

            if (currentStart != null && currentEnd != null) {
                long[] curr = queryPeriodSummary(con, currentStart, currentEnd);
                stats.setCurrentPeriodOrders((int) curr[0]);
                stats.setCurrentPeriodRevenue(curr[1]);
            }
            if (prevStart != null && prevEnd != null) {
                long[] prev = queryPeriodSummary(con, prevStart, prevEnd);
                stats.setPreviousPeriodOrders((int) prev[0]);
                stats.setPreviousPeriodRevenue(prev[1]);
            }
        }
        return stats;
    }

    /**
     * Truy vấn doanh thu và số đơn theo từng ngày có phát sinh giao dịch trong khoảng [startDate, endDate].
     */
    public List<AdminDailyRevenuePoint> getDailyRevenuePoints(LocalDate startDate, LocalDate endDate)
            throws SQLException {
        List<AdminDailyRevenuePoint> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DAILY_REVENUE)) {
            ps.setDate(1, Date.valueOf(startDate));
            ps.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqlDate = rs.getDate("created_at");
                    if (sqlDate == null) {
                        continue;
                    }
                    AdminDailyRevenuePoint point = new AdminDailyRevenuePoint();
                    point.setDate(sqlDate.toLocalDate());
                    point.setOrderCount(rs.getInt("order_count"));
                    point.setRevenue(rs.getLong("revenue"));
                    list.add(point);
                }
            }
        }
        return list;
    }

    /**
     * Truy vấn Top N món bán chạy theo tổng số lượng bán ra (dùng unit_price_at_time, LEFT JOIN products).
     */
    public List<AdminTopProduct> getTopProducts(int limit) throws SQLException {
        int safeLimit = Math.max(1, limit);
        List<AdminTopProduct> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_TOP_PRODUCTS)) {
            ps.setInt(1, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AdminTopProduct item = new AdminTopProduct();
                    item.setProductId(rs.getString("id_products"));
                    boolean exists = rs.getString("matched_product_id") != null;
                    item.setProductExists(exists);
                    if (exists) {
                        item.setProductName(rs.getString("product_name"));
                        item.setAvailable(rs.getInt("is_available") == 1);
                    }
                    item.setTotalQuantity(rs.getLong("total_quantity"));
                    item.setTotalRevenue(rs.getLong("total_revenue"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    /**
     * Lấy danh sách đơn hàng gần đây nhất (không lấy cột mật khẩu từ bảng users).
     */
    public List<AdminRecentTransaction> getRecentTransactions(int limit) throws SQLException {
        int safeLimit = Math.max(1, limit);
        List<AdminRecentTransaction> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_RECENT_TRANSACTIONS)) {
            ps.setInt(1, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AdminRecentTransaction tx = new AdminRecentTransaction();
                    tx.setId(rs.getString("id"));
                    tx.setUserId(rs.getString("id_user"));
                    tx.setCreatedAt(rs.getDate("created_at"));
                    tx.setTotalAmount(rs.getInt("total_amount"));
                    tx.setCustomerFullName(rs.getString("full_name"));
                    tx.setCustomerUsername(rs.getString("username"));
                    list.add(tx);
                }
            }
        }
        return list;
    }

    private int queryCount(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private long[] queryPeriodSummary(Connection con, LocalDate fromDate, LocalDate toDate) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_PERIOD_SUMMARY)) {
            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new long[]{rs.getInt("tx_count"), rs.getLong("total_revenue")};
                }
            }
        }
        return new long[]{0L, 0L};
    }
}
