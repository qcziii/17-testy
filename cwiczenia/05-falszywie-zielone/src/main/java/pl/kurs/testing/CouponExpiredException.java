package pl.kurs.testing;

public class CouponExpiredException extends RuntimeException {
    public CouponExpiredException(String code) {
        super("Kupon wygasł: " + code);
    }
}
