package fulfillment;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory class quản lý tất cả các chiến lược fulfillment.
 * Sử dụng Spring Dependency Injection để tự động thu thập tất cả các bean 
 * triển khai interface FulfillmentStrategy vào một Map.
 * 
 * Cơ chế này loại bỏ hoàn toàn các câu lệnh if-else hay switch-case thủ công,
 * giúp hệ thống dễ dàng mở rộng bằng cách thêm chiến lược mới mà không cần sửa đổi code.
 */
@Component
public class FulfillmentStrategyFactory {

    private final Map<String, FulfillmentStrategy> strategyMap;

    /**
     * Constructor Injection - Spring tự động thu thập tất cả các Bean 
     * triển khai giao diện FulfillmentStrategy và inject vào List.
     * Sau đó chuyển đổi List thành Map với key là loại sản phẩm (getSupportedType).
     * 
     * @param strategies Danh sách tất cả các chiến lược được Spring tự động phát hiện
     */
    public FulfillmentStrategyFactory(List<FulfillmentStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                    FulfillmentStrategy::getSupportedType, 
                    Function.identity()
                ));
    }

    /**
     * Lấy chiến lược fulfillment tương ứng với loại sản phẩm.
     * 
     * @param type Loại sản phẩm (ví dụ: "DIGITAL_COURSE", "PHYSICAL_STANDARD", "SUBSCRIPTION_SERVICE")
     * @return Optional chứa chiến lược tương ứng, hoặc Optional.empty() nếu không tìm thấy
     */
    public Optional<FulfillmentStrategy> getStrategy(String type) {
        return Optional.ofNullable(strategyMap.get(type));
    }
}
