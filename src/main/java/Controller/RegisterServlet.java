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
 * Xử lý đăng ký tài khoản khách hàng mới (/register).
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(RegisterServlet.class.getName());
    private static final String CLIENT_INDEX_VIEW = "/View/client/index.jsp";

    private final AuthBO authBO = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AdminFilter.SESSION_USER) instanceof UserBean) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        req.setAttribute("page", "register");
        req.setAttribute("pageTitle", "Đăng ký");
        req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            AuthBO.RegisterResult result = authBO.register(
                    req.getParameter("username"),
                    req.getParameter("password"),
                    req.getParameter("confirmPassword"),
                    req.getParameter("fullName"),
                    req.getParameter("email"),
                    req.getParameter("address"));

            if (!result.isSuccess()) {
                req.setAttribute("draft", result.getUser());
                req.setAttribute("errors", result.getErrors());
                req.setAttribute("page", "register");
                req.setAttribute("pageTitle", "Đăng ký");
                req.getRequestDispatcher(CLIENT_INDEX_VIEW).forward(req, resp);
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi đăng ký tài khoản khi ghi cơ sở dữ liệu", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
