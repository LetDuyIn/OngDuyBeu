package Model.BEAN;

import java.io.Serializable;
import java.sql.Date;
import java.util.Collections;
import java.util.List;

/**
 * View bean cho lịch sử đơn hàng của khách hàng (/home?page=orders).
 */
public class ClientOrderView implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private Date createdAt;
    private String address;
    private int totalAmount;
    private List<AdminTransactionItemView> items = Collections.emptyList();

    public ClientOrderView() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }

    public List<AdminTransactionItemView> getItems() { return items; }
    public void setItems(List<AdminTransactionItemView> items) {
        this.items = items == null ? Collections.emptyList() : items;
    }
}
