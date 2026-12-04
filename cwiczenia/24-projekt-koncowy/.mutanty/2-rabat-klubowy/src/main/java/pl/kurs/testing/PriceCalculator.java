package pl.kurs.testing;

/**
 * Rental price in grosze (1/100 PLN).
 * <ul>
 *   <li>days 1 and 2: full daily rate,</li>
 *   <li>from day 3 on: daily rate minus 20% (rounded down to whole grosze),</li>
 *   <li>club members: minus 10% of the total (rounded down),</li>
 *   <li>days &lt; 1 or rate &lt; 0: IllegalArgumentException.</li>
 * </ul>
 */
public class PriceCalculator {

    public long price(long dailyRate, int days, boolean member) {
        if (days < 1) {
            throw new IllegalArgumentException("days must be at least 1: " + days);
        }
        if (dailyRate < 0) {
            throw new IllegalArgumentException("daily rate must not be negative: " + dailyRate);
        }
        int fullDays = Math.min(days, 2);
        int discountedDays = days - fullDays;
        long total = fullDays * dailyRate + discountedDays * (dailyRate * 80 / 100);
        if (member) {
            total = total - dailyRate / 10;
        }
        return total;
    }
}
