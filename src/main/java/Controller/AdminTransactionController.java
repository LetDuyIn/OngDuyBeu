package Controller;

import Model.BEAN.AdminTransactionView;
import Model.BO.AdminTransactionBO;
import Model.BO.AdminTransactionBO.ExportResult;
import Model.BO.AdminTransactionBO.TransactionListResult;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Controller chỉ đọc cho chức năng lịch sử và chi tiết giao dịch (/admin/transactions).
 */
@WebServlet("/admin/transactions")
public class AdminTransactionController extends AdminBaseServlet {

    private static final long serialVersionUID = 1L;
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final AdminTransactionBO transactionBO = new AdminTransactionBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("detail".equals(action)) {
                handleDetail(req, resp);
            } else if ("export".equals(action)) {
                handleExport(req, resp);
            } else {
                handleList(req, resp);
            }
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Khu vực quản lý giao dịch chỉ hỗ trợ xem (GET).");
    }

    private void handleList(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String q = trimOrEmpty(req.getParameter("q"));
        String fromDate = trimOrEmpty(req.getParameter("fromDate"));
        String toDate = trimOrEmpty(req.getParameter("toDate"));
        String userId = trimOrEmpty(req.getParameter("userId"));
        String rawPage = req.getParameter("page");

        TransactionListResult result = transactionBO.getTransactionList(q, fromDate, toDate, userId, rawPage);

        req.setAttribute("pageResult", result.getPageResult());
        req.setAttribute("filterError", result.getErrorMessage());
        req.setAttribute("fromDateInvalid", result.isFromDateInvalid());
        req.setAttribute("toDateInvalid", result.isToDateInvalid());
        req.setAttribute("filterUser", result.getFilterUser());
        req.setAttribute("q", q);
        req.setAttribute("fromDate", fromDate);
        req.setAttribute("toDate", toDate);
        req.setAttribute("userId", userId);

        // Tính sẵn mốc ngày chọn nhanh theo múi giờ Việt Nam để render link sạch ở JSP
        LocalDate today = LocalDate.now(VN_ZONE);
        req.setAttribute("presetToday", today.toString());
        req.setAttribute("presetWeekFrom", today.minusDays(6).toString());
        req.setAttribute("presetMonthFrom", today.withDayOfMonth(1).toString());

        render(req, resp, "transactions/list");
    }

    private void handleExport(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {
        String q = trimOrEmpty(req.getParameter("q"));
        String fromDate = trimOrEmpty(req.getParameter("fromDate"));
        String toDate = trimOrEmpty(req.getParameter("toDate"));
        String userId = trimOrEmpty(req.getParameter("userId"));

        ExportResult exportResult = transactionBO.getTransactionsForExport(q, fromDate, toDate, userId);
        if (exportResult.getErrorMessage() != null) {
            flash(req, "error", exportResult.getErrorMessage());
            redirect(req, resp, "/admin/transactions");
            return;
        }

        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"giao-dich-ong-duy-beu.csv\"");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        try (PrintWriter writer = resp.getWriter()) {
            // Ghi UTF-8 BOM để Microsoft Excel mở hiển thị đúng tiếng Việt có dấu
            writer.write('\uFEFF');
            writer.write(exportResult.getCsvContent());
        }
    }

    private void handleDetail(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String id = trimOrEmpty(req.getParameter("id"));
        if (id.isEmpty()) {
            showNotFound(req, resp, "Không tìm thấy đơn hàng do thiếu mã đơn hàng.");
            return;
        }

        AdminTransactionView transaction = transactionBO.getTransactionDetail(id);
        if (transaction == null) {
            showNotFound(req, resp, "Không tìm thấy đơn hàng với mã: " + id);
            return;
        }

        req.setAttribute("transaction", transaction);
        render(req, resp, "transactions/detail");
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
