package pl.kurs.testing;

public record PaymentResult(boolean success, String paymentId) {

    public static PaymentResult ok(String paymentId) {
        return new PaymentResult(true, paymentId);
    }

    public static PaymentResult declined() {
        return new PaymentResult(false, null);
    }
}
