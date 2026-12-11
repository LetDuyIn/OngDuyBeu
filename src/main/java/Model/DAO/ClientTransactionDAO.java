package Model.DAO;

import Model.BEAN.AdminTransactionItemView;
import Model.BEAN.CartItem;
import Model.BEAN.ClientOrderView;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * DAO phục vụ tạo đơn hàng (thanh toán) và xem lịch sử đơn hàng của khách hàng.
 */
public class ClientTransactionDAO {

    private static final Pattern AUTO_ID_PATTERN = Pattern.compile("^T[0-9]+$");
    private static final String FALLBACK_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_INSERT_ATTEMPTS = 4;

    public enum CreateOrderStatus {
        SUCCESS,
        EMPTY_CART,
        UNAVAILABLE_PRODUCT,
        AMOUNT_OVERFLOW
    }

    public static final class CreateOrderOutcome {
        private final CreateOrderStatus status;
        private final String transactionId;
        private final int totalAmount;
        private final String failedProductName;

        private CreateOrderOutcome(CreateOrderStatus status, String transactionId,
                                   int totalAmount, String failedProductName) {
            this.status = status;
            this.transactionId = transactionId;
            this.totalAmount = totalAmount;
            this.failedProductName = failedProductName;
        }

        public static CreateOrderOutcome success(String transactionId, int totalAmount) {
            return new CreateOrderOutcome(CreateOrderStatus.SUCCESS, transactionId, totalAmount, null);
        }

        public static CreateOrderOutcome error(CreateOrderStatus status, String failedProductName) {
            return new CreateOrderOutcome(status, null, 0, failedProductName);
        }

        public CreateOrderStatus getStatus() { return status; }
        public String getTransactionId() { return transactionId; }
        public int getTotalAmount() { return totalAmount; }
        public String getFailedProductName() { return failedProductName; }
    }

    private static final class VerifiedLine {
        final String productId;
        final int quantity;
        final int unitPrice;

        VerifiedLine(String productId, int quantity, int unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }

    /**
     * Tạo đơn hàng mới trong 1 JDBC transaction:
     * - Kiểm tra lại từng món trong bảng products (is_available = 1) và lấy giá hiện hành từ DB.
     * - Tính tổng tiền bằng long trước khi ép về int.
     * - Ghi vào transactions và transactions_contents.
     */
    public CreateOrderOutcome createOrder(String userId, String address, List<CartItem> requestedItems)
            throws SQLException {
        if (requestedItems == null || requestedItems.isEmpty()) {
            return CreateOrderOutcome.error(CreateOrderStatus.EMPTY_CART, null);
        }

        try (Connection con = DBConnection.getConnection()) {
            boolean prevAutoCommit = con.getAutoCommit();
            boolean committed = false;
            con.setAutoCommit(false);

            try {
                List<VerifiedLine> lines = new ArrayList<>();
                long total = 0L;

                String checkSql = "SELECT id, name, price, is_available FROM products WHERE id = ? LIMIT 1";
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                    for (CartItem item : requestedItems) {
                        if (item == null || item.getProductId() == null || item.getQuantity() <= 0) {
                            continue;
                        }
                        ps.setString(1, item.getProductId());
                        try (ResultSet rs = ps.executeQuery()) {
                            boolean found = rs.next();
                            if (!found || rs.getInt("is_available") != 1) {
                                String name = found ? rs.getString("name") : item.getProductName();
                                return CreateOrderOutcome.error(CreateOrderStatus.UNAVAILABLE_PRODUCT, name);
                            }
                            int price = rs.getInt("price");
                            long lineTotal = (long) price * item.getQuantity();
                            total += lineTotal;
                            if (total > Integer.MAX_VALUE) {
                                return CreateOrderOutcome.error(CreateOrderStatus.AMOUNT_OVERFLOW, null);
                            }
                            lines.add(new VerifiedLine(rs.getString("id"), item.getQuantity(), price));
                        }
                    }
                }

                if (lines.isEmpty()) {
                    return CreateOrderOutcome.error(CreateOrderStatus.EMPTY_CART, null);
                }

                int totalAmount = (int) total;
                Date today = Date.valueOf(LocalDate.now());
                String txId = insertTransactionWithRetry(con, userId, today, address, totalAmount);

                String insertItemSql = "INSERT INTO transactions_contents "
                        + "(id_transactions, id_products, quantity, unit_price_at_time) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(insertItemSql)) {
                    for (VerifiedLine line : lines) {
                        ps.setString(1, txId);
                        ps.setString(2, line.productId);
                        ps.setInt(3, line.quantity);
                        ps.setInt(4, line.unitPrice);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();
                committed = true;
                return CreateOrderOutcome.success(txId, totalAmount);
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

    /** Lấy danh sách đơn hàng của 1 user kèm chi tiết từng món, mới nhất lên đầu. */
    public List<ClientOrderView> findOrdersByUserId(String userId) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String sql = "SELECT id, created_at, address, total_amount "
                + "FROM transactions WHERE id_user = ? ORDER BY created_at DESC, id DESC";

        Map<String, ClientOrderView> orderMap = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClientOrderView order = new ClientOrderView();
                    order.setId(rs.getString("id"));
                    order.setCreatedAt(rs.getDate("created_at"));
                    order.setAddress(rs.getString("address"));
                    order.setTotalAmount(rs.getInt("total_amount"));
                    order.setItems(new ArrayList<>());
                    orderMap.put(order.getId(), order);
                }
            }

            if (!orderMap.isEmpty()) {
                loadItemsForOrders(con, orderMap);
            }
        }
        return new ArrayList<>(orderMap.values());
    }

