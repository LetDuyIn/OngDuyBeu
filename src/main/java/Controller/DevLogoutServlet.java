package Controller;

import Model.DAO.AppConfig;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * ĐĂNG XUẤT GIẢ LẬP - chỉ dùng cùng DevLoginServlet khi test.
 * Map vào /dev-logout (KHÔNG chiếm /logout để không đụng servlet đăng xuất thật của nhóm).
 * TODO: XÓA khi tích hợp đăng nhập thật
 */
@WebServlet("/dev-logout")
public class DevLogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!AppConfig.isDevLoginEnabled()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/dev-login");
    }
}
