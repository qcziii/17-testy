package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CouponLimitsCheck {

    static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    private final CouponService service = new CouponService(List.of(
            new Coupon("LATO10", 10, 5000, LocalDate.of(2026, 8, 31))));

    @Test
    @DisplayName("rabat nie przekracza limitu kuponu (50 zł)")
    void discountIsCapped() {
        assertEquals(95000, service.applyDiscount("LATO10", 100000, TODAY));
    }

    @Test
    @DisplayName("rabat równy limitowi jest naliczany w całości")
    void discountEqualToCap() {
        assertEquals(45000, service.applyDiscount("LATO10", 50000, TODAY));
    }
}
