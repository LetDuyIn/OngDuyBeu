package Model.BEAN;

import java.io.Serializable;

/**
 * Bean khớp bảng products.
 * is_available: true (1) = đang bán, false (0) = đã ẩn (xóa mềm). Trong EL dùng ${p.available}
 */
public class ProductBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int price;
    private String categories;
    private String imgUrl;
    private boolean available;

    public ProductBean() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public String getCategories() { return categories; }
    public void setCategories(String categories) { this.categories = categories; }

    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
