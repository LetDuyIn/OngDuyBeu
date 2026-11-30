package Model.BO;

import Model.BEAN.AdminTransactionView;
import Model.BEAN.PageResult;
import Model.BEAN.UserBean;
import Model.DAO.AdminTransactionDAO;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ tra cứu lịch sử và chi tiết giao dịch cho trang quản trị (chỉ đọc).
 */
public class AdminTransactionBO {

    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    public static final int MAX_EXPORT_ROWS = 5000;

    private final AdminTransactionDAO dao = new AdminTransactionDAO();

    /** Kết quả xử lý xuất CSV giao dịch (gồm nội dung CSV an toàn hoặc lỗi validate ngày). */
    public static class ExportResult {
        private final String csvContent;
        private final String errorMessage;

        public ExportResult(String csvContent, String errorMessage) {
            this.csvContent = csvContent;
            this.errorMessage = errorMessage;
        }

        public String getCsvContent() { return csvContent; }
        public String getErrorMessage() { return errorMessage; }
    }

    private static final class DateRangeValidation {
        private final Date fromSql;
        private final Date toSql;
        private final String errorMessage;
        private final boolean fromInvalid;
        private final boolean toInvalid;

        private DateRangeValidation(Date fromSql, Date toSql, String errorMessage,
                                    boolean fromInvalid, boolean toInvalid) {
            this.fromSql = fromSql;
            this.toSql = toSql;
            this.errorMessage = errorMessage;
            this.fromInvalid = fromInvalid;
            this.toInvalid = toInvalid;
        }
    }

    /** Kết quả xử lý danh sách giao dịch (bao gồm phân trang, lỗi validate lọc ngày và thông tin user đang lọc). */
    public static class TransactionListResult {

        private final PageResult<AdminTransactionView> pageResult;
        private final String errorMessage;
        private final boolean fromDateInvalid;
        private final boolean toDateInvalid;
        private final UserBean filterUser;

        public TransactionListResult(PageResult<AdminTransactionView> pageResult,
                                     String errorMessage,
                                     boolean fromDateInvalid,
                                     boolean toDateInvalid,
                                     UserBean filterUser) {
            this.pageResult = pageResult;
            this.errorMessage = errorMessage;
            this.fromDateInvalid = fromDateInvalid;
            this.toDateInvalid = toDateInvalid;
            this.filterUser = filterUser;
        }

        public PageResult<AdminTransactionView> getPageResult() {
            return pageResult;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public boolean isFromDateInvalid() {
            return fromDateInvalid;
        }

        public boolean isToDateInvalid() {
            return toDateInvalid;
        }

        public UserBean getFilterUser() {
            return filterUser;
        }
    }

    /**
     * Validate bộ lọc ngày và lấy danh sách giao dịch phân trang (10 dòng/trang).
     */
    public TransactionListResult getTransactionList(String rawKeyword, String rawFromDate, String rawToDate,
                                                      String rawUserId, String rawPage) throws SQLException {
        String keyword = trimToNull(rawKeyword);
        String fromStr = trimToNull(rawFromDate);
        String toStr = trimToNull(rawToDate);
        String userId = trimToNull(rawUserId);

        UserBean filterUser = userId != null ? dao.findUserSummary(userId) : null;
        DateRangeValidation range = validateDateRange(fromStr, toStr);

        if (range.errorMessage != null) {
            // Giữ nguyên dữ liệu người dùng nhập trên giao diện, không chạy truy vấn với khoảng ngày sai
            PageResult<AdminTransactionView> empty = new PageResult<>(1, PageResult.DEFAULT_PAGE_SIZE, 0);
            return new TransactionListResult(empty, range.errorMessage, range.fromInvalid, range.toInvalid, filterUser);
        }

        int totalItems = dao.count(keyword, range.fromSql, range.toSql, userId);
        int requestedPage = PageResult.parsePage(rawPage);
        PageResult<AdminTransactionView> pageResult =
                new PageResult<>(requestedPage, PageResult.DEFAULT_PAGE_SIZE, totalItems);
        if (totalItems > 0) {
            List<AdminTransactionView> items = dao.findPage(
                    keyword, range.fromSql, range.toSql, userId, pageResult.getOffset(), pageResult.getPageSize());
            pageResult.setItems(items);
        }

        return new TransactionListResult(pageResult, null, false, false, filterUser);
    }

    /** Xuất danh sách giao dịch (tối đa 5000 dòng, chỉ đọc, chống CSV Injection). */
    public ExportResult getTransactionsForExport(String rawKeyword, String rawFromDate, String rawToDate,
                                                 String rawUserId) throws SQLException {
        String keyword = trimToNull(rawKeyword);
        String fromStr = trimToNull(rawFromDate);
        String toStr = trimToNull(rawToDate);
        String userId = trimToNull(rawUserId);

        DateRangeValidation range = validateDateRange(fromStr, toStr);
        if (range.errorMessage != null) {
            return new ExportResult(null, range.errorMessage);
        }

        List<AdminTransactionView> rows = dao.findAllForExport(
                keyword, range.fromSql, range.toSql, userId, MAX_EXPORT_ROWS);
        return new ExportResult(buildCsvContent(rows), null);
    }

