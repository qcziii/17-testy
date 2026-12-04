package pl.kurs.testing;

/** Sends e-mails to customers (in production: an SMTP client). */
public interface NotificationSender {

    void orderConfirmed(String customerId, Long orderId);

    void orderCancelled(String customerId, Long orderId);
}
