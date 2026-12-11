package Model.BO;

import Model.BEAN.UserBean;
import Model.DAO.ClientAccountDAO;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ kiểm tra dữ liệu khi khách hàng tự sửa thông tin, đổi mật khẩu hoặc xóa tài khoản.
 */
public class ClientAccountBO {

    private static final int MAX_FIELD_LEN = 50;
    private static final int MIN_PASSWORD_LEN = 6;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final ClientAccountDAO accountDAO = new ClientAccountDAO();

    public static final class ActionResult {
        private final boolean success;
        private final boolean notFound;
        private final UserBean draft;
        private final Map<String, String> errors;
        private final String errorMessage;

        private ActionResult(boolean success, boolean notFound, UserBean draft,
                             Map<String, String> errors, String errorMessage) {
            this.success = success;
            this.notFound = notFound;
            this.draft = draft;
            this.errors = errors == null ? Collections.emptyMap() : Collections.unmodifiableMap(errors);
            this.errorMessage = errorMessage;
        }

        public static ActionResult success(UserBean updated) {
            return new ActionResult(true, false, updated, null, null);
        }

        public static ActionResult invalid(UserBean draft, Map<String, String> errors) {
            return new ActionResult(false, false, draft, errors, null);
        }

        public static ActionResult error(String message) {
            return new ActionResult(false, false, null, null, message);
        }

        public static ActionResult notFound() {
            return new ActionResult(false, true, null, null, null);
        }

        public boolean isSuccess() { return success; }
        public boolean isNotFound() { return notFound; }
        public UserBean getDraft() { return draft; }
        public Map<String, String> getErrors() { return errors; }
        public String getErrorMessage() { return errorMessage; }
    }

    public UserBean loadAccount(String userId) throws SQLException {
        return accountDAO.findById(userId);
    }

    public int countTransactions(String userId) throws SQLException {
        return accountDAO.countTransactions(userId);
    }

    public ActionResult updateProfile(UserBean currentUser, String rawFullName, String rawEmail, String rawAddress)
            throws SQLException {
        String fullName = trimToEmpty(rawFullName);
        String email = trimToEmpty(rawEmail);
        String address = trimToEmpty(rawAddress);

        UserBean draft = new UserBean();
        draft.setId(currentUser.getId());
        draft.setUsername(currentUser.getUsername());
        draft.setRole(currentUser.getRole());
        draft.setActive(currentUser.isActive());
        draft.setFullName(fullName);
        draft.setEmail(email);
        draft.setAddress(address);

        Map<String, String> errors = new LinkedHashMap<>();

        if (fullName.isEmpty()) {
            errors.put("fullName", "Vui lòng nhập họ và tên.");
        } else if (fullName.length() > MAX_FIELD_LEN) {
            errors.put("fullName", "Họ và tên không được vượt quá 50 ký tự.");
        }

        if (email.isEmpty()) {
            errors.put("email", "Vui lòng nhập email.");
        } else if (email.length() > MAX_FIELD_LEN) {
            errors.put("email", "Email không được vượt quá 50 ký tự.");
        } else if (email.contains("..") || !EMAIL_PATTERN.matcher(email).matches()) {
            errors.put("email", "Email không đúng định dạng hợp lệ.");
        }

        if (address.isEmpty()) {
            errors.put("address", "Vui lòng nhập địa chỉ giao hàng.");
        } else if (address.length() > MAX_FIELD_LEN) {
            errors.put("address", "Địa chỉ không được vượt quá 50 ký tự.");
        }

        if (!errors.isEmpty()) {
            return ActionResult.invalid(draft, errors);
        }

        boolean updated = accountDAO.updateProfile(currentUser.getId(), fullName, email, address);
        if (!updated) {
            return ActionResult.notFound();
        }
        return ActionResult.success(draft);
    }

    public ActionResult changePassword(String userId, String currentPassword,
                                       String newPassword, String confirmPassword) throws SQLException {
        Map<String, String> errors = new LinkedHashMap<>();

        if (currentPassword == null || currentPassword.isEmpty()) {
            errors.put("currentPassword", "Vui lòng nhập mật khẩu hiện tại.");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            errors.put("newPassword", "Vui lòng nhập mật khẩu mới.");
        } else if (newPassword.length() < MIN_PASSWORD_LEN || newPassword.length() > MAX_FIELD_LEN) {
            errors.put("newPassword", "Mật khẩu mới phải từ 6 đến 50 ký tự.");
        }

        if (confirmPassword == null || confirmPassword.isEmpty()) {
            errors.put("confirmPassword", "Vui lòng nhập lại mật khẩu mới.");
        } else if (newPassword != null && !newPassword.equals(confirmPassword)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }

        if (!errors.isEmpty()) {
            return ActionResult.invalid(null, errors);
        }

        String encoded = AdminPasswordUtil.encode(newPassword);
        ClientAccountDAO.PasswordChangeOutcome outcome =
                accountDAO.changePassword(userId, currentPassword, encoded);

        switch (outcome) {
            case SUCCESS:
                return ActionResult.success(null);
            case WRONG_PASSWORD:
                errors.put("currentPassword", "Mật khẩu hiện tại không đúng.");
                return ActionResult.invalid(null, errors);
            case NOT_FOUND:
            default:
                return ActionResult.notFound();
        }
    }

    public ActionResult deleteOwnAccount(String userId, String currentPassword, String confirmUsername)
            throws SQLException {
        if (currentPassword == null || currentPassword.isEmpty()) {
            return ActionResult.error("Vui lòng nhập mật khẩu hiện tại để xác nhận xóa tài khoản.");
        }
        if (confirmUsername == null || confirmUsername.trim().isEmpty()) {
            return ActionResult.error("Vui lòng nhập lại tên đăng nhập để xác nhận xóa tài khoản.");
        }

        ClientAccountDAO.SelfDeleteOutcome outcome =
                accountDAO.deleteOwnAccount(userId, currentPassword, confirmUsername);

        switch (outcome.getCode()) {
            case DELETED:
                return ActionResult.success(null);
            case WRONG_PASSWORD:
                return ActionResult.error("Mật khẩu hiện tại không đúng.");
            case USERNAME_MISMATCH:
                return ActionResult.error("Tên đăng nhập xác nhận không khớp.");
            case HAS_TRANSACTIONS:
                return ActionResult.error("Tài khoản đã có " + outcome.getTransactionCount()
                        + " đơn hàng nên không thể xóa vĩnh viễn để bảo toàn lịch sử hóa đơn.");
            case LAST_ADMIN:
                return ActionResult.error("Không thể xóa tài khoản quản trị viên hoạt động cuối cùng của hệ thống.");
            case NOT_FOUND:
            default:
                return ActionResult.notFound();
        }
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
