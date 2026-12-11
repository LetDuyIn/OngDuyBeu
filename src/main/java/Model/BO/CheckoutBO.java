package Model.BO;

import Model.BEAN.CartBean;
import Model.BEAN.CartItem;
import Model.BEAN.ProductBean;
import Model.BEAN.UserBean;
import Model.DAO.ClientProductDAO;
import Model.DAO.ClientTransactionDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Nghiệp vụ kiểm tra giỏ hàng và thanh toán đơn hàng cho khách hàng.
 */
public class CheckoutBO {

    public static final int MAX_ADDRESS_LEN = 50;

    private final ClientProductDAO productDAO = new ClientProductDAO();
    private final ClientTransactionDAO transactionDAO = new ClientTransactionDAO();

    public static final class CheckoutResult {
        private final boolean success;
        private final String transactionId;
        private final int totalAmount;
        private final String addressError;
        private final String errorMessage;

        private CheckoutResult(boolean success, String transactionId, int totalAmount,
                               String addressError, String errorMessage) {
            this.success = success;
            this.transactionId = transactionId;
            this.totalAmount = totalAmount;
            this.addressError = addressError;
            this.errorMessage = errorMessage;
        }

        public static CheckoutResult success(String transactionId, int totalAmount) {
            return new CheckoutResult(true, transactionId, totalAmount, null, null);
        }

        public static CheckoutResult invalidAddress(String addressError) {
            return new CheckoutResult(false, null, 0, addressError, null);
        }

        public static CheckoutResult error(String errorMessage) {
            return new CheckoutResult(false, null, 0, null, errorMessage);
        }

        public boolean isSuccess() { return success; }
        public String getTransactionId() { return transactionId; }
        public int getTotalAmount() { return totalAmount; }
        public String getAddressError() { return addressError; }
        public String getErrorMessage() { return errorMessage; }
    }

    /**
     * Đồng bộ lại giá và trạng thái còn bán của từng món trong giỏ từ DB trước khi hiển thị trang thanh toán.
     * Trả về danh sách tên món đã bị ẩn/ngừng bán để thông báo cho người dùng.
     */
    public List<String> syncCartWithDatabase(CartBean cart) throws SQLException {
        List<String> removedNames = new ArrayList<>();
        if (cart == null || cart.isEmpty()) {
            return removedNames;
        }
        for (CartItem item : cart.getItems()) {
            ProductBean fresh = productDAO.findAvailableById(item.getProductId());
            if (fresh == null) {
                removedNames.add(item.getProductName());
                cart.removeItem(item.getProductId());
            } else {
                cart.refreshProduct(fresh);
            }
        }
        return removedNames;
    }

    /** Kiểm tra địa chỉ và thực hiện đặt hàng trong 1 transaction. */
    public CheckoutResult placeOrder(UserBean user, CartBean cart, String rawAddress) throws SQLException {
        if (user == null || user.getId() == null) {
            return CheckoutResult.error("Vui lòng đăng nhập để thanh toán.");
        }
        if (cart == null || cart.isEmpty()) {
            return CheckoutResult.error("Giỏ hàng của bạn đang trống.");
        }

        String address = rawAddress == null ? "" : rawAddress.trim();
        if (address.isEmpty()) {
            return CheckoutResult.invalidAddress("Vui lòng nhập địa chỉ giao hàng.");
        }
        if (address.length() > MAX_ADDRESS_LEN) {
            return CheckoutResult.invalidAddress("Địa chỉ giao hàng không được vượt quá " + MAX_ADDRESS_LEN + " ký tự.");
        }

        ClientTransactionDAO.CreateOrderOutcome outcome = transactionDAO.createOrder(
                user.getId(), address, new ArrayList<>(cart.getItems()));

        switch (outcome.getStatus()) {
            case SUCCESS:
                return CheckoutResult.success(outcome.getTransactionId(), outcome.getTotalAmount());
            case EMPTY_CART:
                return CheckoutResult.error("Giỏ hàng của bạn đang trống.");
            case UNAVAILABLE_PRODUCT:
                String name = outcome.getFailedProductName();
                return CheckoutResult.error("Món \"" + (name == null ? "" : name) + "\" hiện đã ngừng bán. Vui lòng cập nhật giỏ hàng.");
            case AMOUNT_OVERFLOW:
                return CheckoutResult.error("Tổng giá trị đơn hàng vượt quá giới hạn cho phép.");
            default:
                return CheckoutResult.error("Không thể tạo đơn hàng. Vui lòng thử lại.");
        }
    }
}
