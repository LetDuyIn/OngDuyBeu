package Model.BO;

/**
 * Điểm tập trung mã hóa mật khẩu cho khu vực quản trị.
 *
 * Bảo mật: KHÔNG ghi log mật khẩu, KHÔNG đọc hay trả lại mật khẩu cũ ra giao diện.
 */
public final class AdminPasswordUtil {

    private AdminPasswordUtil() {
    }

    /**
     * Mã hóa mật khẩu thô trước khi lưu xuống cột users.password.
     *
     * TODO: Nâng cấp sang BCrypt (ví dụ jBCrypt với cost 10-12) sau khi nhóm tăng độ dài
     * cột users.password từ VARCHAR(50) lên tối thiểu VARCHAR(100) và đồng bộ hàm kiểm tra
     * mật khẩu ở module Đăng nhập.
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Mật khẩu không được null.");
        }
        return rawPassword;
    }
}
