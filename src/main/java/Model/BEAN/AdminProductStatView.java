package Model.BEAN;

import java.io.Serializable;

/**
 * Bean hiển thị thống kê số lượng bán và doanh thu của từng món (/admin/statistics).
 * Doanh thu luôn tính theo unit_price_at_time trong transactions_contents.
 */
public class AdminProductStatView implements Serializable {

    private static final long serialVersionUID = 1L;

    private String productId;
    private String productName;
    private String categories;
    private boolean productExists;
    private boolean productAvailable;
    private long totalQuantity;
    private long totalRevenue;
    private int orderCount;
    private int quantityPercent;

    public AdminProductStatView() {
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategories() { return categories; }
    public void setCategories(String categories) { this.categories = categories; }

    public boolean isProductExists() { return productExists; }
    public void setProductExists(boolean productExists) { this.productExists = productExists; }

    public boolean isProductAvailable() { return productAvailable; }
    public void setProductAvailable(boolean productAvailable) { this.productAvailable = productAvailable; }

    public long getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(long totalQuantity) { this.totalQuantity = totalQuantity; }

    public long getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(long totalRevenue) { this.totalRevenue = totalRevenue; }

    public int getOrderCount() { return orderCount; }
    public void setOrderCount(int orderCount) { this.orderCount = orderCount; }

    /** Tỷ lệ % so với món bán nhiều nhất (0..100) để vẽ độ rộng cột CSS thuần */
    public int getQuantityPercent() { return quantityPercent; }
    public void setQuantityPercent(int quantityPercent) { this.quantityPercent = quantityPercent; }

    /** Tên hiển thị gọn trên biểu đồ (rơi về mã món nếu món không còn trong bảng products) */
    public String getDisplayName() {
        return (productExists && productName != null && !productName.trim().isEmpty())
                ? productName
                : productId;
    }
}
