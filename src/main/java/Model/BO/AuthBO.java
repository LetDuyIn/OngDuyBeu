package Model.BO;

import Model.BEAN.UserBean;
import Model.DAO.AdminUserDAO;
import Model.DAO.AuthDAO;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ Đăng nhập và Đăng ký tài khoản khách hàng.
 */
public class AuthBO {

    private static final int MAX_FIELD_LEN = 50;
    private static final int MIN_USERNAME_LEN = 3;
    private static final int MIN_PASSWORD_LEN = 6;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.]+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final AuthDAO authDAO = new AuthDAO();

    public enum LoginStatus {
        SUCCESS,
        INVALID_INPUT,
        INVALID_CREDENTIALS,
        LOCKED
    }

    public static final class LoginResult {
        private final LoginStatus status;
        private final UserBean user;
        private final String errorMessage;

        private LoginResult(LoginStatus status, UserBean user, String errorMessage) {
            this.status = status;
            this.user = user;
            this.errorMessage = errorMessage;
        }

        public boolean isSuccess() { return status == LoginStatus.SUCCESS; }
        public LoginStatus getStatus() { return status; }
        public UserBean getUser() { return user; }
        public String getErrorMessage() { return errorMessage; }
    }

    public static final class RegisterResult {
        private final boolean success;
        private final UserBean user;
        private final Map<String, String> errors;

        private RegisterResult(boolean success, UserBean user, Map<String, String> errors) {
            this.success = success;
            this.user = user;
            this.errors = errors == null ? Collections.emptyMap() : Collections.unmodifiableMap(errors);
        }

        public boolean isSuccess() { return success; }
        public UserBean getUser() { return user; }
        public Map<String, String> getErrors() { return errors; }
    }

    /** Kiểm tra thông tin đăng nhập, trạng thái khóa (is_active) và xóa password trước khi trả về. */
    public LoginResult login(String rawUsername, String rawPassword) throws SQLException {
        String username = trimToEmpty(rawUsername);
        if (username.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return new LoginResult(LoginStatus.INVALID_INPUT, null,
                    "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }

        UserBean user = authDAO.findByUsernameForLogin(username);
        if (user == null || !AdminPasswordUtil.matches(rawPassword, user.getPassword())) {
            return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null,
                    "Tên đăng nhập hoặc mật khẩu không đúng.");
        }

        user.setPassword(null);
        if (!user.isActive()) {
            return new LoginResult(LoginStatus.LOCKED, null,
                    "Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }

        return new LoginResult(LoginStatus.SUCCESS, user, null);
    }

    /** Kiểm tra dữ liệu đăng ký và tạo tài khoản mới với role = "user". */
    public RegisterResult register(String rawUsername, String rawPassword, String rawConfirmPassword,
                                   String rawFullName, String rawEmail, String rawAddress) throws SQLException {
        String username = trimToEmpty(rawUsername);
        String fullName = trimToEmpty(rawFullName);
        String email = trimToEmpty(rawEmail);
        String address = trimToEmpty(rawAddress);

        UserBean draft = new UserBean();
        draft.setUsername(username);
        draft.setFullName(fullName);
        draft.setEmail(email);
        draft.setAddress(address);
        draft.setRole(AdminUserBO.ROLE_USER);
        draft.setActive(true);
        draft.setPassword(null);

        Map<String, String> errors = new LinkedHashMap<>();

        if (username.isEmpty()) {
            errors.put("username", "Vui lòng nhập tên đăng nhập.");
        } else if (username.length() < MIN_USERNAME_LEN || username.length() > MAX_FIELD_LEN) {
            errors.put("username", "Tên đăng nhập phải từ 3 đến 50 ký tự.");
        } else if (!USERNAME_PATTERN.matcher(username).matches()) {
            errors.put("username", "Tên đăng nhập chỉ được chứa chữ cái, chữ số, dấu gạch dưới (_) và dấu chấm (.).");
        } else if (authDAO.existsByUsername(username)) {
            errors.put("username", "Tên đăng nhập này đã tồn tại.");
        }

        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            errors.put("password", "Vui lòng nhập mật khẩu.");
        } else if (rawPassword.length() < MIN_PASSWORD_LEN || rawPassword.length() > MAX_FIELD_LEN) {
            errors.put("password", "Mật khẩu phải từ 6 đến 50 ký tự.");
        }

        if (rawConfirmPassword == null || rawConfirmPassword.isEmpty()) {
            errors.put("confirmPassword", "Vui lòng nhập lại mật khẩu.");
        } else if (rawPassword != null && !rawPassword.equals(rawConfirmPassword)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }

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
            return new RegisterResult(false, draft, errors);
        }

        String encodedPassword = AdminPasswordUtil.encode(rawPassword);
        AdminUserDAO.InsertOutcome outcome = authDAO.registerCustomer(draft, encodedPassword);
        if (outcome == AdminUserDAO.InsertOutcome.DUPLICATE_USERNAME) {
            errors.put("username", "Tên đăng nhập này đã tồn tại.");
            return new RegisterResult(false, draft, errors);
        }

        draft.setPassword(null);
        return new RegisterResult(true, draft, errors);
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
