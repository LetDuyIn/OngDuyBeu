package Controller;

import Model.BEAN.AdminCustomerView;
import Model.BEAN.UserBean;
import Model.BO.AdminUserBO;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Controller quản lý Tài khoản v2:
 * - /admin/customers : quản lý Khách hàng (cố định role = 'user')
 * - /admin/admins    : quản lý Quản trị viên (cố định role = 'admin')
 * - /admin/users     : đường dẫn cũ, chuyển hướng 302 sang /admin/customers (giữ tham số q nếu có)
 */
@WebServlet(urlPatterns = {"/admin/customers", "/admin/admins", "/admin/users"})
public class AdminUserController extends AdminBaseServlet {

    private static final long serialVersionUID = 1L;

    private static final String PATH_USERS_LEGACY = "/admin/users";
    private static final String PATH_CUSTOMERS = "/admin/customers";
    private static final String PATH_ADMINS = "/admin/admins";

    private final AdminUserBO userBO = new AdminUserBO();

    /** Ngữ cảnh cố định theo route để tách biệt hoàn toàn khách hàng và quản trị viên. */
    private static final class RouteContext {
        final String fixedRole;
        final String basePath;
        final String activeNav;
        final boolean adminRole;
        final String entityLabel;

        RouteContext(String fixedRole, String basePath, String activeNav, boolean adminRole, String entityLabel) {
            this.fixedRole = fixedRole;
            this.basePath = basePath;
            this.activeNav = activeNav;
            this.adminRole = adminRole;
            this.entityLabel = entityLabel;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (PATH_USERS_LEGACY.equals(req.getServletPath())) {
            redirectLegacyUsers(req, resp);
            return;
        }

        RouteContext route = resolveRoute(req);
        String action = trimToEmpty(req.getParameter("action"));
        try {
            switch (action) {
                case "create":
                    showCreateForm(req, resp, route);
                    break;
                case "edit":
                    showEditForm(req, resp, route);
                    break;
                case "password":
                    showPasswordForm(req, resp, route);
                    break;
                case "delete":
                    showDeleteConfirm(req, resp, route);
                    break;
                case "":
                case "list":
                default:
                    showList(req, resp, route);
                    break;
            }
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (PATH_USERS_LEGACY.equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Đường dẫn /admin/users chỉ hỗ trợ chuyển hướng. Vui lòng thao tác tại /admin/customers hoặc /admin/admins.");
            return;
        }

        // Bắt buộc kiểm tra CSRF trước mọi thao tác thay đổi dữ liệu
        if (!verifyCsrf(req, resp)) {
            return;
        }

        RouteContext route = resolveRoute(req);
        String action = trimToEmpty(req.getParameter("action"));
        try {
            switch (action) {
                case "create":
                    handleCreate(req, resp, route);
                    break;
                case "update":
                    handleUpdate(req, resp, route);
                    break;
                case "password":
                    handlePassword(req, resp, route);
                    break;
                case "lock":
                    handleLock(req, resp, route);
                    break;
                case "unlock":
                    handleUnlock(req, resp, route);
                    break;
                case "delete":
                    handleDelete(req, resp, route);
                    break;
                default:
                    flash(req, "error", "Thao tác không hợp lệ.");
                    redirect(req, resp, route.basePath);
                    break;
            }
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }

    private void redirectLegacyUsers(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = userBO.normalizeKeyword(req.getParameter("q"));
        String target = PATH_CUSTOMERS;
        if (!q.isEmpty()) {
            target += "?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8.name());
        }
        redirect(req, resp, target);
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String q = req.getParameter("q");
        String status = req.getParameter("status");
        String page = req.getParameter("page");

        if (route.adminRole) {
            AdminUserBO.ListResult<UserBean> result = userBO.listAdmins(q, status, page);
            UserBean currentAdmin = getCurrentAdmin(req);
            req.setAttribute("pageResult", result.getPageResult());
            req.setAttribute("statusCounts", result.getStatusCounts());
            req.setAttribute("hasUsersIsActive", result.isHasUsersIsActive());
            req.setAttribute("q", result.getKeyword());
            req.setAttribute("status", result.getStatus());
            req.setAttribute("activeAdminCount", result.getActiveAdminCount());
            req.setAttribute("currentAdminId", currentAdmin == null ? "" : currentAdmin.getId());
            render(req, resp, "users/admins");
        } else {
            AdminUserBO.ListResult<AdminCustomerView> result = userBO.listCustomers(q, status, page);
            req.setAttribute("pageResult", result.getPageResult());
            req.setAttribute("statusCounts", result.getStatusCounts());
            req.setAttribute("hasUsersIsActive", result.isHasUsersIsActive());
            req.setAttribute("q", result.getKeyword());
            req.setAttribute("status", result.getStatus());
            render(req, resp, "users/customers");
        }
    }

    private void showCreateForm(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws ServletException, IOException {
        UserBean user = new UserBean();
        user.setRole(route.fixedRole);
        user.setActive(true);

        applyRouteAttributes(req, route);
        req.setAttribute("mode", "create");
        req.setAttribute("userBean", user);
        render(req, resp, "users/form");
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        UserBean user = userBO.getByIdForRole(id, route.fixedRole);
        if (user == null) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }

        applyRouteAttributes(req, route);
        req.setAttribute("mode", "edit");
        req.setAttribute("userBean", user);
        render(req, resp, "users/form");
    }

    private void showPasswordForm(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        UserBean user = userBO.getByIdForRole(id, route.fixedRole);
        if (user == null) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }

        applyRouteAttributes(req, route);
        req.setAttribute("targetUser", user);
        render(req, resp, "users/password");
    }

    private void showDeleteConfirm(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        AdminUserBO.DeleteInfo info = userBO.getDeleteInfo(id, route.fixedRole, getCurrentAdmin(req));
        if (info == null) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }

        applyRouteAttributes(req, route);
        req.setAttribute("deleteInfo", info);
        req.setAttribute("enteredConfirmUsername", "");
        render(req, resp, "users/delete-confirm");
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String address = req.getParameter("address");

        AdminUserBO.SaveResult res = userBO.createUser(
                route.fixedRole, username, password, confirmPassword, fullName, email, address);
        if (!res.isSuccess()) {
            applyRouteAttributes(req, route);
            req.setAttribute("mode", "create");
            req.setAttribute("userBean", res.getUser());
            req.setAttribute("errors", res.getErrors());
            render(req, resp, "users/form");
            return;
        }

        UserBean saved = res.getUser();
        flash(req, "success",
                "Đã thêm " + route.entityLabel + " \"" + saved.getFullName() + "\" (mã " + saved.getId() + ").");
        redirect(req, resp, route.basePath);
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String address = req.getParameter("address");

        AdminUserBO.SaveResult res = userBO.updateUser(id, route.fixedRole, fullName, email, address);
        if (res.isNotFound()) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }
        if (!res.isSuccess()) {
            applyRouteAttributes(req, route);
            req.setAttribute("mode", "edit");
            req.setAttribute("userBean", res.getUser());
            req.setAttribute("errors", res.getErrors());
            render(req, resp, "users/form");
            return;
        }

