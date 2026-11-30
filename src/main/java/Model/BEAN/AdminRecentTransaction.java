package Model.BEAN;

import java.io.Serializable;
import java.sql.Date;

/**
 * Dữ liệu tóm tắt một giao dịch gần đây hiển thị trên trang Tổng quan (/admin).
 * Tách riêng tên class để không trùng với view model của các phần khác.
 */
public class AdminRecentTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String userId;
    private Date createdAt;
    private int totalAmount;
    private String customerFullName;
    private String customerUsername;

    public AdminRecentTransaction() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCustomerFullName() {
        return customerFullName;
    }

    public void setCustomerFullName(String customerFullName) {
        this.customerFullName = customerFullName;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public void setCustomerUsername(String customerUsername) {
        this.customerUsername = customerUsername;
    }

    /** Tên hiển thị ưu tiên họ tên, sau đó tới username hoặc mã user. */
    public String getDisplayCustomerName() {
        if (customerFullName != null && !customerFullName.trim().isEmpty()) {
            return customerFullName.trim();
        }
        if (customerUsername != null && !customerUsername.trim().isEmpty()) {
            return customerUsername.trim();
        }
        if (userId != null && !userId.trim().isEmpty()) {
            return "Mã KH: " + userId.trim();
        }
        return "Khách vãng lai";
    }
}
