BÁO CÁO BÀI LÀM HACKATHON AI - EDUMENTOR PLATFORM

Họ và tên: Trần Hữu Nhật
Lớp: CNTT1
Mã đề: DE007

MỤC TIÊU KỸ THUẬT
Hệ thống ứng dụng các giải pháp công nghệ và kiến trúc tiên tiến nhằm giải quyết triệt để các bài toán đặt ra:

Kiến trúc Phần mềm (Phần 1): Áp dụng cấu trúc hướng đối tượng linh hoạt, kết hợp cụ thể Strategy Pattern và Factory Pattern để cô lập logic xử lý đơn hàng (Fulfillment). Giúp hệ thống tuân thủ nghiêm ngặt nguyên lý Open/Closed Principle (OCP) trong SOLID.

Quản lý ngoại lệ tập trung (Phần 2): Sử dụng kiến trúc cơ chế ngoại lệ của Spring Boot thông qua AOP (Aspect-Oriented Programming) với @RestControllerAdvice và @ExceptionHandler. Điều này giúp chuẩn hóa dữ liệu lỗi trả về Client, che giấu Stack Trace nhạy cảm của Database, tăng tính bảo mật.

Thiết kế Hệ thống & Cơ sở dữ liệu (Phần 3): Xây dựng hệ thống Monolithic dựa trên hệ sinh thái Spring Boot (Java 17+) kết hợp với cơ sở dữ liệu quan hệ MySQL 8.0. Thiết kế chuẩn hóa cơ sở dữ liệu bậc 3 (3NF) để xử lý quan hệ giữa Mentor và Kỹ năng, đồng thời cấu hình mức độ cô lập Transaction Serializable hoặc kết hợp Pessimistic Locking để giải quyết triệt để lỗi "Double Booking".

PHẦN 1: TÁI CẤU TRÚC HỆ THỐNG ĐỂ DỄ MỞ RỘNG (FULFILLMENT)
1. Lịch sử Prompt (Prompt Chain)
   Prompt 1 (Khởi tạo chiến lược): > "Tôi có một đoạn mã nguồn Java xử lý OrderFulfillmentService sử dụng các câu lệnh if-else để phân loại sản phẩm như DIGITAL_COURSE, PHYSICAL_STANDARD, PHYSICAL_FRAGILE. Hiện tại nó đang vi phạm nguyên lý Open/Closed Principle. Hãy phân tích lỗi và đề xuất một Design Pattern phù hợp để khi thêm loại sản phẩm mới như SUBSCRIPTION_SERVICE tôi không cần sửa code cũ."

Prompt 2 (Tối ưu hóa và Đóng gói Factory):

"Mã nguồn tách Strategy rất tốt. Tuy nhiên việc khởi tạo các Strategy vẫn đang thủ công. Hãy giúp tôi viết thêm một FulfillmentStrategyFactory kết hợp với Spring Dependency Injection để tự động đăng ký các Strategy vào một Map dựa trên Product Type, tránh việc dùng if-else trong Factory."

2. Phân tích lỗi AI trong lần sinh code đầu tiên
   Điểm chưa tối ưu: Ở lần sinh code đầu tiên, AI đã đề xuất Strategy Pattern rất chuẩn xác nhưng lại tạo ra một class FulfillmentStrategyFactory sử dụng câu lệnh switch-case thủ công để new các đối tượng Strategy.

Cách khắc phục: Tôi đã yêu cầu AI tận dụng cơ chế Dependency Injection của Spring. Bằng cách tiêm một Map<String, FulfillmentStrategy> vào Factory, Spring Boot sẽ tự động map Bean Name hoặc cấu hình định danh cấu trúc, loại bỏ hoàn toàn các câu lệnh rẽ nhánh if-else hay switch-case trong toàn bộ hệ thống.

3. Mã nguồn giải pháp sau tái cấu trúc
   Toàn bộ mã nguồn mới được bóc tách khoa học như sau tại package src/fulfillment/:

