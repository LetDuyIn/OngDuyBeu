package Controller;

import Model.BEAN.UserBean;
import Model.DAO.AdminAuthCheckDAO;
import Model.DAO.AdminSchemaSupport;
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








public class AdminFilter implements Filter {

    
    public static final String SESSION_USER = "user";

    private static final Logger LOG = Logger.getLogger(AdminFilter.class.getName());

    private final AdminAuthCheckDAO authCheckDAO = new AdminAuthCheckDAO();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");

        boolean isJsonRequest = isJsonEndpoint(req);
        HttpSession session = req.getSession(false);
        Object attr = session == null ? null : session.getAttribute(SESSION_USER);

        
        if (!(attr instanceof UserBean)) {
            if (isJsonRequest) {
                writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "unauthenticated");
                return;
            }
            String target = req.getContextPath() + "/login";
            if ("GET".equalsIgnoreCase(req.getMethod())) {
                String next = req.getServletPath()
                        + (req.getPathInfo() == null ? "" : req.getPathInfo())
                        + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
                target += "?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8.name());
            }
            resp.sendRedirect(target);
            return;
        }

        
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

        
        boolean hasUsersIsActive;
        try {
            AdminAuthCheckDAO.Status status = authCheckDAO.checkAdminStatus(user.getId());
            if (status == AdminAuthCheckDAO.Status.LOCKED) {
                session.invalidate();
                if (isJsonRequest) {
                    writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "locked");
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/login?locked=1");
                return;
            }
            if (status == AdminAuthCheckDAO.Status.NOT_ADMIN_OR_DELETED) {
                session.invalidate();
                if (isJsonRequest) {
                    writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "unauthenticated");
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/login");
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

        
        req.setAttribute("csrfToken", AdminCsrfUtil.getToken(session));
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
    }
}
