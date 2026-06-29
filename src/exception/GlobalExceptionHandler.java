package exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global Exception Handler xử lý ngoại lệ tập trung cho toàn bộ hệ thống.
 * Sử dụng mô hình Aspect-Oriented Programming (AOP) thông qua @RestControllerAdvice.
 * 
 * Class này can thiệp vào toàn bộ các exception được throw từ các Controller,
 * giúp trả về thông báo lỗi đồng nhất và che giấu Stack Trace nhạy cảm.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý ngoại lệ DataIntegrityViolationException từ Spring Data JPA.
     * Ngoại lệ này xảy ra khi có vi phạm ràng buộc dữ liệu (ví dụ: UNIQUE constraint).
     * 
     * Phương thức này phân tích sâu xuống root cause để xác định cụ thể trường nào vi phạm,
     * sau đó trả về thông báo lỗi thân thiện với người dùng thay vì Stack Trace kỹ thuật.
     * 
     * @param ex Ngoại lệ DataIntegrityViolationException
     * @return ResponseEntity<ErrorResponse> với mã HTTP 409 Conflict
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String errorMessage = "Dữ liệu đã tồn tại trong hệ thống";
        
        // Phân tích sâu xuống root cause để xác định cụ thể trường trùng lặp
        if (ex.getRootCause() != null) {
            String rootMessage = ex.getRootCause().getMessage();
            
            if (rootMessage.contains("uk_user_email")) {
                errorMessage = "Email đã được sử dụng trên hệ thống.";
            } else if (rootMessage.contains("uk_user_username")) {
                errorMessage = "Tên tài khoản đã tồn tại.";
            }
        }

        ErrorResponse response = new ErrorResponse("DUPLICATE_DATA", errorMessage);
        
        // Trả về HTTP 409 Conflict để client biết đây là lỗi xung đột dữ liệu
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
}
