package Model.BEAN;

import java.io.Serializable;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Bean hiển thị thông tin giao dịch cho trang quản trị (kết hợp transactions và users).
 */
public class AdminTransactionView implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String idUser;
    private String userFullName;
    private String username;
    private boolean userExists;
    private Date createdAt;
    private String address;
    private int totalAmount;
    private List<AdminTransactionItemView> items = new ArrayList<>();

    public AdminTransactionView() {
    }

    /** Tổng thành tiền tính lại từ danh sách món trong đơn (theo unit_price_at_time). */
    public long getComputedTotal() {
        long sum = 0L;
        for (AdminTransactionItemView item : items) {
            if (item != null) {
                sum += item.getLineTotal();
            }
        }
        return sum;
    }

    /** Kiểm tra tổng các dòng món có khớp với total_amount lưu trên đơn hay không. */
    public boolean isTotalMatched() {
        return getComputedTotal() == (long) totalAmount;
    }

    /** Giá trị tuyệt đối phần chênh lệch giữa tổng các dòng món và total_amount trên đơn. */
    public long getAbsTotalDifference() {
        return Math.abs(getComputedTotal() - (long) totalAmount);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isUserExists() {
        return userExists;
    }

    public void setUserExists(boolean userExists) {
        this.userExists = userExists;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<AdminTransactionItemView> getItems() {
        return items;
    }

    public void setItems(List<AdminTransactionItemView> items) {
        this.items = items == null ? new ArrayList<>() : items;
    }
}
