package Model.BEAN;

import java.util.ArrayList;
import java.util.List;









public class PageResult<T> {

    public static final int DEFAULT_PAGE_SIZE = 10;

    private List<T> items = new ArrayList<>();
    private final int page;
    private final int pageSize;
    private final int totalItems;
    private final int totalPages;

    public PageResult(int requestedPage, int pageSize, int totalItems) {
        this.pageSize = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;
        this.totalItems = Math.max(0, totalItems);
        long pages = ((long) this.totalItems + this.pageSize - 1L) / this.pageSize;
        this.totalPages = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, pages));
        this.page = Math.min(Math.max(1, requestedPage), this.totalPages);
    }

    
    public static int parsePage(String raw) {
        if (raw == null) {
            return 1;
        }
        try {
            int p = Integer.parseInt(raw.trim());
            return p < 1 ? 1 : p;
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    
    public int getOffset() {
        return (page - 1) * pageSize;
    }

    public List<T> getItems() { return items; }
    public void setItems(List<T> items) { this.items = items == null ? new ArrayList<>() : items; }

    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public int getTotalItems() { return totalItems; }
    public int getTotalPages() { return totalPages; }

    public boolean isEmpty() { return items.isEmpty(); }
    public boolean isFirst() { return page <= 1; }
    public boolean isLast() { return page >= totalPages; }

    
    public int getFromItem() { return totalItems == 0 ? 0 : getOffset() + 1; }
    
    public int getToItem() { return getOffset() + items.size(); }
}
