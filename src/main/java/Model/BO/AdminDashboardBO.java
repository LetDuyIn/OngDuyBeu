package Model.BO;

import Model.BEAN.AdminDailyRevenuePoint;
import Model.BEAN.AdminDashboardStats;
import Model.BEAN.AdminDashboardStats.ChartAxisTick;
import Model.BEAN.AdminRecentTransaction;
import Model.BEAN.AdminTopProduct;
import Model.DAO.AdminDashboardDAO;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Nghiệp vụ cho trang Tổng quan (/admin): chuẩn hóa kỳ 7/30 ngày, tính % biến động,
 * tạo chuỗi doanh thu liên tục kèm tọa độ SVG và tính % thanh ngang Top 5 món.
 */
public class AdminDashboardBO {

    public static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FULL_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final double SVG_LEFT_PAD = 58.0;
    private static final double SVG_RIGHT_PAD = 18.0;
    private static final double SVG_TOP_PAD = 16.0;
    private static final double SVG_BOTTOM_PAD = 188.0;
    private static final double SVG_PLOT_WIDTH = 760.0 - SVG_LEFT_PAD - SVG_RIGHT_PAD;
    private static final double SVG_PLOT_HEIGHT = SVG_BOTTOM_PAD - SVG_TOP_PAD;

    private final AdminDashboardDAO dashboardDAO = new AdminDashboardDAO();

    /**
     * Chỉ chấp nhận 7 hoặc 30 ngày; mọi giá trị khác đều đưa về mặc định 7 ngày.
     */
    public int normalizeRange(String rawRange) {
        if (rawRange != null && "30".equals(rawRange.trim())) {
            return 30;
        }
        return 7;
    }

    public AdminDashboardStats getStats() throws SQLException {
        return getStats(7);
    }

    /**
     * Lấy 6 KPI tổng hợp kèm số liệu so sánh kỳ hiện tại vs kỳ liền trước.
     */
    public AdminDashboardStats getStats(int rangeDays) throws SQLException {
        int safeRange = (rangeDays == 30) ? 30 : 7;
        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        LocalDate currentStart = today.minusDays(safeRange - 1L);
        LocalDate prevStart = currentStart.minusDays(safeRange);
        LocalDate prevEnd = currentStart.minusDays(1L);

        AdminDashboardStats stats = dashboardDAO.getStats(currentStart, today, prevStart, prevEnd);
        stats.setRangeDays(safeRange);
        stats.setPeriodStartLabel(currentStart.format(FULL_DATE_FMT));
        stats.setPeriodEndLabel(today.format(FULL_DATE_FMT));

        applyDelta(stats.getCurrentPeriodOrders(), stats.getPreviousPeriodOrders(), true, stats);
        applyDelta(stats.getCurrentPeriodRevenue(), stats.getPreviousPeriodRevenue(), false, stats);
        return stats;
    }

    /**
     * Điền đủ tất cả ngày trong kỳ [today - range + 1, today] và tính sẵn tọa độ SVG cho viewBox="0 0 760 220".
     */
    public List<AdminDailyRevenuePoint> buildDailyRevenueSeries(AdminDashboardStats stats, int rangeDays)
            throws SQLException {
        int safeRange = (rangeDays == 30) ? 30 : 7;
        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        LocalDate start = today.minusDays(safeRange - 1L);

        List<AdminDailyRevenuePoint> dbRows = dashboardDAO.getDailyRevenuePoints(start, today);
        Map<LocalDate, AdminDailyRevenuePoint> byDate = new HashMap<>();
        for (AdminDailyRevenuePoint row : dbRows) {
            byDate.put(row.getDate(), row);
        }

        List<AdminDailyRevenuePoint> series = new ArrayList<>(safeRange);
        long maxRevenue = 0L;
        for (int i = 0; i < safeRange; i++) {
            LocalDate day = start.plusDays(i);
            AdminDailyRevenuePoint existing = byDate.get(day);

            AdminDailyRevenuePoint point = new AdminDailyRevenuePoint();
            point.setDate(day);
            point.setOrderCount(existing != null ? existing.getOrderCount() : 0);
            point.setRevenue(existing != null ? existing.getRevenue() : 0L);
            if (point.getRevenue() > maxRevenue) {
                maxRevenue = point.getRevenue();
            }
            series.add(point);
        }

        long niceStep = computeNiceStep(maxRevenue);
        long niceMax = niceStep * 3L;

        // 4 đường lưới ngang từ trên xuống dưới (niceMax -> 0)
        List<ChartAxisTick> ticks = new ArrayList<>(4);
        for (int level = 3; level >= 0; level--) {
            long value = niceStep * level;
            double y = SVG_BOTTOM_PAD - (level / 3.0) * SVG_PLOT_HEIGHT;
            ticks.add(new ChartAxisTick(fmtCoord(y), formatCompactVnd(value)));
        }
        stats.setChartTicks(ticks);

        DecimalFormat moneyFmt = createVndFormat();
        double slotWidth = SVG_PLOT_WIDTH / safeRange;
        StringBuilder linePoints = new StringBuilder();
        StringBuilder areaPoints = new StringBuilder();

        String firstX = "";
        String lastX = "";
        String bottomY = fmtCoord(SVG_BOTTOM_PAD);

        for (int i = 0; i < series.size(); i++) {
            AdminDailyRevenuePoint point = series.get(i);
            double slotStart = SVG_LEFT_PAD + i * slotWidth;
            double cx = slotStart + slotWidth / 2.0;
            double cy = SVG_BOTTOM_PAD - (point.getRevenue() / (double) niceMax) * SVG_PLOT_HEIGHT;

            String xStr = fmtCoord(cx);
            String yStr = fmtCoord(cy);
            point.setPointX(xStr);
            point.setPointY(yStr);
            point.setSlotX(fmtCoord(slotStart));
            point.setSlotWidth(fmtCoord(slotWidth));

            String shortLabel = point.getDate().format(SHORT_DATE_FMT);
            String fullLabel = point.getDate().format(FULL_DATE_FMT);
            point.setShortDateLabel(shortLabel);
            point.setFullDateLabel(fullLabel);
            point.setShowAxisLabel(shouldShowAxisLabel(i, safeRange));
            point.setTooltipText(fullLabel + ": " + point.getOrderCount() + " đơn · "
                    + moneyFmt.format(point.getRevenue()) + " ₫");

            if (i == 0) {
                firstX = xStr;
                areaPoints.append(firstX).append(',').append(bottomY);
            } else {
                linePoints.append(' ');
            }
            linePoints.append(xStr).append(',').append(yStr);
            areaPoints.append(' ').append(xStr).append(',').append(yStr);
            lastX = xStr;
        }
        if (!series.isEmpty()) {
            areaPoints.append(' ').append(lastX).append(',').append(bottomY);
        }

        stats.setChartLinePoints(linePoints.toString());
        stats.setChartAreaPoints(areaPoints.toString());
        return series;
    }

