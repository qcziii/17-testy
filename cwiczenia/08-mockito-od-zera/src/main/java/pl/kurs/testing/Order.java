package pl.kurs.testing;

import java.util.List;

public class Order {

    private Long id;
    private final String customerId;
    private final List<OrderLine> lines;
    private final long total;
    private OrderStatus status;
    private String paymentId;

    public Order(String customerId, List<OrderLine> lines, long total) {
        this.customerId = customerId;
        this.lines = List.copyOf(lines);
        this.total = total;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public List<OrderLine> getLines() { return lines; }
    public long getTotal() { return total; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
}
