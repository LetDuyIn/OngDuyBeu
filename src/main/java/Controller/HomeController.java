package Controller;

import Model.BEAN.ClientOrderView;
import Model.BEAN.ProductBean;
import Model.BEAN.UserBean;
import Model.DAO.ClientProductDAO;
import Model.DAO.ClientTransactionDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Controller trang chủ (/home, /index): giữ khung layout chung và nạp từng
 * trang chức năng con (menu, login, register, orders, account, checkout) vào vùng .main-display.
 */
@WebServlet(urlPatterns = {"/home", "/index"})
public class HomeController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(HomeController.class.getName());
    private static final String CLIENT_INDEX_VIEW = "/View/client/index.jsp";

    private final ClientProductDAO productDAO = new ClientProductDAO();
    private final ClientTransactionDAO transactionDAO = new ClientTransactionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String page = normalizePage(req.getParameter("page"));
        HttpSession session = req.getSession(false);
        UserBean currentUser = (session != null && session.getAttribute(AdminFilter.SESSION_USER) instanceof UserBean)
                ? (UserBean) session.getAttribute(AdminFilter.SESSION_USER)
                : null;
        boolean loggedIn = currentUser != null;

        if (("login".equals(page) || "register".equals(page)) && loggedIn) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        if ("orders".equals(page) && !loggedIn) {
            resp.sendRedirect(req.getContextPath() + "/login?next=%2Fhome%3Fpage%3Dorders");
            return;
        }

        if (session != null) {
            consumeFlash(session, req);
            req.setAttribute("csrfToken", AdminCsrfUtil.getToken(session));
        }

        if ("1".equals(req.getParameter("accountDeleted"))) {
            req.setAttribute("flashSuccess", "Tài khoản của bạn đã được xóa vĩnh viễn.");
        }

        req.setAttribute("page", page);
        req.setAttribute("pageTitle", resolveTitle(page));

        if ("menu".equals(page)) {
            loadMenuData(req);
        } else if ("orders".equals(page)) {
            loadOrdersData(req, currentUser);
        }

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

    private void loadOrdersData(HttpServletRequest req, UserBean user) {
        try {
            List<ClientOrderView> orders = transactionDAO.findOrdersByUserId(user.getId());
            req.setAttribute("orders", orders);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không tải được lịch sử đơn hàng của người dùng " + user.getId(), e);
            req.setAttribute("orders", Collections.emptyList());
            req.setAttribute("ordersError", "Không thể tải lịch sử đơn hàng lúc này. Vui lòng thử lại.");
        }
    }

    private void loadMenuData(HttpServletRequest req) {
        String keyword = trimToEmpty(req.getParameter("q"));
        String category = trimToEmpty(req.getParameter("category"));
        req.setAttribute("q", keyword);
        req.setAttribute("category", category);

        try {
            List<ProductBean> products = productDAO.findAvailableProducts(keyword, category);
            List<String> categories = productDAO.findAvailableCategories();
            req.setAttribute("products", products);
            req.setAttribute("categories", categories);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không tải được danh sách món ăn cho trang chủ", e);
            req.setAttribute("products", Collections.emptyList());
            req.setAttribute("categories", Collections.emptyList());
            req.setAttribute("menuError", "Không thể kết nối cơ sở dữ liệu để tải thực đơn. Vui lòng kiểm tra MySQL/duybeudb.");
        }
    }

    private String normalizePage(String rawPage) {
        String p = trimToEmpty(rawPage);
        switch (p) {
            case "login":
            case "register":
            case "orders":
            case "about":
            case "menu":
                return p;
            default:
                return "menu";
        }
    }

    private String resolveTitle(String page) {
        switch (page) {
            case "login":
                return "Đăng nhập";
            case "register":
                return "Đăng ký";
            case "orders":
                return "Đơn hàng của tôi";
            case "about":
                return "Về chúng tôi";
            case "menu":
            default:
                return "Thực đơn";
        }
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
