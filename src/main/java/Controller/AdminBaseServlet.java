package Controller;

import Model.BEAN.AdminFlashMessage;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Lớp cha cho mọi controller admin: gom các hàm dùng chung để controller con thật "mỏng".
 */
public abstract class AdminBaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(AdminBaseServlet.class.getName());

    /** Thư mục chứa JSP admin (chặn truy cập trực tiếp qua security-constraint trong web.xml) */
    public static final String VIEW_ROOT = "/View/admin/";
    /** Tên attribute session chứa thông báo flash */
    public static final String FLASH_KEY = "adminFlash";

    /** Hiển thị JSP, ví dụ render(req, resp, "products/list") -> /View/admin/products/list.jsp */
    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW_ROOT + view + ".jsp").forward(req, resp);
    }

    /** Chuyển hướng tới đường dẫn trong ứng dụng, ví dụ redirect(req, resp, "/admin/products") */
    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Lưu thông báo flash vào session (hiện 1 lần ở trang kế tiếp). type: success|error|warning|info */
    protected void flash(HttpServletRequest req, String type, String message) {
        req.getSession().setAttribute(FLASH_KEY, new AdminFlashMessage(type, message));
    }

    /** Lưu thông báo toast kèm nút Hoàn tác (gọi lại thao tác ngược qua POST + CSRF). */
    protected void flashWithUndo(HttpServletRequest req, String type, String message,
                                 String undoPath, Map<String, String> undoParams) {
        req.getSession().setAttribute(FLASH_KEY,
                new AdminFlashMessage(type, message, undoPath, "Hoàn tác", undoParams));
    }

    /**
     * Kiểm tra token CSRF. Sai thì trả 403 và hiện trang lỗi, controller phải return ngay khi nhận false.
     */
    protected boolean verifyCsrf(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (AdminCsrfUtil.isValid(req)) {
            return true;
        }
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("errorMessage",
                "Phiên làm việc không hợp lệ hoặc đã hết hạn. Vui lòng tải lại trang và thử lại.");
        req.getRequestDispatcher(VIEW_ROOT + "error/403.jsp").forward(req, resp);
        return false;
    }

    /** Hiện trang 404 thân thiện kèm thông báo tùy chọn. */
    protected void showNotFound(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("errorMessage", message);
        req.getRequestDispatcher(VIEW_ROOT + "error/404.jsp").forward(req, resp);
    }

    /** Lỗi hệ thống: ghi log đầy đủ, người dùng chỉ thấy trang 500 chung (không lộ stack trace). */
    protected void showError(HttpServletRequest req, HttpServletResponse resp, Exception e)
            throws ServletException, IOException {
        LOG.log(Level.SEVERE, "Lỗi hệ thống tại " + req.getRequestURI(), e);
        if (resp.isCommitted()) {
            return;
        }
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        req.getRequestDispatcher(VIEW_ROOT + "error/500.jsp").forward(req, resp);
    }
}
