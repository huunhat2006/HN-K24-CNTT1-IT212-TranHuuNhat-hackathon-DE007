package fulfillment;

import java.util.List;

/**
 * Model class đại diện cho một đơn hàng.
 */
public class Order {
    private Long id;
    private String status;
    private PaymentStatus paymentStatus;
    private List<OrderItem> items;
    private Long customerId;

    public Order() {
    }

    public Order(Long id, String status, PaymentStatus paymentStatus, List<OrderItem> items, Long customerId) {
        this.id = id;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.items = items;
        this.customerId = customerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
}
