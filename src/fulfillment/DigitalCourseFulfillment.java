package fulfillment;

import org.springframework.stereotype.Component;

/**
 * Concrete Strategy cho xử lý fulfillment của khóa học số (Digital Course).
 * Được đánh dấu @Component để Spring tự động đăng ký vào ApplicationContext.
 */
@Component
public class DigitalCourseFulfillment implements FulfillmentStrategy {
    
    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Granting access to course ID: " + item.getProductId());
        System.out.println("Sending email with login credentials to " + customer.getEmail());
        // Logic thực tế: Cập nhật quyền truy cập trong database, gửi email, v.v.
    }
    
    @Override
    public String getSupportedType() {
        return "DIGITAL_COURSE";
    }
}
