package Model.BEAN;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Giỏ hàng lưu trong HttpSession dưới attribute "cart".
 */
public class CartBean implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int MAX_QUANTITY_PER_ITEM = 99;

    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public synchronized void addItem(ProductBean product, int delta) {
        if (product == null || product.getId() == null || delta <= 0) {
            return;
        }
        CartItem existing = items.get(product.getId());
        if (existing == null) {
            int qty = Math.min(delta, MAX_QUANTITY_PER_ITEM);
            items.put(product.getId(), new CartItem(product, qty));
        } else {
            existing.setProductName(product.getName());
            existing.setCategories(product.getCategories());
            existing.setImgUrl(product.getImgUrl());
            existing.setUnitPrice(product.getPrice());
            int nextQty = Math.min(existing.getQuantity() + delta, MAX_QUANTITY_PER_ITEM);
            existing.setQuantity(nextQty);
        }
    }

    public synchronized void updateQuantity(String productId, int quantity) {
        if (productId == null) {
            return;
        }
        if (quantity <= 0) {
            items.remove(productId);
            return;
        }
        CartItem existing = items.get(productId);
        if (existing != null) {
            existing.setQuantity(Math.min(quantity, MAX_QUANTITY_PER_ITEM));
        }
    }

    public synchronized void refreshProduct(ProductBean product) {
        if (product == null || product.getId() == null) {
            return;
        }
        CartItem existing = items.get(product.getId());
        if (existing != null) {
            existing.setProductName(product.getName());
            existing.setCategories(product.getCategories());
            existing.setImgUrl(product.getImgUrl());
            existing.setUnitPrice(product.getPrice());
        }
    }

    public synchronized void removeItem(String productId) {
        if (productId != null) {
            items.remove(productId);
        }
    }

    public synchronized void clear() {
        items.clear();
    }

    public synchronized boolean isEmpty() {
        return items.isEmpty();
    }

    public synchronized Collection<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public synchronized List<String> getProductIds() {
        return new ArrayList<>(items.keySet());
    }

    public synchronized int getTotalQuantity() {
        int total = 0;
        for (CartItem item : items.values()) {
            total += item.getQuantity();
        }
        return total;
    }

    public synchronized long getTotalAmount() {
        long total = 0L;
        for (CartItem item : items.values()) {
            total += item.getSubtotal();
        }
        return total;
    }
}