        UserBean saved = res.getUser();
        // Đồng bộ tên hiển thị trên topbar nếu quản trị viên vừa tự cập nhật hồ sơ của mình
        UserBean currentAdmin = getCurrentAdmin(req);
        if (currentAdmin != null && saved.getId().equals(currentAdmin.getId())) {
            currentAdmin.setFullName(saved.getFullName());
            currentAdmin.setEmail(saved.getEmail());
            currentAdmin.setAddress(saved.getAddress());
            currentAdmin.setPassword(null);
        }

        flash(req, "success",
                "Đã cập nhật thông tin " + route.entityLabel + " \"" + saved.getFullName()
                        + "\" (" + saved.getId() + ").");
        redirect(req, resp, route.basePath);
    }

    private void handlePassword(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        AdminUserBO.SaveResult res = userBO.changePassword(id, route.fixedRole, newPassword, confirmPassword);
        if (res.isNotFound()) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }
        if (!res.isSuccess()) {
            applyRouteAttributes(req, route);
            req.setAttribute("targetUser", res.getUser());
            req.setAttribute("errors", res.getErrors());
            render(req, resp, "users/password");
            return;
        }

        UserBean saved = res.getUser();
        flash(req, "success",
                "Đã đổi mật khẩu cho tài khoản \"" + saved.getFullName() + "\" (@" + saved.getUsername() + ").");
        redirect(req, resp, route.basePath);
    }

    private void handleLock(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        AdminUserBO.ActionResult res = userBO.lockUser(id, route.fixedRole, getCurrentAdmin(req));
        if (res.isNotFound()) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }
        if (!res.isSuccess()) {
            flash(req, "error", res.getMessage());
            redirect(req, resp, route.basePath);
            return;
        }

        UserBean locked = res.getUser();
        Map<String, String> undoParams = new LinkedHashMap<>();
        undoParams.put("action", "unlock");
        undoParams.put("id", locked.getId());
        flashWithUndo(req, "success",
                "Đã khóa tài khoản \"" + locked.getFullName() + "\" (@" + locked.getUsername() + ").",
                route.basePath, undoParams);
        redirect(req, resp, route.basePath);
    }

    private void handleUnlock(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        AdminUserBO.ActionResult res = userBO.unlockUser(id, route.fixedRole, getCurrentAdmin(req));
        if (res.isNotFound()) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }
        if (!res.isSuccess()) {
            flash(req, "error", res.getMessage());
            redirect(req, resp, route.basePath);
            return;
        }

        UserBean unlocked = res.getUser();
        flash(req, "success",
                "Đã mở khóa tài khoản \"" + unlocked.getFullName() + "\" (@" + unlocked.getUsername() + ").");
        redirect(req, resp, route.basePath);
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp, RouteContext route)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        String confirmUsername = req.getParameter("confirmUsername");
        UserBean currentAdmin = getCurrentAdmin(req);

        AdminUserBO.DeleteResult res =
                userBO.deleteUserPermanently(id, route.fixedRole, confirmUsername, currentAdmin);
        if (res.isNotFound()) {
            showNotFound(req, resp, notFoundMessage(id, route));
            return;
        }
        if (res.isInvalidConfirmation()) {
            AdminUserBO.DeleteInfo info = userBO.getDeleteInfo(id, route.fixedRole, currentAdmin);
            if (info == null) {
                showNotFound(req, resp, notFoundMessage(id, route));
                return;
            }
            applyRouteAttributes(req, route);
            req.setAttribute("deleteInfo", info);
            req.setAttribute("confirmError", res.getMessage());
            req.setAttribute("enteredConfirmUsername", trimToEmpty(confirmUsername));
            render(req, resp, "users/delete-confirm");
            return;
        }
        if (!res.isSuccess()) {
            flash(req, "error", res.getMessage());
            redirect(req, resp, route.basePath);
            return;
        }

        UserBean deleted = res.getUser();
        flash(req, "success",
                "Đã xóa vĩnh viễn tài khoản \"" + deleted.getFullName() + "\" (@" + deleted.getUsername() + ").");
        redirect(req, resp, route.basePath);
    }

    private RouteContext resolveRoute(HttpServletRequest req) {
        if (PATH_ADMINS.equals(req.getServletPath())) {
            return new RouteContext(AdminUserBO.ROLE_ADMIN, PATH_ADMINS, "admins", true, "quản trị viên");
        }
        return new RouteContext(AdminUserBO.ROLE_USER, PATH_CUSTOMERS, "customers", false, "khách hàng");
    }

    private void applyRouteAttributes(HttpServletRequest req, RouteContext route) {
        req.setAttribute("basePath", route.basePath);
        req.setAttribute("activeNav", route.activeNav);
        req.setAttribute("isAdminRole", route.adminRole);
        req.setAttribute("entityLabel", route.entityLabel);
    }

    private UserBean getCurrentAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(AdminFilter.SESSION_USER);
        return (attr instanceof UserBean) ? (UserBean) attr : null;
    }

    private String notFoundMessage(String id, RouteContext route) {
        if (id.isEmpty()) {
            return "Không tìm thấy tài khoản " + route.entityLabel + " do thiếu mã tài khoản.";
        }
        return "Không tìm thấy tài khoản " + route.entityLabel + " với mã: " + id;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