    private void loadItemsForOrders(Connection con, Map<String, ClientOrderView> orderMap) throws SQLException {
        StringBuilder placeholders = new StringBuilder();
        int count = orderMap.size();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
        }
        String sql = "SELECT tc.id_transactions, tc.id_products, tc.quantity, tc.unit_price_at_time, "
                + "p.id AS matched_product_id, p.name AS product_name, p.is_available "
                + "FROM transactions_contents tc "
                + "LEFT JOIN products p ON p.id = tc.id_products "
                + "WHERE tc.id_transactions IN (" + placeholders + ") "
                + "ORDER BY tc.id_transactions ASC, tc.id_products ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            for (String txId : orderMap.keySet()) {
                ps.setString(idx++, txId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String txId = rs.getString("id_transactions");
                    ClientOrderView order = orderMap.get(txId);
                    if (order == null) {
                        continue;
                    }
                    AdminTransactionItemView item = new AdminTransactionItemView();
                    item.setIdTransactions(txId);
                    item.setIdProducts(rs.getString("id_products"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPriceAtTime(rs.getInt("unit_price_at_time"));
                    String matchedId = rs.getString("matched_product_id");
                    item.setProductExists(matchedId != null);
                    item.setProductName(rs.getString("product_name"));
                    item.setProductAvailable(matchedId != null && rs.getInt("is_available") == 1);
                    order.getItems().add(item);
                }
            }
        }
    }

    private String insertTransactionWithRetry(Connection con, String userId, Date createdAt,
                                              String address, int totalAmount) throws SQLException {
        String insertSql = "INSERT INTO transactions (id, id_user, created_at, address, total_amount) "
                + "VALUES (?, ?, ?, ?, ?)";
        for (int attempt = 0; attempt < MAX_INSERT_ATTEMPTS; attempt++) {
            String candidateId = attempt < 2 ? generateNextId(con) : generateFallbackId();
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setString(1, candidateId);
                ps.setString(2, userId);
                ps.setDate(3, createdAt);
                ps.setString(4, address);
                ps.setInt(5, totalAmount);
                ps.executeUpdate();
                return candidateId;
            } catch (SQLException e) {
                if (isDuplicateKey(e) && attempt < MAX_INSERT_ATTEMPTS - 1) {
                    continue;
                }
                throw e;
            }
        }
        throw new SQLException("Không thể sinh mã đơn hàng duy nhất.");
    }

    private String generateNextId(Connection con) throws SQLException {
        String sql = "SELECT id FROM transactions WHERE id LIKE 'T%'";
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
                    }
                }
            }
        }
        return String.format("T%03d", maxNumber + 1L);
    }

    private String generateFallbackId() {
        StringBuilder sb = new StringBuilder(8);
        sb.append('T');
        for (int i = 0; i < 6; i++) {
            sb.append(FALLBACK_CHARS.charAt(RANDOM.nextInt(FALLBACK_CHARS.length())));
        }
        return sb.toString();
    }

    private boolean isDuplicateKey(SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            return true;
        }
        String sqlState = e.getSQLState();
        return "23000".equals(sqlState) || e.getErrorCode() == 1062;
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
