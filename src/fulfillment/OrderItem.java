package fulfillment;

/**
 * Model class đại diện cho một item trong đơn hàng.
 */
public class OrderItem {
    private String productId;
    private String productType;
    private int quantity;
    private double price;

    public OrderItem() {
    }

    public OrderItem(String productId, String productType, int quantity, double price) {
        this.productId = productId;
        this.productType = productType;
        this.quantity = quantity;
        this.price = price;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