    /**
     * Lấy Top N món bán chạy và tính độ rộng phần trăm cho biểu đồ thanh ngang.
     */
    public List<AdminTopProduct> getTopProducts(int limit) throws SQLException {
        List<AdminTopProduct> items = dashboardDAO.getTopProducts(limit);
        long maxQuantity = 0L;
        for (AdminTopProduct item : items) {
            if (item.getTotalQuantity() > maxQuantity) {
                maxQuantity = item.getTotalQuantity();
            }
        }
        for (AdminTopProduct item : items) {
            if (maxQuantity > 0L && item.getTotalQuantity() > 0L) {
                int pct = (int) Math.round((item.getTotalQuantity() * 100.0) / maxQuantity);
                item.setBarPercent(Math.max(4, Math.min(100, pct)));
            } else {
                item.setBarPercent(0);
            }
        }
        return items;
    }

    public List<AdminRecentTransaction> getRecentTransactions(int limit) throws SQLException {
        return dashboardDAO.getRecentTransactions(limit);
    }

    private void applyDelta(long current, long previous, boolean isOrders, AdminDashboardStats stats) {
        String label;
        String direction;
        if (previous <= 0L) {
            if (current > 0L) {
                label = "Mới";
                direction = "up";
            } else {
                label = "0%";
                direction = "flat";
            }
        } else if (current == previous) {
            label = "0%";
            direction = "flat";
        } else {
            double pct = (Math.abs(current - previous) * 100.0) / previous;
            long rounded = Math.round(pct);
            String pctText = (rounded == 0L) ? "<1%" : (rounded + "%");
            if (current > previous) {
                label = "\u25B2 " + pctText;
                direction = "up";
            } else {
                label = "\u25BC " + pctText;
                direction = "down";
            }
        }

        if (isOrders) {
            stats.setOrdersDeltaLabel(label);
            stats.setOrdersDeltaDirection(direction);
        } else {
            stats.setRevenueDeltaLabel(label);
            stats.setRevenueDeltaDirection(direction);
        }
    }

    private long computeNiceStep(long maxRevenue) {
        if (maxRevenue <= 0L) {
            return 100_000L;
        }
        double rawStep = maxRevenue / 3.0;
        double magnitude = Math.pow(10.0, Math.floor(Math.log10(rawStep)));
        double normalized = rawStep / magnitude;
        double multiplier;
        if (normalized <= 1.0) {
            multiplier = 1.0;
        } else if (normalized <= 1.5) {
            multiplier = 1.5;
        } else if (normalized <= 2.0) {
            multiplier = 2.0;
        } else if (normalized <= 2.5) {
            multiplier = 2.5;
        } else if (normalized <= 3.0) {
            multiplier = 3.0;
        } else if (normalized <= 5.0) {
            multiplier = 5.0;
        } else if (normalized <= 7.5) {
            multiplier = 7.5;
        } else {
            multiplier = 10.0;
        }
        return Math.max(1_000L, Math.round(multiplier * magnitude));
    }

    private String formatCompactVnd(long value) {
        if (value <= 0L) {
            return "0";
        }
        if (value >= 1_000_000_000L) {
            return formatUnit(value, 1_000_000_000L, "tỷ");
        }
        if (value >= 1_000_000L) {
            return formatUnit(value, 1_000_000L, "tr");
        }
        if (value >= 1_000L) {
            return formatUnit(value, 1_000L, "k");
        }
        return String.valueOf(value);
    }

    private String formatUnit(long value, long unit, String suffix) {
        long whole = value / unit;
        long tenth = (value % unit) / (unit / 10L);
        if (tenth == 0L) {
            return whole + suffix;
        }
        return whole + "," + tenth + suffix;
    }

    private boolean shouldShowAxisLabel(int index, int totalDays) {
        if (totalDays <= 7) {
            return true;
        }
        return index == 0 || index == totalDays - 1 || (index % 5 == 0 && (totalDays - 1 - index) >= 3);
    }

    private String fmtCoord(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    private DecimalFormat createVndFormat() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        return new DecimalFormat("#,##0", symbols);
    }
}
