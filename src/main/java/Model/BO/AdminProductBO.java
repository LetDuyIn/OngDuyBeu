package Model.BO;

import Model.BEAN.PageResult;
import Model.BEAN.ProductBean;
import Model.DAO.AdminProductDAO;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * BO xử lý nghiệp vụ và kiểm tra dữ liệu đầu vào cho chức năng Quản lý Món ăn.
 */
public class AdminProductBO {

    private static final int MAX_TEXT_LENGTH = 50;
    private static final Pattern SAFE_IMG_PATH_PATTERN = Pattern.compile("^[a-zA-Z0-9._/-]+$");

    private final AdminProductDAO dao = new AdminProductDAO();

    /** Bộ đếm số món theo 3 trạng thái để hiển thị trên các chip lọc. */
    public static final class StatusCounts {
        private final int allCount;
        private final int availableCount;
        private final int hiddenCount;

        public StatusCounts(int allCount, int availableCount, int hiddenCount) {
            this.allCount = allCount;
            this.availableCount = availableCount;
            this.hiddenCount = hiddenCount;
        }

        public int getAllCount() { return allCount; }
        public int getAvailableCount() { return availableCount; }
        public int getHiddenCount() { return hiddenCount; }
    }

    /** Kết quả thao tác thêm/sửa món ăn kèm map lỗi từng trường để giữ lại dữ liệu trên form. */
    public static final class SaveResult {
        private final boolean success;
        private final boolean notFound;
        private final ProductBean product;
        private final Map<String, String> errors;

        private SaveResult(boolean success, boolean notFound, ProductBean product, Map<String, String> errors) {
            this.success = success;
            this.notFound = notFound;
            this.product = product;
            this.errors = errors;
        }

        public boolean isSuccess() { return success; }
        public boolean isNotFound() { return notFound; }
        public ProductBean getProduct() { return product; }
        public Map<String, String> getErrors() { return errors; }
    }

    /** Tìm kiếm, lọc và phân trang danh sách món ăn. */
    public PageResult<ProductBean> searchProducts(String keyword, String category, String status, String rawPage)
            throws SQLException {
        String cleanKeyword = trimToEmpty(keyword);
        String cleanCategory = trimToEmpty(category);
        String cleanStatus = normalizeStatus(status);

        int total = dao.countProducts(cleanKeyword, cleanCategory, cleanStatus);
        PageResult<ProductBean> result = new PageResult<>(
                PageResult.parsePage(rawPage), PageResult.DEFAULT_PAGE_SIZE, total);
        if (total > 0) {
            result.setItems(dao.findProducts(
                    cleanKeyword, cleanCategory, cleanStatus, result.getOffset(), result.getPageSize()));
        }
        return result;
    }

    /** Lấy số đếm 3 chip trạng thái (Tất cả / Đang bán / Đã ẩn) theo từ khóa và loại hiện tại. */
    public StatusCounts getStatusCounts(String keyword, String category) throws SQLException {
        int[] counts = dao.countByStatus(trimToEmpty(keyword), trimToEmpty(category));
        return new StatusCounts(counts[0], counts[1], counts[2]);
    }

    public List<String> getCategories() throws SQLException {
        return dao.findAllCategories();
    }

    public ProductBean getById(String id) throws SQLException {
        String cleanId = trimToEmpty(id);
        if (cleanId.isEmpty()) {
            return null;
        }
        return dao.findById(cleanId);
    }

    /** Kiểm tra dữ liệu và thêm món mới vào DB. */
    public SaveResult create(String rawName, String rawPrice, String rawCategories, String rawImgUrl, boolean available)
            throws SQLException {
        ProductBean product = new ProductBean();
        product.setAvailable(available);

        Map<String, String> errors = validateAndPopulate(product, rawName, rawPrice, rawCategories, rawImgUrl);
        if (!errors.isEmpty()) {
            return new SaveResult(false, false, product, errors);
        }

        dao.insert(product);
        return new SaveResult(true, false, product, errors);
    }

