package Controller;

import Model.BEAN.UserBean;
import Model.DAO.AdminAuthCheckDAO;
import Model.DAO.AdminSchemaSupport;
import Model.DAO.AppConfig;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Bảo vệ khu vực admin (khai báo trong web.xml cho /admin, /admin/*, /View/admin/*).
 * - Chưa đăng nhập   -> chuyển hướng sang /login (hoặc /dev-login khi bật dev login).
 * - Không phải admin -> HTTP 403 + trang lỗi 403.
 * - Là admin         -> kiểm tra lại trạng thái is_active trong DB ở mỗi request;
 *                       nếu tài khoản vừa bị khóa thì hủy session và đá về đăng nhập ngay lập tức.
 */
public class AdminFilter implements Filter {

    /** Tên attribute session chứa user đăng nhập (hợp đồng với nhóm) */
    public static final String SESSION_USER = "user";

    private static final Logger LOG = Logger.getLogger(AdminFilter.class.getName());

    private final AdminAuthCheckDAO authCheckDAO = new AdminAuthCheckDAO();

    @Override
    public void init(FilterConfig filterConfig) {
        // không cần cấu hình thêm
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Đặt header bảo mật cho mọi phản hồi thuộc khu vực admin (kể cả lỗi 401/403/500)
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");

        boolean isJsonRequest = isJsonEndpoint(req);
        HttpSession session = req.getSession(false);
        Object attr = session == null ? null : session.getAttribute(SESSION_USER);
        boolean dev = AppConfig.isDevLoginEnabled();

        // 1. Chưa đăng nhập
        if (!(attr instanceof UserBean)) {
            if (isJsonRequest) {
                writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "unauthenticated");
                return;
            }
            String loginPath = dev ? "/dev-login" : "/login";
            String target = req.getContextPath() + loginPath;
            if (dev && "GET".equalsIgnoreCase(req.getMethod())) {
                String next = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
                target += "?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8.name());
            }
            resp.sendRedirect(target);
            return;
        }

        // 2. Đã đăng nhập nhưng không phải admin
        UserBean user = (UserBean) attr;
        if (!user.isAdmin()) {
            if (isJsonRequest) {
                writeJsonError(resp, HttpServletResponse.SC_FORBIDDEN, "forbidden");
                return;
            }
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher(AdminBaseServlet.VIEW_ROOT + "error/403.jsp").forward(req, resp);
            return;
        }

        // 3. Kiểm tra lại trạng thái is_active / role từ DB để việc khóa tài khoản có hiệu lực ngay
        boolean hasUsersIsActive;
        try {
            AdminAuthCheckDAO.Status status = authCheckDAO.checkAdminStatus(user.getId());
            if (status == AdminAuthCheckDAO.Status.LOCKED) {
                session.invalidate();
                if (isJsonRequest) {
                    writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "locked");
                    return;
                }
                String loginPath = dev ? "/dev-login?locked=1" : "/login?locked=1";
                resp.sendRedirect(req.getContextPath() + loginPath);
                return;
            }
            if (status == AdminAuthCheckDAO.Status.NOT_ADMIN_OR_DELETED) {
                session.invalidate();
                if (isJsonRequest) {
                    writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "unauthenticated");
                    return;
                }
                String loginPath = dev ? "/dev-login" : "/login";
                resp.sendRedirect(req.getContextPath() + loginPath);
                return;
            }
            hasUsersIsActive = AdminSchemaSupport.hasUsersIsActiveColumn();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "AdminFilter lỗi kiểm tra trạng thái tài khoản", e);
            if (isJsonRequest) {
                writeJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "server_error");
                return;
            }
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.getRequestDispatcher(AdminBaseServlet.VIEW_ROOT + "error/500.jsp").forward(req, resp);
            return;
        }

        // 4. Là admin hoạt động: gắn csrfToken và cờ hỗ trợ migration
        req.setAttribute("csrfToken", AdminCsrfUtil.getToken(session));
        req.setAttribute("devLoginEnabled", dev);
        req.setAttribute("hasUsersIsActive", hasUsersIsActive);
        chain.doFilter(request, response);
    }

    private static boolean isJsonEndpoint(HttpServletRequest req) {
        if ("/admin/quick-search".equals(req.getServletPath())) {
            return true;
        }
        String accept = req.getHeader("Accept");
        return accept != null && accept.contains("application/json") && !accept.contains("text/html");
    }

    private static void writeJsonError(HttpServletResponse resp, int status, String code) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.getWriter().write("{\"items\":[],\"error\":\"" + code + "\"}");
    }

    @Override
    public void destroy() {
        // không có tài nguyên cần giải phóng
    }
}