Giao diện Chiến lược (Strategy Interface) - FulfillmentStrategy.java
Java
package fulfillment;

/**
* Strategy Interface cho việc xử lý fulfillment của các loại sản phẩm khác nhau.
* Áp dụng Strategy Pattern để tuân thủ Open/Closed Principle (OCP).
  */
  public interface FulfillmentStrategy {

  /**
   * Xử lý fulfillment cho một item trong đơn hàng.
   * * @param item Item cần xử lý fulfillment
   * @param customer Khách hàng đặt đơn hàng
     */
     void fulfill(OrderItem item, User customer);

  /**
   * Trả về loại sản phẩm mà chiến lược này hỗ trợ.
   * Sử dụng làm key trong Map của FulfillmentStrategyFactory.
   * * @return String loại sản phẩm (ví dụ: "DIGITAL_COURSE", "PHYSICAL_STANDARD", "SUBSCRIPTION_SERVICE")
       */
       String getSupportedType();
       }
       Các lớp hiện thực Chiến lược cụ thể (Concrete Strategies)
       DigitalCourseFulfillment.java
       Java
       package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class DigitalCourseFulfillment implements FulfillmentStrategy {
@Override
public void fulfill(OrderItem item, User customer) {
System.out.println("Granting access to course ID: " + item.getProductId());
System.out.println("Sending email with login credentials to " + customer.getEmail());
}

    @Override
    public String getSupportedType() {
        return "DIGITAL_COURSE";
    }
}
PhysicalStandardFulfillment.java
Java
package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class PhysicalStandardFulfillment implements FulfillmentStrategy {
@Override
public void fulfill(OrderItem item, User customer) {
System.out.println("Generating shipping label for standard delivery...");
System.out.println("Deducting inventory in warehouse for item: " + item.getProductId());
}

    @Override
    public String getSupportedType() {
        return "PHYSICAL_STANDARD";
    }
}
SubscriptionServiceFulfillment.java (Chiến lược đột phá - Thêm mới hoàn toàn để chứng minh OCP)
Java
package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class SubscriptionServiceFulfillment implements FulfillmentStrategy {
@Override
public void fulfill(OrderItem item, User customer) {
System.out.println("Activating subscription service for customer: " + customer.getEmail());
System.out.println("Setting up recurring billing cycle for subscription ID: " + item.getProductId());
System.out.println("Sending welcome email with subscription details and access instructions");
}

    @Override
    public String getSupportedType() {
        return "SUBSCRIPTION_SERVICE";
    }
}
Lớp Nhà máy đăng ký tự động (Strategy Factory) - FulfillmentStrategyFactory.java
Java
package fulfillment;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class FulfillmentStrategyFactory {

    private final Map<String, FulfillmentStrategy> strategyMap;

    // Spring tự động thu thập tất cả các Bean triển khai giao diện FulfillmentStrategy cho vào List
    public FulfillmentStrategyFactory(List<FulfillmentStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                    FulfillmentStrategy::getSupportedType, 
                    Function.identity()
                ));
    }

    public Optional<FulfillmentStrategy> getStrategy(String type) {
        return Optional.ofNullable(strategyMap.get(type));
    }
}
Lớp dịch vụ cốt lõi sau khi tinh gọn - OrderFulfillmentService.java
Java
package fulfillment;

import org.springframework.stereotype.Service;

@Service
public class OrderFulfillmentService {

    private final FulfillmentStrategyFactory strategyFactory;

