package fulfillment;

import org.springframework.stereotype.Service;

/**
 * Service chính xử lý fulfillment của đơn hàng.
 * Sử dụng FulfillmentStrategyFactory để lấy chiến lược phù hợp mà không cần if-else hay switch-case.
 * 
 * Class này tuân thủ Open/Closed Principle (OCP): khi thêm chiến lược mới (ví dụ SubscriptionServiceFulfillment),
 * không cần sửa đổi bất kỳ dòng nào trong class này.
 */
@Service
public class OrderFulfillmentService {

    private final FulfillmentStrategyFactory strategyFactory;

    /**
     * Constructor Injection - Spring tự động inject FulfillmentStrategyFactory.
     * 
     * @param strategyFactory Factory quản lý các chiến lược fulfillment
     */
    public OrderFulfillmentService(FulfillmentStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    /**
     * Xử lý fulfillment cho một đơn hàng.
     * Không sử dụng if-else hay switch-case để chọn chiến lược.
     * 
     * @param order Đơn hàng cần xử lý
     * @param customer Khách hàng đặt đơn hàng
     * @return FulfillmentResult Kết quả xử lý fulfillment
     * @throws IllegalStateException Nếu đơn hàng chưa thanh toán
     * @throws IllegalArgumentException Nếu loại sản phẩm không được hỗ trợ
     */
    public FulfillmentResult processOrder(Order order, User customer) {
        // Kiểm tra trạng thái thanh toán
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("Order is not paid yet");
        }

        // Xử lý từng item trong đơn hàng
        for (OrderItem item : order.getItems()) {
            String type = item.getProductType();
            
            // Sử dụng Factory để lấy chiến lược phù hợp - KHÔNG DÙNG if-else hay switch-case
            FulfillmentStrategy strategy = strategyFactory.getStrategy(type)
                    .orElseThrow(() -> new IllegalArgumentException(
                        "Product type not supported for fulfillment: " + type
                    ));
            
            // Thực thi chiến lược fulfillment
            strategy.fulfill(item, customer);
        }

        // Cập nhật trạng thái đơn hàng
        order.setStatus("FULFILLED");
        
        return new FulfillmentResult(order.getId(), "SUCCESS");
    }
}
