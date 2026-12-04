package pl.kurs.testing;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CouponService {

    private final Map<String, Coupon> coupons = new HashMap<>();

    public CouponService(Collection<Coupon> coupons) {
        for (Coupon coupon : coupons) {
            this.coupons.put(normalize(coupon.code()), coupon);
        }
    }

    /** Codes are case-insensitive and surrounding spaces are ignored: " lato10 " = "LATO10". */
    public static String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Order total after the discount (grosze). The discount is rounded down to a whole grosz
     * and is never bigger than coupon.maxDiscount().
     */
    public long applyDiscount(String code, long orderTotal, LocalDate today) {
        Coupon coupon = coupons.get(normalize(code));
        if (coupon == null) {
            throw new UnknownCouponException(code);
        }
        if (!today.isBefore(coupon.validUntil())) {
            throw new CouponExpiredException(code);
        }
        long discount = orderTotal * coupon.percent() / 100;
        return orderTotal - Math.min(discount, coupon.maxDiscount());
    }
}
