package Controller;

import Model.BEAN.ProductBean;
import Model.BEAN.UserBean;
import Model.DAO.ClientProductDAO;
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
 * trang chức năng con (menu, login, register, orders) vào vùng .main-display.
 */
@WebServlet(urlPatterns = {"/home", "/index"})
public class HomeController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(HomeController.class.getName());
    private static final String CLIENT_INDEX_VIEW = "/View/client/index.jsp";

    private final ClientProductDAO productDAO = new ClientProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String page = normalizePage(req.getParameter("page"));
        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(AdminFilter.SESSION_USER) instanceof UserBean;

        if (("login".equals(page) || "register".equals(page)) && loggedIn) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        if ("orders".equals(page) && !loggedIn) {
            resp.sendRedirect(req.getContextPath() + "/login?next=%2Fhome%3Fpage%3Dorders");
            return;
        }

        req.setAttribute("page", page);
        req.setAttribute("pageTitle", resolveTitle(page));

        if ("menu".equals(page)) {
            loadMenuData(req);
        }

        req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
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
            case "menu":
            default:
                return "Thực đơn";
        }
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
