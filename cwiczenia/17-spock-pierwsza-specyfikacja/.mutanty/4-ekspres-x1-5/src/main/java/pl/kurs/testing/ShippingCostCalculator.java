package pl.kurs.testing;

/** Shipping cost in grosze. The rules are in ZADANIE.md. */
public class ShippingCostCalculator {

    static final long FREE_SHIPPING_FROM = 20000;

    public long cost(int grams, boolean express, long orderValue) {
        if (grams <= 0) {
            throw new IllegalArgumentException("Waga musi być dodatnia");
        }
        if (grams > 20000) {
            throw new IllegalArgumentException("Paczka za ciężka: maksymalnie 20 kg");
        }
        long standard;
        if (grams <= 1000) {
            standard = 999;
        } else if (grams <= 5000) {
            standard = 1499;
        } else {
            standard = 2499;
        }
        if (express) {
            return standard * 3 / 2;
        }
        return orderValue >= FREE_SHIPPING_FROM ? 0 : standard;
    }
}
