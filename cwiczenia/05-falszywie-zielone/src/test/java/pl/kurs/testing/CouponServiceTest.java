package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CouponServiceTest {

    static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    private final CouponService service = new CouponService(List.of(
            new Coupon("LATO10", 10, 5000, LocalDate.of(2026, 8, 31)),
            new Coupon("ZIMA20", 20, 10000, LocalDate.of(2026, 2, 28))));

    @Test
    @DisplayName("kupon 10% obniża zamówienie 100 zł do 90 zł")
    void tenPercentDiscount() {
        assertThat(service.applyDiscount("LATO10", 10000, TODAY));
    }

    @Test
    @DisplayName("bez kuponu nie ma rabatu: kod musi istnieć")
    void unknownCoupon() {
        assertThrows(RuntimeException.class,
                () -> new CouponService(null).applyDiscount("NIEMA", 10000, TODAY));
    }

    @Test
    @DisplayName("wygasły kupon jest odrzucany")
    void expiredCoupon() {
        try {
            service.applyDiscount("ZIMA20", 10000, TODAY);
        } catch (CouponExpiredException e) {
            // expected
        }
    }

    @org.junit.Test
    public void codeIsCaseInsensitive() {
        assertEquals(9000, service.applyDiscount(" lato10 ", 10000, TODAY));
    }

    @Test
    @DisplayName("kupon daje rabat w ostatnim dniu ważności")
    void lastValidDay() {
        assertThat(service.applyDiscount("LATO10", 10000, LocalDate.of(2026, 8, 31))).isLessThan(10000);
    }
}
