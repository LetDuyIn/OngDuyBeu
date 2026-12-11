package Controller;

import Model.BEAN.AdminFlashMessage;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;




public abstract class AdminBaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(AdminBaseServlet.class.getName());

    
    public static final String VIEW_ROOT = "/View/admin/";
    
    public static final String FLASH_KEY = "adminFlash";

    
    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW_ROOT + view + ".jsp").forward(req, resp);
    }

    
    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    
    protected void flash(HttpServletRequest req, String type, String message) {
        req.getSession().setAttribute(FLASH_KEY, new AdminFlashMessage(type, message));
    }

    
    protected void flashWithUndo(HttpServletRequest req, String type, String message,
                                 String undoPath, Map<String, String> undoParams) {
        req.getSession().setAttribute(FLASH_KEY,
                new AdminFlashMessage(type, message, undoPath, "Hoàn tác", undoParams));
    }

    


    protected boolean verifyCsrf(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (AdminCsrfUtil.isValid(req)) {
            return true;
        }
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("errorMessage",
                "Phiên làm việc không hợp lệ hoặc đã hết hạn. Vui lòng tải lại trang và thử lại.");
        req.getRequestDispatcher(VIEW_ROOT + "error/403.jsp").forward(req, resp);
        return false;
    }

    
    protected void showNotFound(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("errorMessage", message);
        req.getRequestDispatcher(VIEW_ROOT + "error/404.jsp").forward(req, resp);
    }

    
    protected void showError(HttpServletRequest req, HttpServletResponse resp, Exception e)
            throws ServletException, IOException {
        LOG.log(Level.SEVERE, "Lỗi hệ thống tại " + req.getRequestURI(), e);
        if (resp.isCommitted()) {
            return;
        }
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        req.getRequestDispatcher(VIEW_ROOT + "error/500.jsp").forward(req, resp);
    }
}
