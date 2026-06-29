package exception;

/**
 * DTO đại diện cho cấu trúc dữ liệu lỗi JSON đồng nhất trả về cho client.
 * Được sử dụng bởi GlobalExceptionHandler để trả về thông báo lỗi chuẩn hóa.
 */
public class ErrorResponse {
    private String error;
    private String message;

    public ErrorResponse() {
    }

    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
