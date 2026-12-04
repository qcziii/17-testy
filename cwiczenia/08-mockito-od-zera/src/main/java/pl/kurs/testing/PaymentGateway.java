package pl.kurs.testing;

/** External payment provider (in production: an HTTP client). */
public interface PaymentGateway {

    PaymentResult charge(String customerId, long amount);

    void refund(String paymentId);
}
