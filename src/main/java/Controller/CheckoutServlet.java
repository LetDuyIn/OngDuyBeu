package Controller;

import Model.BEAN.CartBean;
import Model.BEAN.UserBean;
import Model.BO.CheckoutBO;
import java.io.IOException;
import java.sql.SQLException;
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
 * Xử lý trang xác nhận và thanh toán đơn hàng (/checkout).
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(CheckoutServlet.class.getName());
    private static final String CLIENT_INDEX_VIEW = "/View/client/index.jsp";

    private final CheckoutBO checkoutBO = new CheckoutBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        UserBean user = session == null ? null : getSessionUser(session);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?next=%2Fcheckout");
            return;
        }

        CartBean cart = CartController.getOrCreateCart(session);
        try {
            List<String> removed = checkoutBO.syncCartWithDatabase(cart);
            if (!removed.isEmpty()) {
                session.setAttribute(CartController.FLASH_ERROR,
                        "Một số món đã ngừng bán và được gỡ khỏi giỏ: " + String.join(", ", removed));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi đồng bộ giỏ hàng trước khi thanh toán", e);
            req.setAttribute("checkoutError", "Không thể kiểm tra thực đơn lúc này. Vui lòng thử lại.");
        }

        if (cart.isEmpty()) {
            if (session.getAttribute(CartController.FLASH_ERROR) == null) {
                session.setAttribute(CartController.FLASH_ERROR, "Giỏ hàng của bạn đang trống. Vui lòng chọn món trước khi thanh toán.");
            }
            resp.sendRedirect(req.getContextPath() + "/home?page=menu");
            return;
        }

        req.setAttribute("csrfToken", AdminCsrfUtil.getToken(session));
        req.setAttribute("address", user.getAddress() == null ? "" : user.getAddress());
        req.setAttribute("page", "checkout");
        req.setAttribute("pageTitle", "Thanh toán");
        req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        UserBean user = session == null ? null : getSessionUser(session);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?next=%2Fcheckout");
            return;
        }

        if (!AdminCsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        CartBean cart = CartController.getOrCreateCart(session);
        String rawAddress = req.getParameter("address");

        try {
            CheckoutBO.CheckoutResult result = checkoutBO.placeOrder(user, cart, rawAddress);
            if (!result.isSuccess()) {
                req.setAttribute("csrfToken", AdminCsrfUtil.getToken(session));
                req.setAttribute("address", rawAddress == null ? "" : rawAddress.trim());
                req.setAttribute("addressError", result.getAddressError());
                req.setAttribute("checkoutError", result.getErrorMessage());
                req.setAttribute("page", "checkout");
                req.setAttribute("pageTitle", "Thanh toán");
                req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
                return;
            }

            cart.clear();
            session.removeAttribute(CartController.SESSION_CART);
            resp.sendRedirect(req.getContextPath()
                    + "/home?page=orders&placed=1&orderId=" + result.getTransactionId());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tạo đơn hàng khi thanh toán", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private UserBean getSessionUser(HttpSession session) {
        Object attr = session.getAttribute(AdminFilter.SESSION_USER);
        return (attr instanceof UserBean) ? (UserBean) attr : null;
    }
}
