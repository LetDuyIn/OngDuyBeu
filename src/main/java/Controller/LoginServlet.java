package Controller;

import Model.BEAN.UserBean;
import Model.BO.AuthBO;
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
 * Xử lý đăng nhập (/login): kiểm tra tài khoản, khóa phiên cũ (chống session fixation)
 * và lưu UserBean vào session attribute "user" khớp với AdminFilter.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final String CLIENT_INDEX_VIEW = "/View/client/index.jsp";

    private final AuthBO authBO = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String next = safeNext(req.getParameter("next"));
        HttpSession session = req.getSession(false);
        Object attr = session == null ? null : session.getAttribute(AdminFilter.SESSION_USER);
        if (attr instanceof UserBean) {
            UserBean currentUser = (UserBean) attr;
            resp.sendRedirect(req.getContextPath() + resolveTarget(currentUser, next));
            return;
        }

        if ("1".equals(req.getParameter("locked"))) {
            req.setAttribute("loginError", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        if ("1".equals(req.getParameter("registered"))) {
            req.setAttribute("loginSuccess", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        }

        req.setAttribute("next", next);
        req.setAttribute("page", "login");
        req.setAttribute("pageTitle", "Đăng nhập");
        req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String next = safeNext(req.getParameter("next"));

        try {
            AuthBO.LoginResult result = authBO.login(username, password);
            if (!result.isSuccess()) {
                req.setAttribute("username", username == null ? "" : username.trim());
                req.setAttribute("next", next);
                req.setAttribute("loginError", result.getErrorMessage());
                req.setAttribute("page", "login");
                req.setAttribute("pageTitle", "Đăng nhập");
                req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
                return;
            }

            UserBean user = result.getUser();
            HttpSession old = req.getSession(false);
            Object guestCart = old == null ? null : old.getAttribute("cart");
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(AdminFilter.SESSION_USER, user);
            if (guestCart != null) {
                session.setAttribute("cart", guestCart);
            }

            resp.sendRedirect(req.getContextPath() + resolveTarget(user, next));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi đăng nhập khi truy vấn cơ sở dữ liệu", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private String resolveTarget(UserBean user, String next) {
        if (next != null) {
            if (user.isAdmin() || (!"/admin".equals(next) && !next.startsWith("/admin/") && !next.startsWith("/admin?"))) {
                return next;
            }
        }
        return "/home";
    }

    /** Chỉ chấp nhận đường dẫn nội bộ dạng "/..." để tránh open redirect và header injection. */
    static String safeNext(String next) {
        if (next == null || !next.startsWith("/") || next.startsWith("//")
                || next.contains("\\") || next.contains("\r") || next.contains("\n")) {
            return null;
        }
        return next;
    }
}
