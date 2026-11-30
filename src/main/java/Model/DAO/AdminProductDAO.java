package Model.DAO;

import Model.BEAN.ProductBean;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * DAO quản lý món ăn (bảng products) cho khu vực admin.
 * Quy tắc: KHÔNG bao giờ DELETE FROM products; xóa mềm dùng is_available = 0, khôi phục dùng is_available = 1.
 */
public class AdminProductDAO {

    private static final Pattern AUTO_ID_PATTERN = Pattern.compile("^P[0-9]+$");
    private static final String FALLBACK_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_INSERT_ATTEMPTS = 4;

    private static final String INSERT_SQL =
            "INSERT INTO products (id, name, price, categories, img_url, is_available) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL =
            "UPDATE products SET name = ?, price = ?, categories = ?, img_url = ?, is_available = ? WHERE id = ?";
    private static final String HIDE_SQL =
            "UPDATE products SET is_available = 0 WHERE id = ?";
    private static final String RESTORE_SQL =
            "UPDATE products SET is_available = 1 WHERE id = ?";

    /** Đếm tổng số món theo từng trạng thái (Tất cả / Đang bán / Đã ẩn) theo từ khóa và loại hiện tại. */
    public int[] countByStatus(String keyword, String category) throws SQLException {
        List<Object> params = new ArrayList<>();
        // Không truyền status để luôn tính đủ cả 3 chip đếm theo keyword + category
        String whereClause = buildWhereClause(keyword, category, null, params);
        String sql = "SELECT COUNT(*), "
                + "COALESCE(SUM(CASE WHEN is_available = 1 THEN 1 ELSE 0 END), 0), "
                + "COALESCE(SUM(CASE WHEN is_available = 0 THEN 1 ELSE 0 END), 0) "
                + "FROM products" + whereClause;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[] { rs.getInt(1), rs.getInt(2), rs.getInt(3) };
                }
                return new int[] { 0, 0, 0 };
            }
        }
    }

    /** Đếm tổng số món khớp điều kiện lọc để phục vụ phân trang. */
    public int countProducts(String keyword, String category, String status) throws SQLException {
        List<Object> params = new ArrayList<>();
        String whereClause = buildWhereClause(keyword, category, status, params);
        String sql = "SELECT COUNT(*) FROM products" + whereClause;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Lấy danh sách món theo trang (gồm cả món đang bán và món đã ẩn). */
    public List<ProductBean> findProducts(String keyword, String category, String status, int offset, int limit)
            throws SQLException {
        List<Object> params = new ArrayList<>();
        String whereClause = buildWhereClause(keyword, category, status, params);
        String sql = "SELECT id, name, price, categories, img_url, is_available "
                + "FROM products" + whereClause
                + " ORDER BY id ASC LIMIT ? OFFSET ?";
        params.add(limit);
        params.add(offset);

        List<ProductBean> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Lấy danh sách loại món (DISTINCT categories) để đổ dropdown lọc và gợi ý trên form. */
    public List<String> findAllCategories() throws SQLException {
        String sql = "SELECT DISTINCT categories FROM products "
                + "WHERE categories IS NOT NULL AND categories <> '' "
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

    /** Tìm một món ăn theo mã id (không phân biệt đang bán hay đã ẩn). */
    public ProductBean findById(String id) throws SQLException {
        String sql = "SELECT id, name, price, categories, img_url, is_available FROM products WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Thêm món mới với mã tự sinh dạng P007, P010...
     * Nếu trùng khóa chính do ghi đồng thời (SQLState 23000) sẽ thử lại, sau đó fallback sang mã ngẫu nhiên ngắn.
     */
    public void insert(ProductBean product) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            for (int attempt = 1; attempt <= MAX_INSERT_ATTEMPTS; attempt++) {
                String candidateId = (attempt <= 2) ? generateNextId(con) : generateFallbackId();
                try (PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
                    ps.setString(1, candidateId);
                    ps.setString(2, product.getName());
                    ps.setInt(3, product.getPrice());
                    ps.setString(4, product.getCategories());
                    ps.setString(5, product.getImgUrl());
                    ps.setInt(6, product.isAvailable() ? 1 : 0);
                    ps.executeUpdate();
                    product.setId(candidateId);
                    return;
                } catch (SQLException e) {
                    if ("23000".equals(e.getSQLState()) && attempt < MAX_INSERT_ATTEMPTS) {
                        continue;
                    }
                    throw e;
                }
            }
        }
    }

    /** Cập nhật thông tin món ăn (giữ nguyên mã id). */
    public boolean update(ProductBean product) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, product.getName());
            ps.setInt(2, product.getPrice());
            ps.setString(3, product.getCategories());
            ps.setString(4, product.getImgUrl());
            ps.setInt(5, product.isAvailable() ? 1 : 0);
            ps.setString(6, product.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Xóa mềm món ăn: đặt is_available = 0. */
    public boolean hideProduct(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(HIDE_SQL)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Khôi phục món ăn đã ẩn: đặt is_available = 1. */
    public boolean restoreProduct(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(RESTORE_SQL)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private String generateNextId(Connection con) throws SQLException {
        // Chỉ xét các mã khớp ^P[0-9]+$ để tìm số lớn nhất rồi cộng 1
        String sql = "SELECT id FROM products WHERE id LIKE 'P%'";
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
        long nextNumber = maxNumber + 1L;
        String candidate = String.format("P%03d", nextNumber);
        return candidate.length() <= 50 ? candidate : generateFallbackId();
    }

    private String generateFallbackId() {
        StringBuilder sb = new StringBuilder(9);
        sb.append('P');
        for (int i = 0; i < 8; i++) {
            sb.append(FALLBACK_CHARS.charAt(RANDOM.nextInt(FALLBACK_CHARS.length())));
        }
        return sb.toString();
    }

    private String buildWhereClause(String keyword, String category, String status, List<Object> params) {
        List<String> conditions = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = AdminSqlUtil.toContainsPattern(keyword);
            conditions.add("(name LIKE ? ESCAPE '!' OR id LIKE ? ESCAPE '!')");
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null && !category.trim().isEmpty()) {
            conditions.add("categories = ?");
            params.add(category.trim());
        }
        if ("available".equals(status)) {
            conditions.add("is_available = 1");
        } else if ("hidden".equals(status)) {
            conditions.add("is_available = 0");
        }

        if (conditions.isEmpty()) {
            return "";
        }
        return " WHERE " + String.join(" AND ", conditions);
    }

    private void bindParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private ProductBean mapRow(ResultSet rs) throws SQLException {
        ProductBean p = new ProductBean();
        p.setId(rs.getString("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getInt("price"));
        p.setCategories(rs.getString("categories"));
        p.setImgUrl(rs.getString("img_url"));
        p.setAvailable(rs.getInt("is_available") == 1);
        return p;
    }
}