    /**
     * Chuẩn hóa 1 ô CSV theo RFC 4180 và chống CSV Injection (Formula Injection).
     * Thêm dấu nháy đơn ' ở đầu nếu giá trị bắt đầu bằng =, +, -, @, \t, \r, \n
     * hoặc có ký tự không phải khoảng trắng đầu tiên thuộc nhóm kích hoạt công thức (=, +, -, @).
     */
    public static String csvCell(String raw) {
        String value = raw == null ? "" : raw;
        if (!value.isEmpty()) {
            char first = value.charAt(0);
            String trimmed = value.trim();
            char firstNonWs = trimmed.isEmpty() ? '\0' : trimmed.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@'
                    || first == '\t' || first == '\r' || first == '\n'
                    || firstNonWs == '=' || firstNonWs == '+'
                    || firstNonWs == '-' || firstNonWs == '@') {
                value = "'" + value;
            }
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private String buildCsvContent(List<AdminTransactionView> rows) {
        StringBuilder sb = new StringBuilder(1024);
        sb.append(csvCell("Mã đơn")).append(',')
          .append(csvCell("Mã người dùng")).append(',')
          .append(csvCell("Họ tên")).append(',')
          .append(csvCell("Username")).append(',')
          .append(csvCell("Ngày đặt")).append(',')
          .append(csvCell("Địa chỉ giao")).append(',')
          .append(csvCell("Tổng tiền (VND)")).append(',')
          .append(csvCell("Trạng thái tài khoản")).append("\r\n");

        for (AdminTransactionView tx : rows) {
            String fullName = tx.isUserExists() ? nullToEmpty(tx.getUserFullName()) : "";
            String username = tx.isUserExists() ? nullToEmpty(tx.getUsername()) : "";
            String createdAt = tx.getCreatedAt() != null ? tx.getCreatedAt().toString() : "";
            String accountStatus = tx.isUserExists() ? "Tồn tại" : "Tài khoản không còn tồn tại";

            sb.append(csvCell(tx.getId())).append(',')
              .append(csvCell(tx.getIdUser())).append(',')
              .append(csvCell(fullName)).append(',')
              .append(csvCell(username)).append(',')
              .append(csvCell(createdAt)).append(',')
              .append(csvCell(tx.getAddress())).append(',')
              .append(csvCell(String.valueOf(tx.getTotalAmount()))).append(',')
              .append(csvCell(accountStatus)).append("\r\n");
        }
        return sb.toString();
    }

    private DateRangeValidation validateDateRange(String fromStr, String toStr) {
        LocalDate fromLocal = null;
        LocalDate toLocal = null;
        boolean fromInvalid = false;
        boolean toInvalid = false;

        if (fromStr != null) {
            fromLocal = parseStrictDate(fromStr);
            if (fromLocal == null) {
                fromInvalid = true;
            }
        }
        if (toStr != null) {
            toLocal = parseStrictDate(toStr);
            if (toLocal == null) {
                toInvalid = true;
            }
        }

        String errorMessage = null;
        if (fromInvalid && toInvalid) {
            errorMessage = "Ngày bắt đầu và ngày kết thúc không đúng định dạng (yyyy-MM-dd) hoặc không hợp lệ.";
        } else if (fromInvalid) {
            errorMessage = "Ngày bắt đầu không đúng định dạng (yyyy-MM-dd) hoặc không hợp lệ.";
        } else if (toInvalid) {
            errorMessage = "Ngày kết thúc không đúng định dạng (yyyy-MM-dd) hoặc không hợp lệ.";
        } else if (fromLocal != null && toLocal != null && fromLocal.isAfter(toLocal)) {
            fromInvalid = true;
            toInvalid = true;
            errorMessage = "Ngày bắt đầu không được lớn hơn ngày kết thúc.";
        }

        if (errorMessage != null) {
            return new DateRangeValidation(null, null, errorMessage, fromInvalid, toInvalid);
        }

        Date fromSql = fromLocal != null ? Date.valueOf(fromLocal) : null;
        Date toSql = toLocal != null ? Date.valueOf(toLocal) : null;
        return new DateRangeValidation(fromSql, toSql, null, false, false);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    /** Lấy chi tiết một đơn hàng theo mã; trả về null nếu mã rỗng hoặc không tồn tại. */
    public AdminTransactionView getTransactionDetail(String rawId) throws SQLException {
        String id = trimToNull(rawId);
        if (id == null) {
            return null;
        }
        return dao.findById(id);
    }

    private static LocalDate parseStrictDate(String value) {
        if (!DATE_PATTERN.matcher(value).matches()) {
            return null;
        }
        try {
            return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
