package Model.BEAN;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * Thống kê tổng hợp, so sánh kỳ trước và thông số biểu đồ SVG hiển thị trên trang Tổng quan (/admin).
 */
public class AdminDashboardStats implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Một mức chia ngang trên trục Y của biểu đồ doanh thu SVG.
     */
    public static class ChartAxisTick implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String axisY;
        private final String label;

        public ChartAxisTick(String axisY, String label) {
            this.axisY = axisY;
            this.label = label;
        }

        public String getAxisY() {
            return axisY;
        }

        public String getLabel() {
            return label;
        }
    }

    private int availableProducts;
    private int hiddenProducts;
    private int customerCount;
    private int adminCount;
    private int transactionCount;
    private long totalRevenue;

    private int rangeDays = 7;
    private int currentPeriodOrders;
    private int previousPeriodOrders;
    private long currentPeriodRevenue;
    private long previousPeriodRevenue;
    private String ordersDeltaLabel = "0%";
    private String ordersDeltaDirection = "flat";
    private String revenueDeltaLabel = "0%";
    private String revenueDeltaDirection = "flat";
    private String periodStartLabel = "";
    private String periodEndLabel = "";

    private String chartLinePoints = "";
    private String chartAreaPoints = "";
    private List<ChartAxisTick> chartTicks = Collections.emptyList();

    public AdminDashboardStats() {
    }

    public int getAvailableProducts() {
        return availableProducts;
    }

    public void setAvailableProducts(int availableProducts) {
        this.availableProducts = availableProducts;
    }

    public int getHiddenProducts() {
        return hiddenProducts;
    }

    public void setHiddenProducts(int hiddenProducts) {
        this.hiddenProducts = hiddenProducts;
    }

    public int getCustomerCount() {
        return customerCount;
    }

    public void setCustomerCount(int customerCount) {
        this.customerCount = customerCount;
    }

    public int getAdminCount() {
        return adminCount;
    }

    public void setAdminCount(int adminCount) {
        this.adminCount = adminCount;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(int transactionCount) {
        this.transactionCount = transactionCount;
    }

    public long getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(long totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getRangeDays() {
        return rangeDays;
    }

    public void setRangeDays(int rangeDays) {
        this.rangeDays = rangeDays;
    }

    public int getCurrentPeriodOrders() {
        return currentPeriodOrders;
    }

    public void setCurrentPeriodOrders(int currentPeriodOrders) {
        this.currentPeriodOrders = currentPeriodOrders;
    }

    public int getPreviousPeriodOrders() {
        return previousPeriodOrders;
    }

    public void setPreviousPeriodOrders(int previousPeriodOrders) {
        this.previousPeriodOrders = previousPeriodOrders;
    }

    public long getCurrentPeriodRevenue() {
        return currentPeriodRevenue;
    }

    public void setCurrentPeriodRevenue(long currentPeriodRevenue) {
        this.currentPeriodRevenue = currentPeriodRevenue;
    }

    public long getPreviousPeriodRevenue() {
        return previousPeriodRevenue;
    }

    public void setPreviousPeriodRevenue(long previousPeriodRevenue) {
        this.previousPeriodRevenue = previousPeriodRevenue;
    }

    public String getOrdersDeltaLabel() {
        return ordersDeltaLabel;
    }

    public void setOrdersDeltaLabel(String ordersDeltaLabel) {
        this.ordersDeltaLabel = ordersDeltaLabel;
    }

    public String getOrdersDeltaDirection() {
        return ordersDeltaDirection;
    }

    public void setOrdersDeltaDirection(String ordersDeltaDirection) {
        this.ordersDeltaDirection = ordersDeltaDirection;
    }

    public String getRevenueDeltaLabel() {
        return revenueDeltaLabel;
    }

    public void setRevenueDeltaLabel(String revenueDeltaLabel) {
        this.revenueDeltaLabel = revenueDeltaLabel;
    }

    public String getRevenueDeltaDirection() {
        return revenueDeltaDirection;
    }

    public void setRevenueDeltaDirection(String revenueDeltaDirection) {
        this.revenueDeltaDirection = revenueDeltaDirection;
    }

    public String getPeriodStartLabel() {
        return periodStartLabel;
    }

    public void setPeriodStartLabel(String periodStartLabel) {
        this.periodStartLabel = periodStartLabel;
    }

    public String getPeriodEndLabel() {
        return periodEndLabel;
    }

    public void setPeriodEndLabel(String periodEndLabel) {
        this.periodEndLabel = periodEndLabel;
    }

    public String getChartLinePoints() {
        return chartLinePoints;
    }

    public void setChartLinePoints(String chartLinePoints) {
        this.chartLinePoints = chartLinePoints;
    }

    public String getChartAreaPoints() {
        return chartAreaPoints;
    }

    public void setChartAreaPoints(String chartAreaPoints) {
        this.chartAreaPoints = chartAreaPoints;
    }

    public List<ChartAxisTick> getChartTicks() {
        return chartTicks;
    }

    public void setChartTicks(List<ChartAxisTick> chartTicks) {
        this.chartTicks = chartTicks != null ? chartTicks : Collections.emptyList();
    }

    public int getTotalProducts() {
        return availableProducts + hiddenProducts;
    }

    public int getTotalUsers() {
        return customerCount + adminCount;
    }
}
