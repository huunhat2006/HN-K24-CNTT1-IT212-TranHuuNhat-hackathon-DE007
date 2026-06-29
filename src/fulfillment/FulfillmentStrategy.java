package fulfillment;

/**
 * Strategy Interface cho việc xử lý fulfillment của các loại sản phẩm khác nhau.
 * Áp dụng Strategy Pattern để tuân thủ Open/Closed Principle (OCP).
 */
public interface FulfillmentStrategy {
    
    /**
     * Xử lý fulfillment cho một item trong đơn hàng.
     * 
     * @param item Item cần xử lý fulfillment
     * @param customer Khách hàng đặt đơn hàng
     */
    void fulfill(OrderItem item, User customer);
    
    /**
     * Trả về loại sản phẩm mà chiến lược này hỗ trợ.
     * Sử dụng làm key trong Map của FulfillmentStrategyFactory.
     * 
     * @return String loại sản phẩm (ví dụ: "DIGITAL_COURSE", "PHYSICAL_STANDARD", "SUBSCRIPTION_SERVICE")
     */
    String getSupportedType();
}
