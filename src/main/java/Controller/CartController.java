package Controller;

import Model.BEAN.CartBean;
import Model.BEAN.CartItem;
import Model.BEAN.ProductBean;
import Model.DAO.ClientProductDAO;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
 * Xử lý giỏ hàng lưu trong session (/cart): thêm món, tăng/giảm số lượng, xóa món, xóa toàn bộ.
 */
@WebServlet("/cart")
public class CartController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(CartController.class.getName());

    public static final String SESSION_CART = "cart";
    public static final String FLASH_SUCCESS = "clientFlashSuccess";
    public static final String FLASH_ERROR = "clientFlashError";

    private final ClientProductDAO productDAO = new ClientProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/home?page=menu");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        CartBean cart = getOrCreateCart(session);

        String action = trimToEmpty(req.getParameter("action"));
        String productId = trimToEmpty(req.getParameter("productId"));
        String redirectTarget = resolveRedirectTarget(req);

        try {
            switch (action) {
                case "add": {
                    int qty = parseQuantity(req.getParameter("quantity"), 1);
                    ProductBean product = productDAO.findAvailableById(productId);
                    if (product == null) {
                        session.setAttribute(FLASH_ERROR, "Món ăn không tồn tại hoặc đã ngừng bán.");
                    } else {
                        cart.addItem(product, qty);
                        session.setAttribute(FLASH_SUCCESS, "Đã thêm \"" + product.getName() + "\" vào giỏ hàng.");
                    }
                    break;
                }
                case "inc": {
                    ProductBean product = productDAO.findAvailableById(productId);
                    if (product == null) {
                        cart.removeItem(productId);
                        session.setAttribute(FLASH_ERROR, "Món ăn hiện đã ngừng bán và được gỡ khỏi giỏ.");
                    } else {
                        cart.addItem(product, 1);
                    }
                    break;
                }
                case "dec": {
                    CartItem existing = findItemInCart(cart, productId);
                    if (existing != null) {
                        cart.updateQuantity(productId, existing.getQuantity() - 1);
                    }
                    break;
                }
                case "update": {
                    int qty = parseQuantity(req.getParameter("quantity"), 0);
                    if (qty <= 0) {
                        cart.removeItem(productId);
                    } else {
                        ProductBean product = productDAO.findAvailableById(productId);
                        if (product == null) {
                            cart.removeItem(productId);
                            session.setAttribute(FLASH_ERROR, "Món ăn hiện đã ngừng bán và được gỡ khỏi giỏ.");
                        } else {
                            cart.refreshProduct(product);
                            cart.updateQuantity(productId, qty);
                        }
                    }
                    break;
                }
                case "remove": {
                    cart.removeItem(productId);
                    break;
                }
                case "clear": {
                    cart.clear();
                    session.setAttribute(FLASH_SUCCESS, "Đã xóa toàn bộ giỏ hàng.");
                    break;
                }
                default:
                    break;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi cập nhật giỏ hàng khi kiểm tra sản phẩm", e);
            session.setAttribute(FLASH_ERROR, "Không thể cập nhật giỏ hàng lúc này. Vui lòng thử lại.");
        }

        resp.sendRedirect(req.getContextPath() + redirectTarget);
    }

    public static CartBean getOrCreateCart(HttpSession session) {
        Object existing = session.getAttribute(SESSION_CART);
        if (existing instanceof CartBean) {
            return (CartBean) existing;
        }
        CartBean cart = new CartBean();
        session.setAttribute(SESSION_CART, cart);
        return cart;
    }

    private CartItem findItemInCart(CartBean cart, String productId) {
        for (CartItem item : cart.getItems()) {
            if (item.getProductId() != null && item.getProductId().equals(productId)) {
                return item;
            }
        }
        return null;
    }

    private String resolveRedirectTarget(HttpServletRequest req) throws IOException {
        String safeReturn = LoginServlet.safeNext(req.getParameter("returnUrl"));
        if (safeReturn != null) {
            return safeReturn;
        }
        String q = trimToEmpty(req.getParameter("q"));
        String category = trimToEmpty(req.getParameter("category"));
        StringBuilder target = new StringBuilder("/home?page=menu");
        if (!q.isEmpty()) {
            target.append("&q=").append(URLEncoder.encode(q, StandardCharsets.UTF_8.name()));
        }
        if (!category.isEmpty()) {
            target.append("&category=").append(URLEncoder.encode(category, StandardCharsets.UTF_8.name()));
        }
        return target.toString();
    }

    private int parseQuantity(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            return Math.min(parsed, CartBean.MAX_QUANTITY_PER_ITEM);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
