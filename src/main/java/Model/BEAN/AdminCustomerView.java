package Model.BEAN;

import java.io.Serializable;
import java.util.Locale;

/**
 * Bean hiển thị mỗi dòng trên trang Quản lý Khách hàng (/admin/customers),
 * kết hợp thông tin tài khoản (không bao gồm mật khẩu) với số đơn và tổng chi tiêu.
 */
public class AdminCustomerView implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String username;
    private String fullName;
    private String email;
    private String address;
    private String role;
    private boolean active = true;
    private int orderCount;
    private long totalSpent;

    public AdminCustomerView() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    public long getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(long totalSpent) {
        this.totalSpent = totalSpent;
    }

    /** Trả về 1-2 chữ cái đầu từ họ tên (hoặc username) để vẽ avatar chữ cái đầu. */
    public String getInitials() {
        String source = (fullName != null && !fullName.trim().isEmpty())
                ? fullName.trim()
                : (username != null ? username.trim() : "");
        if (source.isEmpty()) {
            return "?";
        }
        String[] parts = source.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        String first = parts[0].substring(0, 1);
        String last = parts[parts.length - 1].substring(0, 1);
        return (first + last).toUpperCase(Locale.ROOT);
    }
}
