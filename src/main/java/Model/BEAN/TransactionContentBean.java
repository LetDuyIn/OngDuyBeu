package Model.BEAN;

import java.io.Serializable;

/**
 * Bean khớp bảng transactions_contents (các món trong 1 đơn hàng).
 * unitPriceAtTime: giá món tại thời điểm đặt (KHÔNG dùng products.price để tính lại).
 */
public class TransactionContentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idTransactions;
    private String idProducts;
    private int quantity;
    private int unitPriceAtTime;

    public TransactionContentBean() {
    }

    public String getIdTransactions() { return idTransactions; }
    public void setIdTransactions(String idTransactions) { this.idTransactions = idTransactions; }

    public String getIdProducts() { return idProducts; }
    public void setIdProducts(String idProducts) { this.idProducts = idProducts; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getUnitPriceAtTime() { return unitPriceAtTime; }
    public void setUnitPriceAtTime(int unitPriceAtTime) { this.unitPriceAtTime = unitPriceAtTime; }
}
