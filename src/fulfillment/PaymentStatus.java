package fulfillment;

/**
 * Enum đại diện cho trạng thái thanh toán của đơn hàng.
 */
public enum PaymentStatus {
    PENDING,
    PAID,
    FAILED,
    REFUNDED
}
