package pl.kurs.testing;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService {

    static final long SHIPPING = 1500;

    private final OrderRepository orders;
    private final EmailClient email;
    private final SmsClient sms;
    private final ShopProperties properties;

    public OrderService(OrderRepository orders, EmailClient email, SmsClient sms, ShopProperties properties) {
        this.orders = orders;
        this.email = email;
        this.sms = sms;
        this.properties = properties;
    }

    /** gross = net + VAT; shipping 15 zł, free when gross >= shop.free-shipping-from. Sends an e-mail. */
    public Order place(String emailAddress, String phone, long net) {
        long gross = net + Math.round(net * properties.vatPercent() / 100.0);
        long shipping = gross >= properties.freeShippingFrom() ? 0 : SHIPPING;
        Order order = orders.save(new Order(orders.nextId(), emailAddress, phone, net, gross, shipping, false));
        email.send(emailAddress, "Dziękujemy za zamówienie nr " + order.id());
        return order;
    }

    /** Cancels the order and notifies the customer by e-mail AND by SMS. */
    public Order cancel(long id) {
        Order order = orders.findById(id).orElseThrow(() -> new NoSuchElementException("Nie ma zamówienia " + id));
        Order cancelled = orders.save(order.cancel());
        email.send(order.email(), "Zamówienie nr " + id + " anulowane");
        sms.send(order.phone(), "Zamowienie " + id + " anulowane");
        return cancelled;
    }

    public List<Order> all() {
        return orders.findAll();
    }
}
