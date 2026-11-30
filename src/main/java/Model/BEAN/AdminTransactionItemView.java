package Model.BEAN;

import java.io.Serializable;

/**
 * Bean hiển thị từng dòng món trong chi tiết đơn hàng (kết hợp transactions_contents và products).
 * Đơn giá và thành tiền luôn tính theo unit_price_at_time tại thời điểm đặt, KHÔNG dùng products.price.
 */
public class AdminTransactionItemView implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idTransactions;
    private String idProducts;
    private String productName;
    private boolean productExists;
    private boolean productAvailable;
    private int quantity;
    private int unitPriceAtTime;

    public AdminTransactionItemView() {
    }

    /** Thành tiền dòng món (dùng long để tránh tràn số int khi số lượng lớn). */
    public long getLineTotal() {
        return (long) quantity * unitPriceAtTime;
    }

    public String getIdTransactions() {
        return idTransactions;
    }

    public void setIdTransactions(String idTransactions) {
        this.idTransactions = idTransactions;
    }

    public String getIdProducts() {
        return idProducts;
    }

    public void setIdProducts(String idProducts) {
        this.idProducts = idProducts;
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

    public boolean isProductAvailable() {
        return productAvailable;
    }

    public void setProductAvailable(boolean productAvailable) {
        this.productAvailable = productAvailable;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getUnitPriceAtTime() {
        return unitPriceAtTime;
    }

    public void setUnitPriceAtTime(int unitPriceAtTime) {
        this.unitPriceAtTime = unitPriceAtTime;
    }
}
