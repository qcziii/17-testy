package pl.kurs.testing;

import java.util.List;

public class OrderService {

    private final OrderRepository repository;
    private final PaymentGateway paymentGateway;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository repository, PaymentGateway paymentGateway, NotificationSender notificationSender) {
        this.repository = repository;
        this.paymentGateway = paymentGateway;
        this.notificationSender = notificationSender;
    }

    public Order placeOrder(String customerId, List<OrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Zamówienie musi mieć co najmniej jedną pozycję");
        }
        long total = lines.stream().mapToLong(l -> l.unitPrice() * l.quantity()).sum();
        PaymentResult payment = paymentGateway.charge(customerId, total);

        Order order = new Order(customerId, lines, total);
        if (!payment.success()) {
            order.setStatus(OrderStatus.REJECTED);
            Order rejected = repository.save(order);
            notificationSender.orderConfirmed(customerId, rejected.getId());
            return rejected;
        }
        order.setStatus(OrderStatus.PAID);
        order.setPaymentId(payment.paymentId());
        Order saved = repository.save(order);
        notificationSender.orderConfirmed(customerId, saved.getId());
        return saved;
    }

    public void cancel(long orderId) {
        Order order = repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if (order.getStatus() != OrderStatus.PAID) {
            throw new IllegalStateException("Można anulować tylko opłacone zamówienie, a to ma status " + order.getStatus());
        }
        paymentGateway.refund(order.getPaymentId());
        order.setStatus(OrderStatus.CANCELLED);
        repository.save(order);
        notificationSender.orderCancelled(order.getCustomerId(), order.getId());
    }
}