    public OrderFulfillmentService(FulfillmentStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    public FulfillmentResult processOrder(Order order, User customer) {
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("Order is not paid yet");
        }

        for (OrderItem item : order.getItems()) {
            String type = item.getProductType();
            
            // Sử dụng Factory để lấy chiến lược phù hợp - KHÔNG DÙNG if-else/switch-case
            FulfillmentStrategy strategy = strategyFactory.getStrategy(type)
                    .orElseThrow(() -> new IllegalArgumentException(
                        "Product type not supported for fulfillment: " + type
                    ));
            
            // Thực thi xử lý đa hình linh hoạt
            strategy.fulfill(item, customer);
        }

        order.setStatus("FULFILLED");
        return new FulfillmentResult(order.getId(), "SUCCESS");
    }
}
PHẦN 2: DEBUGGING BẢO MẬT VÀ XỬ LÝ LỖI HỆ THỐNG
1. Phân tích nguyên nhân gốc rễ (Root Cause Analysis)
   Khi Spring Data JPA thực thi userRepository.save(newUser), Hibernate sẽ tạo câu lệnh INSERT xuống MySQL.

Do trường email và username có ràng buộc UNIQUE, MySQL sẽ chặn hành động chèn dữ liệu trùng lặp và quăng ra lỗi java.sql.SQLIntegrityConstraintViolationException.

Hibernate bắt lỗi này và bọc lại thành org.hibernate.exception.ConstraintViolationException, sau đó Spring tiếp tục dịch (translate) nó thành ngoại lệ chung của tầng Data Access là org.springframework.dao.DataIntegrityViolationException.

Vì tầng Service không chủ động bắt lỗi này, nó đã lan truyền (bubble up) thẳng lên Tomcat Server, dẫn đến việc sinh ra phản hồi mặc định HTTP 500 kèm toàn bộ Stack trace chứa thông tin nhạy cảm của cấu trúc DB cơ sở.

2. Tại sao không nên dùng try-catch tại từng hàm save() ở tầng Service?
   Vi phạm nguyên lý DRY (Don't Repeat Yourself): Hệ thống sẽ có hàng trăm hàm tạo mới hoặc cập nhật dữ liệu. Việc copy-paste các khối try-catch tương tự nhau gây phình to mã nguồn, khó bảo trì.

Phân tách trách nhiệm sai (Separation of Concerns): Tầng Service chỉ nên tập trung xử lý các nghiệp vụ logic của hệ thống, không nên kiêm nhiệm cả việc cấu trúc định dạng dữ liệu phản hồi (JSON Error Response) cho Client.

3. Lịch sử Prompt (Prompt Chain)
   Prompt 1 (Khắc phục lỗi tập trung):

"Hệ thống Spring Boot của tôi bị lỗi DataIntegrityViolationException (trùng lặp Unique Key MySQL) gây sập web ra lỗi 500. Hãy hướng dẫn tôi tạo một bộ xử lý lỗi tập trung bằng @RestControllerAdvice và @ExceptionHandler để trả về mã lỗi HTTP 400 hoặc 409 định dạng JSON cố định."

4. Giải pháp triển khai Global Exception Handler tại package src/exception/
   Cấu trúc JSON lỗi đồng nhất - ErrorResponse.java
   Java
   package exception;

public class ErrorResponse {
private String error;
private String message;

    public ErrorResponse() {}

    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }
    
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
Lớp cấu hình can thiệp Aspect-Oriented toàn hệ thống - GlobalExceptionHandler.java
Java
package exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String errorMessage = "Dữ liệu đã tồn tại trong hệ thống";
        
        // Phân tích sâu xuống root cause để xác định cụ thể trường trùng lặp bảo mật
        if (ex.getRootCause() != null) {
            String rootMessage = ex.getRootCause().getMessage();
            
            if (rootMessage.contains("uk_user_email")) {
                errorMessage = "Email đã được sử dụng trên hệ thống.";
            } else if (rootMessage.contains("uk_user_username")) {
                errorMessage = "Tên tài khoản đã tồn tại.";
            }
        }

        ErrorResponse response = new ErrorResponse("DUPLICATE_DATA", errorMessage);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT); // Trả về HTTP 409 Conflict công khai
    }
}
PHẦN 3: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG VỚI AI
Nhiệm vụ 1: Đề xuất Giải pháp Công nghệ (Tech Stack)
Prompt đã sử dụng: > "Hãy đóng vai là một Chuyên viên phân tích hệ thống (System Analyst). Đề xuất một bộ Tech Stack chi tiết cho ứng dụng Monolithic Java Web mang tên 'EduMentor Platform' với các tính năng: phân quyền Role, quản lý khóa học/kỹ năng tìm kiếm động, và đặt lịch 1-on-1 chống Double Booking. Giải thích lý do lựa chọn một cách thuyết phục cho khách hàng."

