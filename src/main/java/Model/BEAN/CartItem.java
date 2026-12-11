package Model.BEAN;

import java.io.Serializable;

/**
 * Một dòng sản phẩm trong giỏ hàng lưu trong session.
 */
public class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String productId;
    private String productName;
    private String categories;
    private String imgUrl;
    private int unitPrice;
    private int quantity;

    public CartItem() {
    }

    public CartItem(ProductBean product, int quantity) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.categories = product.getCategories();
        this.imgUrl = product.getImgUrl();
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategories() { return categories; }
    public void setCategories(String categories) { this.categories = categories; }

    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }

    public int getUnitPrice() { return unitPrice; }
    public void setUnitPrice(int unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getSubtotal() {
        return (long) unitPrice * quantity;
    }
}
