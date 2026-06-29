package fulfillment;

import org.springframework.stereotype.Component;

/**
 * Concrete Strategy cho xử lý fulfillment của sản phẩm vật lý tiêu chuẩn (Physical Standard).
 * Được đánh dấu @Component để Spring tự động đăng ký vào ApplicationContext.
 */
@Component
public class PhysicalStandardFulfillment implements FulfillmentStrategy {
    
    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Generating shipping label for standard delivery...");
        System.out.println("Deducting inventory in warehouse for item: " + item.getProductId());
        // Logic thực tế: Tạo vận đơn, trừ kho, thông báo kho hàng, v.v.
    }
    
    @Override
    public String getSupportedType() {
        return "PHYSICAL_STANDARD";
    }
}
