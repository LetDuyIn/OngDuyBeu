package Controller;

import Model.BEAN.AdminQuickSearchItem;
import Model.BO.AdminQuickSearchBO;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * API tìm kiếm nhanh toàn cục cho phím tắt Ctrl+K (/admin/quick-search?q=...).
 * Được bảo vệ bởi AdminFilter. Tuân thủ MVC: ủy quyền truy vấn cho AdminQuickSearchBO/DAO.
 */
@WebServlet("/admin/quick-search")
public class AdminQuickSearchController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(AdminQuickSearchController.class.getName());

    private final AdminQuickSearchBO bo = new AdminQuickSearchBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        String q = req.getParameter("q");
        if (q == null || q.trim().isEmpty()) {
            resp.getWriter().write("{\"items\":[]}");
            return;
        }

        List<AdminQuickSearchItem> items;
        try {
            items = bo.search(q);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Quick search error", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"items\":[],\"error\":\"server_error\"}");
            return;
        }

        String ctx = req.getContextPath();
        StringBuilder json = new StringBuilder(512);
        json.append("{\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            AdminQuickSearchItem it = items.get(i);
            json.append("{\"group\":\"").append(jsonEsc(it.getGroup()))
                .append("\",\"title\":\"").append(jsonEsc(it.getTitle()))
                .append("\",\"sub\":\"").append(jsonEsc(it.getSub()))
                .append("\",\"url\":\"").append(jsonEsc(ctx + it.getRelativePath()))
                .append("\",\"icon\":\"").append(jsonEsc(it.getIcon()))
                .append("\"}");
        }
        json.append("]}");

        PrintWriter out = resp.getWriter();
        out.write(json.toString());
    }

    private static String jsonEsc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.toString();
    }
}
