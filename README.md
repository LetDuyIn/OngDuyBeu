# OngDuyBeu — Phân hệ Quản trị (Admin)

Website bán đồ ăn **"Ông Duy bếu"** — phân hệ Quản trị xây dựng theo kiến trúc **MVC thuần** (**Servlet + JSP + JSTL + JDBC**, không framework, không CDN), kết nối CSDL MariaDB/MySQL trên **XAMPP**.

---

## 1. Yêu cầu môi trường

- **JDK 17 trở lên** (đặt biến môi trường `JAVA_HOME` trỏ tới thư mục cài đặt JDK 17+ trên máy).
- **XAMPP** (MySQL/MariaDB cổng `3306`, mặc định user `root`, mật khẩu rỗng).
- **Không cần cài Maven hay Tomcat toàn cục:** dự án đã tích hợp Maven Wrapper (`mvnw` / `mvnw.cmd`) và plugin **Cargo** tự tải Apache Tomcat 9 (`javax.servlet` 3.1 / JSP 2.3 / JSTL 1.2, tương thích Tomcat 8.5 của XAMPP).

---

## 2. Cơ sở dữ liệu

Dự án dùng CSDL `duybeudb` sẵn có của nhóm trên XAMPP (4 bảng `users`, `products`, `transactions`, `transactions_contents`; repo này không kèm file SQL). Cấu hình kết nối ở [`src/main/resources/db.properties`](src/main/resources/db.properties).

*(Ghi chú tương thích: nếu bảng `users` trong CSDL của nhóm chưa có cột `is_active`, hệ thống tự phát hiện qua `information_schema` để tạm ẩn chức năng Khóa/Mở khóa tài khoản; mọi trang và chức năng quản trị khác vẫn chạy bình thường.)*

---

## 3. Hướng dẫn chạy

### Bước 1: Khởi động MySQL trên XAMPP
Mở **XAMPP Control Panel** và bấm **Start** ở dòng **MySQL**.

### Bước 2: Biên dịch và khởi chạy server (1 lệnh)
Đảm bảo `JAVA_HOME` trỏ tới JDK 17 trở lên (trên Windows PowerShell nếu cần đặt tạm: `$env:JAVA_HOME = '<đường_dẫn_tới_JDK_17+>'`):

```powershell
.\mvnw.cmd clean package cargo:run
```

- **Đổi cổng chạy nếu cổng `8080` đang bận** (ví dụ sang `8081`):
  ```powershell
  .\mvnw.cmd clean package cargo:run '-Dserver.port=8081' '-Dserver.rmiPort=8206' '-Dserver.ajpPort=8010'
  ```
- **Dừng server:** nhấn `Ctrl + C`.
- *(Triển khai lên Tomcat 8.5/9 có sẵn: chạy `.\mvnw.cmd clean package` rồi chép `target/OngDuyBeu.war` vào `tomcat/webapps/`.)*

---

## 4. Các đường dẫn chính & Tài khoản test

- **URL gốc:** `http://localhost:8080/OngDuyBeu`
- **Khu vực Khách hàng & Xác thực:**
  - Trang chủ / Thực đơn: `/` hoặc `/home`
  - Đăng nhập: `/login`
  - Đăng ký khách hàng: `/register`
  - Đăng xuất: `/logout`
- **Các trang Admin:**
  - Tổng quan (KPI + biểu đồ doanh thu SVG 7/30 ngày + Top 5 món + 5 đơn gần nhất): `/admin`
  - Quản lý món ăn (lọc nhanh, thêm/sửa, công tắc ẩn/hiện kèm Hoàn tác, sửa nhanh): `/admin/products`
  - Quản lý khách hàng (số đơn, tổng chi tiêu, thêm/sửa/đổi mật khẩu/khóa/xóa an toàn): `/admin/customers` *(URL cũ `/admin/users` tự chuyển hướng `302` về đây)*
  - Quản lý quản trị viên (tạo/sửa/đổi mật khẩu/khóa/xóa an toàn): `/admin/admins`
  - Lịch sử, chi tiết hóa đơn & xuất CSV giao dịch (chỉ đọc): `/admin/transactions`
  - Thống kê món ăn đã bán: `/admin/statistics`

*(Nếu CSDL `duybeudb` của nhóm đang dùng bộ tài khoản mẫu chuẩn: admin `admin` / `admin123` (`U001`), `admin2` / `admin123` (`U002`); khách hàng `user1` / `123456` (`U003`), `user2` / `123456` (`U004`).)*

---

## 5. Cấu trúc thư mục (MVC)

```text
OngDuyBeu/
├─ src/main/
│  ├─ java/
│  │  ├─ Controller/        # Servlet, Filter (AdminFilter, CharacterEncodingFilter)
│  │  └─ Model/
│  │     ├─ BEAN/           # Entity & View beans
│  │     ├─ BO/             # Xử lý nghiệp vụ & kiểm tra dữ liệu
│  │     └─ DAO/            # Truy vấn JDBC PreparedStatement
│  ├─ resources/            # db.properties
│  └─ webapp/
│     ├─ View/              # Toàn bộ JSP (chặn truy cập trực tiếp admin/dev qua web.xml)
│     ├─ assets/            # CSS, JS, font tự host, icon SVG, ảnh món ăn
│     └─ WEB-INF/           # web.xml và JSP tag files (tags/admin/)
├─ pom.xml, mvnw, mvnw.cmd, .mvn/
└─ README.md, .gitignore, .gitattributes
```
