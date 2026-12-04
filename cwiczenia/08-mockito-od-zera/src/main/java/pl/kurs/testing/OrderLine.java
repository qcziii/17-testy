package pl.kurs.testing;

/** Price in grosze. */
public record OrderLine(String product, int quantity, long unitPrice) {
}