Tóm tắt giải pháp công nghệ:
Backend: Java 17 + Spring Boot 3.x (Spring Security, Spring Data JPA).

Database: MySQL 8.0 (Xử lý các quan hệ quan trọng).

Caching & Full-text Search: Redis (cho quản lý phiên, lưu trữ tìm kiếm động tạm thời) kết hợp tối ưu cơ chế Indexing tích hợp của MySQL.

Biện luận thuyết phục khách hàng & Phản biện:
Lý do: Cấu trúc Monolithic giúp tiết kiệm tối đa chi phí vận hành ban đầu, tăng tốc độ triển khai MVP. Spring Security xử lý phân quyền Role chặt chẽ.

Phản biện cá nhân: Để tránh nhược điểm của kiến trúc nguyên khối truyền thống khi hệ thống tăng trưởng quy mô (nhất là luồng Đặt lịch tăng tải đột biến), dự án cần áp dụng mô hình Modular Monolith ngay từ đầu. Tách biệt mã nguồn rõ ràng theo ranh giới nghiệp vụ (Bounded Context) để sẵn sàng dịch chuyển mượt mà sang kiến trúc hệ thống Microservices khi cần thiết.

Nhiệm vụ 2: Phân tích Thực thể (Entity Analysis)
Prompt đã sử dụng:

"Hãy phân tích nghiệp vụ hệ thống EduMentor Platform và bóc tách các thực thể (Entities) cốt lõi của Database kèm các thuộc tính quan trọng. Lưu ý yêu cầu khắt khe từ khách hàng: Phần Kỹ năng (Skills/Tags) của Mentor không được phép dùng mảng để lưu trực tiếp, mà phải thiết kế chuẩn hóa quan hệ."

Danh sách các Thực thể (Entities) và Thuộc tính:
USER (Người dùng): id (PK), username (UK), email (UK), password, role, created_at, updated_at.

MENTOR_PROFILE (Hồ sơ Mentor): id (PK), user_id (FK), bio, experience_years, hourly_rate, rating_avg, total_sessions, is_available, created_at, updated_at.

SKILL (Kỹ năng độc lập): id (PK), name (UK), description, category, created_at.

MENTOR_SKILL (Bảng trung gian chuẩn hóa quan hệ nhiều - nhiều): mentor_id (PK, FK), skill_id (PK, FK), years_of_experience, proficiency_level.

COURSE (Khóa học): id (PK), title, description, mentor_id (FK), price, duration_hours, level, is_published, created_at, updated_at.

BOOKING (Đặt lịch học 1-on-1): id (PK), student_id (FK), mentor_id (FK), start_time, end_time, status, notes, meeting_link, created_at, updated_at.

Nhiệm vụ 3: Thiết kế Sơ đồ quan hệ thực thể (ERD)
Prompt đã sử dụng:

"Dựa trên các thực thể đã chốt ở trên, hãy tạo ra đoạn mã vẽ sơ đồ quan hệ thực thể (ERD) sử dụng cú pháp Mermaid để tôi có thể render hình ảnh trực quan."

Prompt sửa đổi cú pháp lỗi:

