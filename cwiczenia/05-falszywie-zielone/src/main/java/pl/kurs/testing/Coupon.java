package pl.kurs.testing;

import java.time.LocalDate;

/**
 * A discount coupon. Amounts in grosze.
 *
 * @param percent     discount in percent
 * @param maxDiscount the discount is never bigger than this
 * @param validUntil  last day on which the coupon can be used (inclusive)
 */
public record Coupon(String code, int percent, long maxDiscount, LocalDate validUntil) {
}
