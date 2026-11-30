package Controller;

import Model.BEAN.PageResult;
import Model.BEAN.ProductBean;
import Model.BO.AdminProductBO;
import Model.BO.AdminProductBO.StatusCounts;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Controller quản lý Món ăn (/admin/products): danh sách, tìm kiếm/lọc, thêm, sửa, ẩn/hiện món.
 */
@WebServlet("/admin/products")
public class AdminProductController extends AdminBaseServlet {

    private static final long serialVersionUID = 1L;

    private final AdminProductBO bo = new AdminProductBO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = trimToEmpty(req.getParameter("action"));
        try {
            switch (action) {
                case "create":
                    showCreateForm(req, resp);
                    break;
                case "edit":
                    showEditForm(req, resp);
                    break;
                case "":
                case "list":
                default:
                    showList(req, resp);
                    break;
            }
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Bắt buộc kiểm tra CSRF trước mọi thao tác thay đổi dữ liệu
        if (!verifyCsrf(req, resp)) {
            return;
        }

        String action = trimToEmpty(req.getParameter("action"));
        try {
            switch (action) {
                case "create":
                    handleCreate(req, resp);
                    break;
                case "update":
                    handleUpdate(req, resp);
                    break;
                case "hide":
                    handleHide(req, resp);
                    break;
                case "restore":
                    handleRestore(req, resp);
                    break;
                default:
                    flash(req, "error", "Thao tác không hợp lệ.");
                    redirect(req, resp, "/admin/products");
                    break;
            }
        } catch (SQLException e) {
            showError(req, resp, e);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String q = trimToEmpty(req.getParameter("q"));
        String category = trimToEmpty(req.getParameter("category"));
        String status = bo.normalizeStatus(req.getParameter("status"));
        String page = req.getParameter("page");

        PageResult<ProductBean> pageResult = bo.searchProducts(q, category, status, page);
        StatusCounts statusCounts = bo.getStatusCounts(q, category);
        List<String> categories = bo.getCategories();

        req.setAttribute("pageResult", pageResult);
        req.setAttribute("statusCounts", statusCounts);
        req.setAttribute("categories", categories);
        req.setAttribute("q", q);
        req.setAttribute("category", category);
        req.setAttribute("status", status);
        render(req, resp, "products/list");
    }

    private void showCreateForm(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        ProductBean product = new ProductBean();
        product.setAvailable(true);

        req.setAttribute("mode", "create");
        req.setAttribute("product", product);
        req.setAttribute("rawPrice", "");
        req.setAttribute("categories", bo.getCategories());
        render(req, resp, "products/form");
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        ProductBean product = bo.getById(id);
        if (product == null) {
            showNotFound(req, resp, notFoundProductMessage(id));
            return;
        }

        req.setAttribute("mode", "edit");
        req.setAttribute("product", product);
        req.setAttribute("rawPrice", String.valueOf(product.getPrice()));
        req.setAttribute("categories", bo.getCategories());
        render(req, resp, "products/form");
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String name = req.getParameter("name");
        String rawPrice = req.getParameter("price");
        String categories = req.getParameter("categories");
        String imgUrl = firstNonNull(req.getParameter("imgUrl"), req.getParameter("img_url"));
        boolean available = parseAvailable(req);

        AdminProductBO.SaveResult res = bo.create(name, rawPrice, categories, imgUrl, available);
        if (!res.isSuccess()) {
            req.setAttribute("mode", "create");
            req.setAttribute("product", res.getProduct());
            req.setAttribute("rawPrice", rawPrice == null ? "" : rawPrice);
            req.setAttribute("errors", res.getErrors());
            req.setAttribute("categories", bo.getCategories());
            render(req, resp, "products/form");
            return;
        }

        ProductBean saved = res.getProduct();
        flash(req, "success", "Đã thêm món ăn mới \"" + saved.getName() + "\" (mã " + saved.getId() + ").");
        redirect(req, resp, "/admin/products");
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        String name = req.getParameter("name");
        String rawPrice = req.getParameter("price");
        String categories = req.getParameter("categories");
        String imgUrl = firstNonNull(req.getParameter("imgUrl"), req.getParameter("img_url"));
        boolean available = parseAvailable(req);

        AdminProductBO.SaveResult res = bo.update(id, name, rawPrice, categories, imgUrl, available);
        if (res.isNotFound()) {
            showNotFound(req, resp, notFoundProductMessage(id));
            return;
        }
        if (!res.isSuccess()) {
            req.setAttribute("mode", "edit");
            req.setAttribute("product", res.getProduct());
            req.setAttribute("rawPrice", rawPrice == null ? "" : rawPrice);
            req.setAttribute("errors", res.getErrors());
            req.setAttribute("categories", bo.getCategories());
            render(req, resp, "products/form");
            return;
        }

        ProductBean saved = res.getProduct();
        flash(req, "success", "Đã cập nhật món ăn \"" + saved.getName() + "\" (" + saved.getId() + ").");
        redirect(req, resp, "/admin/products");
    }

    private void handleHide(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        ProductBean existing = bo.getById(id);
        if (existing == null) {
            showNotFound(req, resp, notFoundProductMessage(id));
            return;
        }
        bo.hide(id);
        Map<String, String> undoParams = new LinkedHashMap<>();
        undoParams.put("action", "restore");
        undoParams.put("id", existing.getId());
        flashWithUndo(req, "success",
                "Đã ẩn món \"" + existing.getName() + "\" (" + existing.getId() + ").",
                "/admin/products", undoParams);
        redirect(req, resp, "/admin/products");
    }

    private void handleRestore(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String id = trimToEmpty(req.getParameter("id"));
        ProductBean existing = bo.getById(id);
        if (existing == null) {
            showNotFound(req, resp, notFoundProductMessage(id));
            return;
        }
        bo.restore(id);
        flash(req, "success", "Đã hiện lại món \"" + existing.getName() + "\" (" + existing.getId() + ").");
        redirect(req, resp, "/admin/products");
    }

    private boolean parseAvailable(HttpServletRequest req) {
        String val = firstNonNull(req.getParameter("available"), req.getParameter("is_available"));
        if (val == null) {
            return false;
        }
        String trimmed = val.trim();
        return "1".equals(trimmed) || "true".equalsIgnoreCase(trimmed) || "on".equalsIgnoreCase(trimmed);
    }

    private String firstNonNull(String first, String second) {
        return first != null ? first : second;
    }

    private String notFoundProductMessage(String id) {
        return id.isEmpty() ? "Không tìm thấy món ăn do thiếu mã món." : "Không tìm thấy món ăn với mã: " + id;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
