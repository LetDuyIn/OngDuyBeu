package Controller;

import Model.BEAN.UserBean;
import Model.DAO.AdminDevLoginDAO;
import Model.DAO.AppConfig;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * ĐĂNG NHẬP GIẢ LẬP - CHỈ ĐỂ TEST PHẦN ADMIN khi chưa có chức năng đăng nhập thật.
 * TODO: XÓA khi tích hợp đăng nhập thật (xóa luôn AdminDevLoginDAO, DevLogoutServlet, View/dev).
 *
 * Bật bằng dev.login.enabled=true trong db.properties (mặc định false -> trả 404).
 * Từ chối tài khoản đã bị khóa (is_active = 0) đúng theo hợp đồng tích hợp đăng nhập.
 */
@WebServlet("/dev-login")
public class DevLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(DevLoginServlet.class.getName());

    private final AdminDevLoginDAO dao = new AdminDevLoginDAO();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Khi tắt dev login, trả 404 cho mọi phương thức (GET/POST/...) để không lộ URL tồn tại
        if (!AppConfig.isDevLoginEnabled()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String as = req.getParameter("as");
        String next = safeNext(req.getParameter("next"));
        if ("1".equals(req.getParameter("locked"))) {
            req.setAttribute("error", "Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên khác.");
        }
        if (as == null || !(as.equals("admin") || as.equals("user"))) {
            req.setAttribute("next", next);
            req.getRequestDispatcher("/View/dev/dev-login.jsp").forward(req, resp);
            return;
        }
        try {
            UserBean user = dao.findForDevLogin(as, req.getParameter("username"));
            if (user == null) {
                req.setAttribute("next", next);
                req.setAttribute("error", "Không tìm thấy tài khoản có role '" + as + "' trong database.");
                req.getRequestDispatcher("/View/dev/dev-login.jsp").forward(req, resp);
                return;
            }
            if (!user.isActive()) {
                req.setAttribute("next", next);
                req.setAttribute("error", "Tài khoản đã bị khóa (" + user.getUsername() + ").");
                req.getRequestDispatcher("/View/dev/dev-login.jsp").forward(req, resp);
                return;
            }
            // Đổi session mới để tránh tấn công cố định phiên (session fixation)
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(AdminFilter.SESSION_USER, user);
            String target = next != null ? next : (user.isAdmin() ? "/admin" : "/");
            resp.sendRedirect(req.getContextPath() + target);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Dev login lỗi truy vấn", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /** Chỉ chấp nhận đường dẫn nội bộ dạng "/..." để tránh open redirect và header injection. */
    private String safeNext(String next) {
        if (next == null || !next.startsWith("/") || next.startsWith("//")
                || next.contains("\\") || next.contains("\r") || next.contains("\n")) {
            return null;
        }
        return next;
    }
}
