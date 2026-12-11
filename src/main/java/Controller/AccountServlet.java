package Controller;

import Model.BEAN.UserBean;
import Model.BO.ClientAccountBO;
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
 * Quản lý thông tin tài khoản của chính người dùng đang đăng nhập (/account):
 * xem/sửa hồ sơ, đổi mật khẩu và xóa tài khoản.
 */
@WebServlet("/account")
public class AccountServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(AccountServlet.class.getName());
    private static final String CLIENT_INDEX_VIEW = "/View/client/index.jsp";

    private final ClientAccountBO accountBO = new ClientAccountBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        UserBean sessionUser = getSessionUser(session);
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?next=%2Faccount");
            return;
        }

        try {
            UserBean fresh = accountBO.loadAccount(sessionUser.getId());
            if (fresh == null) {
                session.invalidate();
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            syncSessionUser(sessionUser, fresh);
            consumeFlash(session, req);
            renderAccountPage(req, resp, session, fresh, fresh);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải thông tin tài khoản " + sessionUser.getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        UserBean sessionUser = getSessionUser(session);
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?next=%2Faccount");
            return;
        }

        if (!AdminCsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = req.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            UserBean fresh = accountBO.loadAccount(sessionUser.getId());
            if (fresh == null) {
                session.invalidate();
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            switch (action) {
                case "updateProfile": {
                    ClientAccountBO.ActionResult result = accountBO.updateProfile(
                            fresh,
                            req.getParameter("fullName"),
                            req.getParameter("email"),
                            req.getParameter("address"));
                    if (result.isNotFound()) {
                        session.invalidate();
                        resp.sendRedirect(req.getContextPath() + "/login");
                        return;
                    }
                    if (!result.isSuccess()) {
                        req.setAttribute("profileErrors", result.getErrors());
                        renderAccountPage(req, resp, session, fresh, result.getDraft());
                        return;
                    }
                    syncSessionUser(sessionUser, result.getDraft());
                    session.setAttribute(CartController.FLASH_SUCCESS, "Đã cập nhật thông tin tài khoản thành công.");
                    resp.sendRedirect(req.getContextPath() + "/account");
                    return;
                }
                case "changePassword": {
                    ClientAccountBO.ActionResult result = accountBO.changePassword(
                            fresh.getId(),
                            req.getParameter("currentPassword"),
                            req.getParameter("newPassword"),
                            req.getParameter("confirmPassword"));
                    if (result.isNotFound()) {
                        session.invalidate();
                        resp.sendRedirect(req.getContextPath() + "/login");
                        return;
                    }
                    if (!result.isSuccess()) {
                        req.setAttribute("passwordErrors", result.getErrors());
                        renderAccountPage(req, resp, session, fresh, fresh);
                        return;
                    }
                    session.setAttribute(CartController.FLASH_SUCCESS, "Đã đổi mật khẩu thành công.");
                    resp.sendRedirect(req.getContextPath() + "/account");
                    return;
                }
                case "deleteAccount": {
                    ClientAccountBO.ActionResult result = accountBO.deleteOwnAccount(
                            fresh.getId(),
                            req.getParameter("currentPassword"),
                            req.getParameter("confirmUsername"));
                    if (result.isNotFound()) {
                        session.invalidate();
                        resp.sendRedirect(req.getContextPath() + "/login");
                        return;
                    }
                    if (!result.isSuccess()) {
                        req.setAttribute("deleteError", result.getErrorMessage());
                        renderAccountPage(req, resp, session, fresh, fresh);
                        return;
                    }
                    session.invalidate();
                    resp.sendRedirect(req.getContextPath() + "/home?accountDeleted=1");
                    return;
                }
                default:
                    resp.sendRedirect(req.getContextPath() + "/account");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi xử lý tài khoản " + sessionUser.getId(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void renderAccountPage(HttpServletRequest req, HttpServletResponse resp,
                                   HttpSession session, UserBean fresh, UserBean profileDraft)
            throws SQLException, ServletException, IOException {
        int txCount = accountBO.countTransactions(fresh.getId());
        req.setAttribute("csrfToken", AdminCsrfUtil.getToken(session));
        req.setAttribute("accountUser", fresh);
        req.setAttribute("profileDraft", profileDraft);
        req.setAttribute("txCount", txCount);
        req.setAttribute("page", "account");
        req.setAttribute("pageTitle", "Tài khoản của tôi");
        req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req) {
        Object ok = session.getAttribute(CartController.FLASH_SUCCESS);
        if (ok != null) {
            req.setAttribute("flashSuccess", ok.toString());
            session.removeAttribute(CartController.FLASH_SUCCESS);
        }
        Object err = session.getAttribute(CartController.FLASH_ERROR);
        if (err != null) {
            req.setAttribute("flashError", err.toString());
            session.removeAttribute(CartController.FLASH_ERROR);
        }
    }

    private void syncSessionUser(UserBean sessionUser, UserBean updated) {
        sessionUser.setFullName(updated.getFullName());
        sessionUser.setEmail(updated.getEmail());
        sessionUser.setAddress(updated.getAddress());
        sessionUser.setRole(updated.getRole());
        sessionUser.setActive(updated.isActive());
    }

    private UserBean getSessionUser(HttpSession session) {
        Object attr = session == null ? null : session.getAttribute(AdminFilter.SESSION_USER);
        return (attr instanceof UserBean) ? (UserBean) attr : null;
    }
}