"Mã Mermaid bị lỗi phân tích cú pháp (Parse Error) do không cho phép dùng dấu phẩy , bên trong khai báo kích thước thuộc tính như Decimal(10,2). Hãy sửa lại toàn bộ cú pháp kiểu dữ liệu sang dấu gạch dưới (Decimal_10_2) và sửa ký tự mũi tên Unicode sang mã ký tự tiêu chuẩn -> để tương thích hoàn toàn."

Đoạn mã Mermaid đã sửa lỗi và tối ưu hóa hoàn chỉnh:
Đoạn mã
erDiagram
USER ||--o| MENTOR_PROFILE : "has"
USER ||--o{ BOOKING : "places (as student)"
MENTOR_PROFILE ||--o{ BOOKING : "receives (as mentor)"
MENTOR_PROFILE ||--o{ COURSE : "creates"
MENTOR_PROFILE ||--o{ MENTOR_SKILL : "possesses"
SKILL ||--o{ MENTOR_SKILL : "belongs to"

    USER {
        Long id PK
        String username UK "Unique"
        String email UK "Unique"
        String password "BCrypt Hashed"
        String role "ENUM: STUDENT, MENTOR, ADMIN"
        Timestamp created_at
        Timestamp updated_at
    }

    MENTOR_PROFILE {
        Long id PK
        Long user_id FK "-> USER.id, Unique"
        Text bio
        Integer experience_years
        Decimal_10_2 hourly_rate
        Decimal_3_2 rating_avg
        Integer total_sessions
        Boolean is_available
        Timestamp created_at
        Timestamp updated_at
    }

    SKILL {
        Long id PK
        String name UK "Unique"
        Text description
        String category
        Timestamp created_at
    }

    MENTOR_SKILL {
        Long mentor_id PK, FK "-> MENTOR_PROFILE.id"
        Long skill_id PK, FK "-> SKILL.id"
        Integer years_of_experience
        String proficiency_level "ENUM: BEGINNER..EXPERT"
    }

    COURSE {
        Long id PK
        String title
        Text description
        Long mentor_id FK "-> MENTOR_PROFILE.id"
        Decimal_10_2 price
        Integer duration_hours
        String level "ENUM: BEGINNER..ADVANCED"
        Boolean is_published
        Timestamp created_at
        Timestamp updated_at
    }

    BOOKING {
        Long id PK
        Long student_id FK "-> USER.id"
        Long mentor_id FK "-> MENTOR_PROFILE.id"
        Timestamp start_time
        Timestamp end_time
        String status "ENUM: PENDING, CONFIRMED, CANCELLED, COMPLETED"
        Text notes
        String meeting_link
        Timestamp created_at
        Timestamp updated_at
    }
Bản giải thích giải pháp kỹ thuật chống "Double Booking"
Để giải quyết triệt để bài toán hai học viên đồng thời đặt thành công cùng một khung giờ của một Mentor (Race Condition), hệ thống thiết lập giải pháp khóa tại tầng Service:

Java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT b FROM Booking b WHERE b.mentor.id = :mentorId AND b.status = 'CONFIRMED' AND (:start < b.endTime AND :end > b.startTime)")
List<Booking> findOverlappingBookings(Long mentorId, LocalDateTime start, LocalDateTime end);
Nguyên lý vận hành: Cơ chế Pessimistic Locking (Khóa bi quan) sẽ can thiệp vào câu lệnh biên dịch của MySQL, sinh ra mệnh đề SELECT ... FOR UPDATE. Khi học viên thứ nhất thực hiện kiểm tra lịch trùng, các dòng dữ liệu liên quan sẽ bị khóa tạm thời. Yêu cầu đồng thời từ học viên thứ hai bắt buộc phải xếp hàng chờ cho đến khi Transaction trước hoàn tất (Commit/Rollback), ngăn chặn hoàn toàn việc ghi đè dữ liệu trùng lặp lịch.

(Hình ảnh sơ đồ kết xuất thành công từ đoạn mã Mermaid chuẩn hóa ở trên đã được lưu trữ tại đường dẫn quy định: docs/erd_diagram.png)