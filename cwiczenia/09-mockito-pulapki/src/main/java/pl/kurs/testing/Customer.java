package pl.kurs.testing;

/** unpaidAmount in grosze. */
public record Customer(long id, String name, String email, long unpaidAmount, boolean vip) {
}
