package Model.BO;

import Model.BEAN.AdminCustomerView;
import Model.BEAN.PageResult;
import Model.BEAN.UserBean;
import Model.DAO.AdminSchemaSupport;
import Model.DAO.AdminUserDAO;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ quản lý tài khoản Khách hàng (/admin/customers) và Quản trị viên (/admin/admins).
 */
public class AdminUserBO {

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_USER = "user";

    public static final String STATUS_ALL = "all";
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_LOCKED = "locked";

    private static final int MAX_FIELD_LEN = 50;
    private static final int MIN_USERNAME_LEN = 3;
    private static final int MIN_PASSWORD_LEN = 6;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.]+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Logger LOG = Logger.getLogger(AdminUserBO.class.getName());

    private final AdminUserDAO userDAO = new AdminUserDAO();

    /** Kết quả tải trang danh sách kèm số đếm cho các chip lọc trạng thái. */
    public static final class ListResult<T> {
        private final PageResult<T> pageResult;
        private final AdminUserDAO.StatusCounts statusCounts;
        private final boolean hasUsersIsActive;
        private final String keyword;
        private final String status;
        private final int activeAdminCount;

        public ListResult(PageResult<T> pageResult, AdminUserDAO.StatusCounts statusCounts,
                          boolean hasUsersIsActive, String keyword, String status, int activeAdminCount) {
            this.pageResult = pageResult;
            this.statusCounts = statusCounts;
            this.hasUsersIsActive = hasUsersIsActive;
            this.keyword = keyword;
            this.status = status;
            this.activeAdminCount = activeAdminCount;
        }

        public PageResult<T> getPageResult() { return pageResult; }
        public AdminUserDAO.StatusCounts getStatusCounts() { return statusCounts; }
        public boolean isHasUsersIsActive() { return hasUsersIsActive; }
        public String getKeyword() { return keyword; }
        public String getStatus() { return status; }
        public int getActiveAdminCount() { return activeAdminCount; }
    }

    /** Kết quả tạo mới / cập nhật hồ sơ / đổi mật khẩu. */
    public static final class SaveResult {
        private final boolean success;
        private final boolean notFound;
        private final UserBean user;
        private final Map<String, String> errors;

        private SaveResult(boolean success, boolean notFound, UserBean user, Map<String, String> errors) {
            this.success = success;
            this.notFound = notFound;
            this.user = user;
            this.errors = errors == null ? Collections.emptyMap() : Collections.unmodifiableMap(errors);
        }

        public static SaveResult success(UserBean user) {
            return new SaveResult(true, false, user, null);
        }

        public static SaveResult invalid(UserBean user, Map<String, String> errors) {
            return new SaveResult(false, false, user, errors);
        }

        public static SaveResult notFound() {
            return new SaveResult(false, true, null, null);
        }

        public boolean isSuccess() { return success; }
        public boolean isNotFound() { return notFound; }
        public UserBean getUser() { return user; }
        public Map<String, String> getErrors() { return errors; }
    }

    /** Kết quả thao tác Khóa / Mở khóa. */
    public static final class ActionResult {
        private final boolean success;
        private final boolean notFound;
        private final UserBean user;
        private final String message;

        private ActionResult(boolean success, boolean notFound, UserBean user, String message) {
            this.success = success;
            this.notFound = notFound;
            this.user = user;
            this.message = message;
        }

        public static ActionResult success(UserBean user, String message) {
            return new ActionResult(true, false, user, message);
        }

        public static ActionResult error(UserBean user, String message) {
            return new ActionResult(false, false, user, message);
        }

        public static ActionResult notFound() {
            return new ActionResult(false, true, null, null);
        }

        public boolean isSuccess() { return success; }
        public boolean isNotFound() { return notFound; }
        public UserBean getUser() { return user; }
        public String getMessage() { return message; }
    }

    /** Thông tin hiển thị trang xác nhận xóa vĩnh viễn (delete-confirm.jsp). */
    public static final class DeleteInfo {
        private final UserBean user;
        private final int transactionCount;
        private final boolean self;
        private final boolean lastActiveAdmin;
        private final String blockReason;

        public DeleteInfo(UserBean user, int transactionCount, boolean self,
                          boolean lastActiveAdmin, String blockReason) {
            this.user = user;
            this.transactionCount = transactionCount;
            this.self = self;
            this.lastActiveAdmin = lastActiveAdmin;
            this.blockReason = blockReason;
        }

        public UserBean getUser() { return user; }
        public int getTransactionCount() { return transactionCount; }
        public boolean isSelf() { return self; }
        public boolean isLastActiveAdmin() { return lastActiveAdmin; }
        public String getBlockReason() { return blockReason; }
        public boolean isCanDelete() { return blockReason == null; }
    }

    /** Kết quả thực thi Xóa vĩnh viễn. */
    public static final class DeleteResult {
        private final boolean success;
        private final boolean notFound;
        private final boolean invalidConfirmation;
        private final UserBean user;
        private final String message;

        private DeleteResult(boolean success, boolean notFound, boolean invalidConfirmation,
                             UserBean user, String message) {
            this.success = success;
            this.notFound = notFound;
            this.invalidConfirmation = invalidConfirmation;
            this.user = user;
            this.message = message;
        }

        public static DeleteResult success(UserBean user) {
            return new DeleteResult(true, false, false, user, null);
        }

        public static DeleteResult notFound() {
            return new DeleteResult(false, true, false, null, null);
        }

        public static DeleteResult invalidConfirmation(UserBean user, String message) {
            return new DeleteResult(false, false, true, user, message);
        }

        public static DeleteResult rejected(UserBean user, String message) {
            return new DeleteResult(false, false, false, user, message);
        }

        public boolean isSuccess() { return success; }
        public boolean isNotFound() { return notFound; }
        public boolean isInvalidConfirmation() { return invalidConfirmation; }
        public UserBean getUser() { return user; }
        public String getMessage() { return message; }
    }

    /** Chuẩn hóa từ khóa tìm kiếm. */
    public String normalizeKeyword(String rawKeyword) {
        return rawKeyword == null ? "" : rawKeyword.trim();
    }

    /** Chuẩn hóa trạng thái lọc: all | active | locked (nếu chưa có cột is_active thì luôn trả all). */
    public String normalizeStatus(String rawStatus, boolean hasIsActive) {
        if (!hasIsActive || rawStatus == null) {
            return STATUS_ALL;
        }
        String normalized = rawStatus.trim().toLowerCase(Locale.ROOT);
        if (STATUS_ACTIVE.equals(normalized) || STATUS_LOCKED.equals(normalized)) {
            return normalized;
        }
        return STATUS_ALL;
    }

    /** Lấy danh sách Khách hàng phân trang (10 dòng/trang) kèm số đơn & tổng chi tiêu. */
    public ListResult<AdminCustomerView> listCustomers(String rawKeyword, String rawStatus, String rawPage)
            throws SQLException {
        boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn();
        String keyword = normalizeKeyword(rawKeyword);
        String status = normalizeStatus(rawStatus, hasIsActive);
        int requestedPage = PageResult.parsePage(rawPage);

        AdminUserDAO.StatusCounts counts = userDAO.countByStatus(ROLE_USER, keyword);
        int total = selectCountByStatus(counts, status);
        PageResult<AdminCustomerView> pageResult =
                new PageResult<>(requestedPage, PageResult.DEFAULT_PAGE_SIZE, total);
        if (total > 0) {
            pageResult.setItems(userDAO.findCustomerPage(
                    keyword, status, pageResult.getOffset(), pageResult.getPageSize()));
        }
        return new ListResult<>(pageResult, counts, hasIsActive, keyword, status, 0);
    }

    /** Lấy danh sách Quản trị viên phân trang (10 dòng/trang). */
    public ListResult<UserBean> listAdmins(String rawKeyword, String rawStatus, String rawPage)
            throws SQLException {
        boolean hasIsActive = AdminSchemaSupport.hasUsersIsActiveColumn();
        String keyword = normalizeKeyword(rawKeyword);
        String status = normalizeStatus(rawStatus, hasIsActive);
        int requestedPage = PageResult.parsePage(rawPage);

        AdminUserDAO.StatusCounts counts = userDAO.countByStatus(ROLE_ADMIN, keyword);
        int total = selectCountByStatus(counts, status);
        PageResult<UserBean> pageResult =
                new PageResult<>(requestedPage, PageResult.DEFAULT_PAGE_SIZE, total);
        if (total > 0) {
            pageResult.setItems(userDAO.findAdminPage(
                    keyword, status, pageResult.getOffset(), pageResult.getPageSize()));
        }
        int activeAdminCount = userDAO.countActiveAdmins();
        return new ListResult<>(pageResult, counts, hasIsActive, keyword, status, activeAdminCount);
    }

    /**
     * Tìm tài khoản theo ID và bắt buộc khớp đúng vai trò của route (customer -> user, admin -> admin).
     * Nếu không tồn tại hoặc khác vai trò thì trả về null để controller trả 404.
     */
    public UserBean getByIdForRole(String id, String expectedRole) throws SQLException {
        String trimmedId = trimToEmpty(id);
        if (trimmedId.isEmpty()) {
            return null;
        }
        UserBean user = userDAO.findById(trimmedId);
        if (user == null || !matchesRole(user, expectedRole)) {
            return null;
        }
        user.setPassword(null);
        return user;
    }

    /** Thêm mới tài khoản với vai trò cố định theo route (/admin/customers hoặc /admin/admins). */
    public SaveResult createUser(String fixedRole, String rawUsername, String rawPassword, String rawConfirmPassword,
                                 String rawFullName, String rawEmail, String rawAddress) throws SQLException {
        String role = ROLE_ADMIN.equals(fixedRole) ? ROLE_ADMIN : ROLE_USER;
        String username = trimToEmpty(rawUsername);
        String fullName = trimToEmpty(rawFullName);
        String email = trimToEmpty(rawEmail);
        String address = trimToEmpty(rawAddress);

        UserBean draft = new UserBean();
        draft.setUsername(username);
        draft.setFullName(fullName);
        draft.setEmail(email);
        draft.setAddress(address);
        draft.setRole(role);
        draft.setActive(true);
        draft.setPassword(null);

        Map<String, String> errors = new LinkedHashMap<>();

        // Validate username
        if (username.isEmpty()) {
            errors.put("username", "Vui lòng nhập tên đăng nhập.");
        } else if (username.length() < MIN_USERNAME_LEN || username.length() > MAX_FIELD_LEN) {
            errors.put("username", "Tên đăng nhập phải từ 3 đến 50 ký tự.");
        } else if (!USERNAME_PATTERN.matcher(username).matches()) {
            errors.put("username", "Tên đăng nhập chỉ được chứa chữ cái, chữ số, dấu gạch dưới (_) và dấu chấm (.).");
        } else if (userDAO.existsByUsername(username, null)) {
            errors.put("username", "Tên đăng nhập này đã tồn tại trong hệ thống.");
        }

        // Validate password & confirmPassword (không giữ lại mật khẩu ra draft khi lỗi)
        validatePasswordPair(rawPassword, rawConfirmPassword, "password", errors);

        // Validate hồ sơ
        validateProfileFields(role, fullName, email, address, errors);

        if (!errors.isEmpty()) {
            return SaveResult.invalid(draft, errors);
        }

        String encodedPassword = AdminPasswordUtil.encode(rawPassword);
        AdminUserDAO.InsertOutcome outcome = userDAO.insert(draft, encodedPassword);
        if (outcome == AdminUserDAO.InsertOutcome.DUPLICATE_USERNAME) {
            errors.put("username", "Tên đăng nhập này đã tồn tại trong hệ thống.");
            return SaveResult.invalid(draft, errors);
        }

        draft.setPassword(null);
        return SaveResult.success(draft);
    }

    /** Cập nhật hồ sơ (fullName, email, address); username chỉ đọc và không đổi role. */
    public SaveResult updateUser(String id, String fixedRole, String rawFullName, String rawEmail, String rawAddress)
            throws SQLException {
        String role = ROLE_ADMIN.equals(fixedRole) ? ROLE_ADMIN : ROLE_USER;
        UserBean existing = getByIdForRole(id, role);
        if (existing == null) {
            return SaveResult.notFound();
        }

        String fullName = trimToEmpty(rawFullName);
        String email = trimToEmpty(rawEmail);
        String address = trimToEmpty(rawAddress);

        UserBean updated = new UserBean();
        updated.setId(existing.getId());
        updated.setUsername(existing.getUsername());
        updated.setFullName(fullName);
        updated.setEmail(email);
        updated.setAddress(address);
        updated.setRole(existing.getRole());
        updated.setActive(existing.isActive());
        updated.setPassword(null);

        Map<String, String> errors = new LinkedHashMap<>();
        validateProfileFields(role, fullName, email, address, errors);
        if (!errors.isEmpty()) {
            return SaveResult.invalid(updated, errors);
        }

        boolean ok = userDAO.updateProfile(existing.getId(), role, fullName, email, address);
        if (!ok) {
            return SaveResult.notFound();
        }
        return SaveResult.success(updated);
    }

    /** Đổi mật khẩu tài khoản qua AdminPasswordUtil.encode(...). */
    public SaveResult changePassword(String id, String fixedRole, String rawNewPassword, String rawConfirmPassword)
            throws SQLException {
        String role = ROLE_ADMIN.equals(fixedRole) ? ROLE_ADMIN : ROLE_USER;
        UserBean existing = getByIdForRole(id, role);
        if (existing == null) {
            return SaveResult.notFound();
        }

        Map<String, String> errors = new LinkedHashMap<>();
        validatePasswordPair(rawNewPassword, rawConfirmPassword, "newPassword", errors);
        if (!errors.isEmpty()) {
            return SaveResult.invalid(existing, errors);
        }

        String encoded = AdminPasswordUtil.encode(rawNewPassword);
        boolean ok = userDAO.updatePassword(existing.getId(), role, encoded);
        if (!ok) {
            return SaveResult.notFound();
        }
        existing.setPassword(null);
        return SaveResult.success(existing);
    }

    /** Khóa tài khoản (is_active = 0): cấm tự khóa mình và cấm khóa quản trị viên hoạt động cuối cùng. */
    public ActionResult lockUser(String id, String fixedRole, UserBean currentAdmin) throws SQLException {
        return changeActiveStatus(id, fixedRole, false, currentAdmin);
    }

    /** Mở khóa tài khoản (is_active = 1). */
    public ActionResult unlockUser(String id, String fixedRole, UserBean currentAdmin) throws SQLException {
        return changeActiveStatus(id, fixedRole, true, currentAdmin);
    }

    private ActionResult changeActiveStatus(String id, String fixedRole, boolean targetActive, UserBean currentAdmin)
            throws SQLException {
        if (!AdminSchemaSupport.hasUsersIsActiveColumn()) {
            return ActionResult.error(null,
                    "Chưa chạy migration 001 (DataBase/migrations/001_users_is_active.sql) nên chức năng Khóa/Mở khóa chưa khả dụng.");
        }

        String role = ROLE_ADMIN.equals(fixedRole) ? ROLE_ADMIN : ROLE_USER;
        UserBean target = getByIdForRole(id, role);
        if (target == null) {
            return ActionResult.notFound();
        }

        String currentAdminId = currentAdmin == null ? null : currentAdmin.getId();
        if (!targetActive) {
            // Kiểm tra nghiệp vụ an toàn ở tầng BO trước khi vào transaction DAO
            if (currentAdminId != null && target.getId().equals(currentAdminId)) {
                return ActionResult.error(target, "Bạn không thể tự khóa tài khoản đang đăng nhập của chính mình.");
            }
            if (ROLE_ADMIN.equals(role) && target.isActive() && userDAO.countActiveAdmins() <= 1) {
                return ActionResult.error(target, "Không thể khóa quản trị viên hoạt động cuối cùng của hệ thống.");
            }
        }

        AdminUserDAO.StatusChangeOutcome outcome =
                userDAO.setActiveStatus(target.getId(), role, targetActive, currentAdminId);
        switch (outcome.getCode()) {
            case SUCCESS:
                return ActionResult.success(outcome.getUser(), null);
            case NOT_FOUND:
                return ActionResult.notFound();
            case SCHEMA_MISSING:
                return ActionResult.error(target,
                        "Chưa chạy migration 001 (DataBase/migrations/001_users_is_active.sql) nên chức năng Khóa/Mở khóa chưa khả dụng.");
            case SELF_FORBIDDEN:
                return ActionResult.error(target, "Bạn không thể tự khóa tài khoản đang đăng nhập của chính mình.");
            case LAST_ADMIN:
                return ActionResult.error(target, "Không thể khóa quản trị viên hoạt động cuối cùng của hệ thống.");
            default:
                return ActionResult.error(target, "Không thể cập nhật trạng thái tài khoản.");
        }
    }

    /** Tải thông tin phục vụ trang xác nhận xóa vĩnh viễn (delete-confirm.jsp). */
    public DeleteInfo getDeleteInfo(String id, String fixedRole, UserBean currentAdmin) throws SQLException {
        String role = ROLE_ADMIN.equals(fixedRole) ? ROLE_ADMIN : ROLE_USER;
        UserBean target = getByIdForRole(id, role);
        if (target == null) {
            return null;
        }

        int txCount = userDAO.countTransactionsByUserId(target.getId());
        boolean isSelf = currentAdmin != null && target.getId().equals(currentAdmin.getId());
        boolean isLastActiveAdmin = ROLE_ADMIN.equals(role) && target.isActive() && userDAO.countActiveAdmins() <= 1;

        String blockReason = null;
        if (isSelf) {
            blockReason = "Bạn không thể tự xóa tài khoản đang đăng nhập của chính mình.";
        } else if (txCount > 0) {
            blockReason = "Không thể xóa vĩnh viễn vì tài khoản đã có " + txCount
                    + " đơn hàng. Hãy dùng chức năng Khóa để giữ lại lịch sử giao dịch.";
        } else if (isLastActiveAdmin) {
            blockReason = "Không thể xóa quản trị viên hoạt động cuối cùng của hệ thống.";
        }

        return new DeleteInfo(target, txCount, isSelf, isLastActiveAdmin, blockReason);
    }

    /**
     * Thực thi Xóa vĩnh viễn trong 1 JDBC transaction và ghi audit log (không ghi mật khẩu/email/địa chỉ).
     */
    public DeleteResult deleteUserPermanently(String id, String fixedRole, String confirmUsername,
                                              UserBean currentAdmin) throws SQLException {
        String role = ROLE_ADMIN.equals(fixedRole) ? ROLE_ADMIN : ROLE_USER;
        UserBean target = getByIdForRole(id, role);
        if (target == null) {
            return DeleteResult.notFound();
        }

        String currentAdminId = currentAdmin == null ? null : currentAdmin.getId();
        if (currentAdminId != null && target.getId().equals(currentAdminId)) {
            return DeleteResult.rejected(target, "Bạn không thể tự xóa tài khoản đang đăng nhập của chính mình.");
        }

        String entered = trimToEmpty(confirmUsername);
        if (entered.isEmpty() || !target.getUsername().equals(entered)) {
            return DeleteResult.invalidConfirmation(target,
                    "Tên đăng nhập xác nhận không khớp. Vui lòng nhập chính xác \"" + target.getUsername() + "\".");
        }

        AdminUserDAO.HardDeleteOutcome outcome =
                userDAO.hardDeleteInTransaction(target.getId(), role, entered, currentAdminId);

        switch (outcome.getCode()) {
            case DELETED:
                UserBean deleted = outcome.getUser();
                String actorId = currentAdmin != null ? currentAdmin.getId() : "unknown";
                String actorUsername = currentAdmin != null ? currentAdmin.getUsername() : "unknown";
                // Ghi log kiểm toán thao tác xóa cứng (TUYỆT ĐỐI không ghi password/email/address)
                LOG.info(String.format(
                        "AUDIT HARD_DELETE_USER actorId=%s actorUsername=%s targetId=%s targetUsername=%s targetRole=%s at=%s",
                        actorId, actorUsername, deleted.getId(), deleted.getUsername(), role, Instant.now()));
                return DeleteResult.success(deleted);
            case NOT_FOUND:
                return DeleteResult.notFound();
            case SELF_FORBIDDEN:
                return DeleteResult.rejected(target, "Bạn không thể tự xóa tài khoản đang đăng nhập của chính mình.");
            case USERNAME_MISMATCH:
                return DeleteResult.invalidConfirmation(target,
                        "Tên đăng nhập xác nhận không khớp. Vui lòng nhập chính xác \"" + target.getUsername() + "\".");
            case HAS_TRANSACTIONS:
                return DeleteResult.rejected(target,
                        "Không thể xóa vĩnh viễn vì tài khoản đã có " + outcome.getTransactionCount()
                                + " đơn hàng. Hãy dùng chức năng Khóa để giữ lại lịch sử giao dịch.");
            case LAST_ADMIN:
                return DeleteResult.rejected(target,
                        "Không thể xóa quản trị viên hoạt động cuối cùng của hệ thống.");
            default:
                return DeleteResult.rejected(target, "Không thể xóa tài khoản.");
        }
    }

    private void validateProfileFields(String role, String fullName, String email, String address,
                                       Map<String, String> errors) {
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

        if (ROLE_USER.equals(role) && address.isEmpty()) {
            errors.put("address", "Vui lòng nhập địa chỉ khách hàng.");
        } else if (address.length() > MAX_FIELD_LEN) {
            errors.put("address", "Địa chỉ không được vượt quá 50 ký tự.");
        }
    }

    private void validatePasswordPair(String rawPassword, String rawConfirmPassword, String passwordFieldKey,
                                      Map<String, String> errors) {
        if (rawPassword == null || rawPassword.isEmpty() || rawPassword.trim().isEmpty()) {
            errors.put(passwordFieldKey, "Vui lòng nhập mật khẩu.");
        } else if (rawPassword.length() < MIN_PASSWORD_LEN || rawPassword.length() > MAX_FIELD_LEN) {
            errors.put(passwordFieldKey, "Mật khẩu phải từ 6 đến 50 ký tự.");
        }

        if (rawConfirmPassword == null || rawConfirmPassword.isEmpty()) {
            errors.put("confirmPassword", "Vui lòng nhập lại mật khẩu để xác nhận.");
        } else if (rawPassword != null && !rawPassword.equals(rawConfirmPassword)) {
            errors.put("confirmPassword", "Mật khẩu nhập lại không khớp.");
        }
    }

    private int selectCountByStatus(AdminUserDAO.StatusCounts counts, String status) {
        if (STATUS_ACTIVE.equals(status)) {
            return counts.getActive();
        }
        if (STATUS_LOCKED.equals(status)) {
            return counts.getLocked();
        }
        return counts.getTotal();
    }

    private boolean matchesRole(UserBean user, String expectedRole) {
        if (user == null || user.getRole() == null || expectedRole == null) {
            return false;
        }
        return expectedRole.equalsIgnoreCase(user.getRole().trim());
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
