package pl.kurs.testing;

public class UnknownCouponException extends RuntimeException {
    public UnknownCouponException(String code) {
        super("Nieznany kupon: " + code);
    }
}
