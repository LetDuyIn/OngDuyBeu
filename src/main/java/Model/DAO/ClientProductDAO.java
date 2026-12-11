package Model.DAO;

import Model.BEAN.ProductBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO chỉ đọc thực đơn (bảng products) cho trang khách hàng.
 * Luôn chỉ lấy các món đang bán (is_available = 1).
 */
public class ClientProductDAO {

    /** Lấy danh sách món ăn đang bán theo từ khóa và loại món (nếu có). */
    public List<ProductBean> findAvailableProducts(String keyword, String category) throws SQLException {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, name, price, categories, img_url, is_available "
                + "FROM products WHERE is_available = 1");

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (name LIKE ? ESCAPE '!' OR categories LIKE ? ESCAPE '!')");
            String pattern = AdminSqlUtil.toContainsPattern(keyword);
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND categories = ?");
            params.add(category);
        }
        sql.append(" ORDER BY categories ASC, name ASC, id ASC");

        List<ProductBean> products = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, String.valueOf(params.get(i)));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductBean product = new ProductBean();
                    product.setId(rs.getString("id"));
                    product.setName(rs.getString("name"));
                    product.setPrice(rs.getInt("price"));
                    product.setCategories(rs.getString("categories"));
                    product.setImgUrl(rs.getString("img_url"));
                    product.setAvailable(rs.getInt("is_available") == 1);
                    products.add(product);
                }
            }
        }
        return products;
    }

    /** Lấy chi tiết một món ăn đang bán theo id; trả về null nếu không tồn tại hoặc đã ẩn. */
    public ProductBean findAvailableById(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT id, name, price, categories, img_url, is_available "
                + "FROM products WHERE id = ? AND is_available = 1 LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                ProductBean product = new ProductBean();
                product.setId(rs.getString("id"));
                product.setName(rs.getString("name"));
                product.setPrice(rs.getInt("price"));
                product.setCategories(rs.getString("categories"));
                product.setImgUrl(rs.getString("img_url"));
                product.setAvailable(rs.getInt("is_available") == 1);
                return product;
            }
        }
    }

    /** Lấy danh sách loại món ăn hiện có món đang bán để hiển thị bộ lọc. */
    public List<String> findAvailableCategories() throws SQLException {
        String sql = "SELECT DISTINCT categories FROM products "
                + "WHERE is_available = 1 AND categories IS NOT NULL AND categories <> '' "
                + "ORDER BY categories ASC";
        List<String> categories = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString("categories"));
            }
        }
        return categories;
    }
}
