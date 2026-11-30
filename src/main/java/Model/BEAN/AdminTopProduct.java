package Model.BEAN;

import java.io.Serializable;

/**
 * Thống kê một món ăn trong Top 5 món bán chạy trên trang Tổng quan.
 */
public class AdminTopProduct implements Serializable {

    private static final long serialVersionUID = 1L;

    private String productId;
    private String productName;
    private boolean productExists;
    private boolean available;
    private long totalQuantity;
    private long totalRevenue;
    private int barPercent;

    public AdminTopProduct() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public boolean isProductExists() {
        return productExists;
    }

    public void setProductExists(boolean productExists) {
        this.productExists = productExists;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public long getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(long totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getBarPercent() {
        return barPercent;
    }

    public void setBarPercent(int barPercent) {
        this.barPercent = barPercent;
    }

    /** Tên hiển thị an toàn ngay cả khi món không còn trong bảng products. */
    public String getDisplayName() {
        if (productExists && productName != null && !productName.trim().isEmpty()) {
            return productName.trim();
        }
        if (productId != null && !productId.trim().isEmpty()) {
            return "Món #" + productId.trim();
        }
        return "Món không xác định";
    }
}
