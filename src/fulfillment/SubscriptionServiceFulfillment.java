package fulfillment;

import org.springframework.stereotype.Component;

/**
 * Concrete Strategy cho xử lý fulfillment của dịch vụ đăng ký (Subscription Service).
 * Đây là chiến lược mới được thêm vào để chứng minh hệ thống tuân thủ Open/Closed Principle (OCP).
 * Khi thêm chiến lược mới này, không cần chỉnh sửa bất kỳ dòng nào trong OrderFulfillmentService.java.
 * 
 * Được đánh dấu @Component để Spring tự động đăng ký vào ApplicationContext.
 */
@Component
public class SubscriptionServiceFulfillment implements FulfillmentStrategy {
    
    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Activating subscription service for customer: " + customer.getEmail());
        System.out.println("Setting up recurring billing cycle for subscription ID: " + item.getProductId());
        System.out.println("Sending welcome email with subscription details and access instructions");
        // Logic thực tế: Kích hoạt subscription, thiết lập billing cycle, gửi email chào mừng, v.v.
    }
    
    @Override
    public String getSupportedType() {
        return "SUBSCRIPTION_SERVICE";
    }
}
