package Model.BEAN;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Một điểm dữ liệu doanh thu theo ngày dùng để vẽ biểu đồ SVG trên trang Tổng quan.
 */
public class AdminDailyRevenuePoint implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate date;
    private int orderCount;
    private long revenue;
    private String shortDateLabel;
    private String fullDateLabel;
    private boolean showAxisLabel;
    private String pointX;
    private String pointY;
    private String slotX;
    private String slotWidth;
    private String tooltipText;

    public AdminDailyRevenuePoint() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    public long getRevenue() {
        return revenue;
    }

    public void setRevenue(long revenue) {
        this.revenue = revenue;
    }

    public String getShortDateLabel() {
        return shortDateLabel;
    }

    public void setShortDateLabel(String shortDateLabel) {
        this.shortDateLabel = shortDateLabel;
    }

    public String getFullDateLabel() {
        return fullDateLabel;
    }

    public void setFullDateLabel(String fullDateLabel) {
        this.fullDateLabel = fullDateLabel;
    }

    public boolean isShowAxisLabel() {
        return showAxisLabel;
    }

    public void setShowAxisLabel(boolean showAxisLabel) {
        this.showAxisLabel = showAxisLabel;
    }

    public String getPointX() {
        return pointX;
    }

    public void setPointX(String pointX) {
        this.pointX = pointX;
    }

    public String getPointY() {
        return pointY;
    }

    public void setPointY(String pointY) {
        this.pointY = pointY;
    }

    public String getSlotX() {
        return slotX;
    }

    public void setSlotX(String slotX) {
        this.slotX = slotX;
    }

    public String getSlotWidth() {
        return slotWidth;
    }

    public void setSlotWidth(String slotWidth) {
        this.slotWidth = slotWidth;
    }

    public String getTooltipText() {
        return tooltipText;
    }

    public void setTooltipText(String tooltipText) {
        this.tooltipText = tooltipText;
    }
}
