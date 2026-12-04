package pl.kurs.testing;

/** One line of the cart; price in grosze. */
public record CartItem(String product, int quantity, long unitPrice) {

    public long total() {
        return unitPrice * quantity;
    }
}
