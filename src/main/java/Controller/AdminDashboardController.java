package Controller;

import Model.BEAN.AdminDailyRevenuePoint;
import Model.BEAN.AdminDashboardStats;
import Model.BEAN.AdminRecentTransaction;
import Model.BEAN.AdminTopProduct;
import Model.BO.AdminDashboardBO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Trang tổng quan /admin: hiển thị 6 chỉ số KPI kèm biến động kỳ trước,
 * biểu đồ doanh thu SVG (7/30 ngày), Top 5 món bán chạy và 5 đơn hàng gần nhất.
 */
@WebServlet(urlPatterns = {"/admin", "/admin/"})
public class AdminDashboardController extends AdminBaseServlet {

    private static final long serialVersionUID = 1L;
    private static final int TOP_PRODUCT_LIMIT = 5;
    private static final int RECENT_TRANSACTION_LIMIT = 5;

    private final AdminDashboardBO dashboardBO = new AdminDashboardBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int range = dashboardBO.normalizeRange(req.getParameter("range"));
            AdminDashboardStats stats = dashboardBO.getStats(range);
            List<AdminDailyRevenuePoint> revenueSeries = dashboardBO.buildDailyRevenueSeries(stats, range);
            List<AdminTopProduct> topProducts = dashboardBO.getTopProducts(TOP_PRODUCT_LIMIT);
            List<AdminRecentTransaction> recentTransactions =
                    dashboardBO.getRecentTransactions(RECENT_TRANSACTION_LIMIT);

            req.setAttribute("range", range);
            req.setAttribute("stats", stats);
            req.setAttribute("revenueSeries", revenueSeries);
            req.setAttribute("topProducts", topProducts);
            req.setAttribute("recentTransactions", recentTransactions);
            render(req, resp, "dashboard");
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }
}
