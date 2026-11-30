package Model.BEAN;

import java.io.Serializable;
import java.util.Locale;

/**
 * Bean khớp bảng users (kèm cờ active ứng với cột migration is_active, mặc định true).
 * Lưu ý: phần admin KHÔNG BAO GIỜ đọc/hiển thị cột password (field này để các bạn làm đăng nhập dùng).
 * Sau khi đăng nhập, session phải có attribute "user" kiểu UserBean (nhớ setPassword(null)).
 */
public class UserBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String address;
    private String role;
    private boolean active = true;

    public UserBean() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** true nếu role là "admin" (không phân biệt hoa thường). Dùng trong EL: ${user.admin} */
    public boolean isAdmin() {
        return role != null && "admin".equalsIgnoreCase(role.trim());
    }

    /** Trả về 1-2 chữ cái đầu từ họ tên (hoặc username) để hiển thị avatar gọn trên giao diện v2. */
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
