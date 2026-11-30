package Model.DAO;

import Model.BEAN.AdminProductStatView;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thống kê số lượng bán ra và doanh thu từng món ăn (chỉ đọc).
 * Luôn dùng unit_price_at_time (không dùng products.price) và LEFT JOIN products để không sót món ẩn/đã mất.
 */
public class AdminStatisticsDAO {

    public List<AdminProductStatView> findProductSalesStats(Date fromDate, Date toDate) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT tc.id_products, "
                + "p.id AS matched_product_id, "
                + "p.name AS product_name, "
                + "p.categories, "
                + "p.is_available, "
                + "SUM(tc.quantity) AS total_quantity, "
                + "SUM(CAST(tc.quantity AS SIGNED) * CAST(tc.unit_price_at_time AS SIGNED)) AS total_revenue, "
                + "COUNT(DISTINCT tc.id_transactions) AS order_count "
                + "FROM transactions_contents tc "
                + "INNER JOIN transactions t ON t.id = tc.id_transactions "
                + "LEFT JOIN products p ON p.id = tc.id_products");

        List<Date> params = new ArrayList<>();
        List<String> conditions = new ArrayList<>();
        if (fromDate != null) {
            conditions.add("t.created_at >= ?");
            params.add(fromDate);
        }
        if (toDate != null) {
            conditions.add("t.created_at <= ?");
            params.add(toDate);
        }
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        sql.append(" GROUP BY tc.id_products, p.id, p.name, p.categories, p.is_available "
                + "ORDER BY total_quantity DESC, total_revenue DESC, tc.id_products ASC");

        List<AdminProductStatView> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AdminProductStatView item = new AdminProductStatView();
                    item.setProductId(rs.getString("id_products"));
                    boolean exists = rs.getString("matched_product_id") != null;
                    item.setProductExists(exists);
                    if (exists) {
                        item.setProductName(rs.getString("product_name"));
                        item.setCategories(rs.getString("categories"));
                        item.setProductAvailable(rs.getInt("is_available") == 1);
                    }
                    item.setTotalQuantity(rs.getLong("total_quantity"));
                    item.setTotalRevenue(rs.getLong("total_revenue"));
                    item.setOrderCount(rs.getInt("order_count"));
                    list.add(item);
                }
            }
        }
        return list;
    }
}
