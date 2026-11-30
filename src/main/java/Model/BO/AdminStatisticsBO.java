package Model.BO;

import Model.BEAN.AdminProductStatView;
import Model.DAO.AdminStatisticsDAO;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ thống kê món ăn đã bán (/admin/statistics): validate khoảng ngày và tính % vẽ biểu đồ.
 */
public class AdminStatisticsBO {

    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    private final AdminStatisticsDAO dao = new AdminStatisticsDAO();

    public static final class StatisticsResult {
        private final List<AdminProductStatView> items;
        private final long totalQuantity;
        private final long totalRevenue;
        private final String errorMessage;
        private final boolean fromDateInvalid;
        private final boolean toDateInvalid;

        public StatisticsResult(List<AdminProductStatView> items, long totalQuantity, long totalRevenue,
                                String errorMessage, boolean fromDateInvalid, boolean toDateInvalid) {
            this.items = items;
            this.totalQuantity = totalQuantity;
            this.totalRevenue = totalRevenue;
            this.errorMessage = errorMessage;
            this.fromDateInvalid = fromDateInvalid;
            this.toDateInvalid = toDateInvalid;
        }

        public List<AdminProductStatView> getItems() { return items; }
        public long getTotalQuantity() { return totalQuantity; }
        public long getTotalRevenue() { return totalRevenue; }
        public String getErrorMessage() { return errorMessage; }
        public boolean isFromDateInvalid() { return fromDateInvalid; }
        public boolean isToDateInvalid() { return toDateInvalid; }
    }

    public StatisticsResult getProductSalesStatistics(String rawFromDate, String rawToDate) throws SQLException {
        String fromStr = trimToNull(rawFromDate);
        String toStr = trimToNull(rawToDate);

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

        String error = null;
        if (fromInvalid && toInvalid) {
            error = "Ngày bắt đầu và ngày kết thúc không đúng định dạng (yyyy-MM-dd) hoặc không hợp lệ.";
        } else if (fromInvalid) {
            error = "Ngày bắt đầu không đúng định dạng (yyyy-MM-dd) hoặc không hợp lệ.";
        } else if (toInvalid) {
            error = "Ngày kết thúc không đúng định dạng (yyyy-MM-dd) hoặc không hợp lệ.";
        } else if (fromLocal != null && toLocal != null && fromLocal.isAfter(toLocal)) {
            fromInvalid = true;
            toInvalid = true;
            error = "Ngày bắt đầu không được lớn hơn ngày kết thúc.";
        }

        if (error != null) {
            return new StatisticsResult(Collections.emptyList(), 0L, 0L, error, fromInvalid, toInvalid);
        }

        Date fromSql = fromLocal != null ? Date.valueOf(fromLocal) : null;
        Date toSql = toLocal != null ? Date.valueOf(toLocal) : null;

        List<AdminProductStatView> items = dao.findProductSalesStats(fromSql, toSql);
        long maxQuantity = 0L;
        long totalQuantity = 0L;
        long totalRevenue = 0L;
        for (AdminProductStatView item : items) {
            if (item.getTotalQuantity() > maxQuantity) {
                maxQuantity = item.getTotalQuantity();
            }
            totalQuantity += item.getTotalQuantity();
            totalRevenue += item.getTotalRevenue();
        }
        // Tính % độ rộng thanh biểu đồ so với món bán chạy nhất
        for (AdminProductStatView item : items) {
            int pct = (maxQuantity > 0L && item.getTotalQuantity() > 0L)
                    ? (int) Math.max(4L, Math.round((item.getTotalQuantity() * 100.0) / maxQuantity))
                    : 0;
            item.setQuantityPercent(Math.min(100, pct));
        }

        return new StatisticsResult(items, totalQuantity, totalRevenue, null, false, false);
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