    /** Kiểm tra tồn tại, validate dữ liệu và cập nhật món ăn trong DB. */
    public SaveResult update(String id, String rawName, String rawPrice, String rawCategories,
                             String rawImgUrl, boolean available) throws SQLException {
        String cleanId = trimToEmpty(id);
        ProductBean existing = cleanId.isEmpty() ? null : dao.findById(cleanId);
        if (existing == null) {
            return new SaveResult(false, true, null, new LinkedHashMap<>());
        }

        ProductBean product = new ProductBean();
        product.setId(cleanId);
        product.setAvailable(available);

        Map<String, String> errors = validateAndPopulate(product, rawName, rawPrice, rawCategories, rawImgUrl);
        if (!errors.isEmpty()) {
            return new SaveResult(false, false, product, errors);
        }

        boolean updated = dao.update(product);
        if (!updated) {
            return new SaveResult(false, true, null, errors);
        }
        return new SaveResult(true, false, product, errors);
    }

    /** Xóa mềm món ăn (is_available = 0). */
    public boolean hide(String id) throws SQLException {
        String cleanId = trimToEmpty(id);
        return !cleanId.isEmpty() && dao.hideProduct(cleanId);
    }

    /** Khôi phục món ăn (is_available = 1). */
    public boolean restore(String id) throws SQLException {
        String cleanId = trimToEmpty(id);
        return !cleanId.isEmpty() && dao.restoreProduct(cleanId);
    }

    private Map<String, String> validateAndPopulate(ProductBean product, String rawName, String rawPrice,
                                                    String rawCategories, String rawImgUrl) {
        Map<String, String> errors = new LinkedHashMap<>();

        String name = trimToEmpty(rawName);
        product.setName(name);
        if (name.isEmpty()) {
            errors.put("name", "Vui lòng nhập tên món ăn.");
        } else if (name.length() > MAX_TEXT_LENGTH) {
            errors.put("name", "Tên món ăn không được vượt quá 50 ký tự.");
        }

        String priceText = trimToEmpty(rawPrice);
        if (priceText.isEmpty()) {
            errors.put("price", "Vui lòng nhập giá bán.");
        } else {
            try {
                long parsed = Long.parseLong(priceText);
                if (parsed <= 0) {
                    errors.put("price", "Giá bán phải là số nguyên lớn hơn 0.");
                } else if (parsed > Integer.MAX_VALUE) {
                    errors.put("price", "Giá bán không được vượt quá 2.147.483.647 đồng.");
                } else {
                    product.setPrice((int) parsed);
                }
            } catch (NumberFormatException e) {
                errors.put("price", "Giá bán phải là số nguyên hợp lệ (không chứa chữ hoặc dấu phẩy).");
            }
        }

        String categories = trimToEmpty(rawCategories);
        product.setCategories(categories);
        if (categories.isEmpty()) {
            errors.put("categories", "Vui lòng nhập loại món ăn.");
        } else if (categories.length() > MAX_TEXT_LENGTH) {
            errors.put("categories", "Loại món ăn không được vượt quá 50 ký tự.");
        }

        String imgUrl = trimToEmpty(rawImgUrl);
        product.setImgUrl(imgUrl);
        if (!imgUrl.isEmpty()) {
            if (imgUrl.length() > MAX_TEXT_LENGTH) {
                errors.put("imgUrl", "Đường dẫn ảnh không được vượt quá 50 ký tự.");
            } else if (!isSafeRelativeImagePath(imgUrl)) {
                errors.put("imgUrl",
                        "Đường dẫn ảnh chỉ chấp nhận tên file hoặc đường dẫn tương đối an toàn (không bắt đầu bằng / hoặc \\, không chứa .. hoặc :).");
            }
        }

        return errors;
    }

    private boolean isSafeRelativeImagePath(String imgUrl) {
        if (imgUrl.startsWith("/") || imgUrl.startsWith("\\")) {
            return false;
        }
        if (imgUrl.contains("..") || imgUrl.contains(":")) {
            return false;
        }
        return SAFE_IMG_PATH_PATTERN.matcher(imgUrl).matches();
    }

    public String normalizeStatus(String status) {
        String s = trimToEmpty(status);
        if ("available".equals(s) || "hidden".equals(s)) {
            return s;
        }
        return "all";
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
