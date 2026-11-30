package Controller;

import Model.BO.AdminStatisticsBO;
import Model.BO.AdminStatisticsBO.StatisticsResult;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Controller trang Thống kê số lượng món đã bán (/admin/statistics, chỉ đọc).
 */
@WebServlet("/admin/statistics")
public class AdminStatisticsController extends AdminBaseServlet {

    private static final long serialVersionUID = 1L;

    private final AdminStatisticsBO statisticsBO = new AdminStatisticsBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fromDate = trimOrEmpty(req.getParameter("fromDate"));
        String toDate = trimOrEmpty(req.getParameter("toDate"));
        try {
            StatisticsResult result = statisticsBO.getProductSalesStatistics(fromDate, toDate);
            req.setAttribute("items", result.getItems());
            req.setAttribute("totalQuantity", result.getTotalQuantity());
            req.setAttribute("totalRevenue", result.getTotalRevenue());
            req.setAttribute("filterError", result.getErrorMessage());
            req.setAttribute("fromDateInvalid", result.isFromDateInvalid());
            req.setAttribute("toDateInvalid", result.isToDateInvalid());
            req.setAttribute("fromDate", fromDate);
            req.setAttribute("toDate", toDate);
            render(req, resp, "statistics/index");
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Trang thống kê chỉ hỗ trợ xem (GET).");
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
