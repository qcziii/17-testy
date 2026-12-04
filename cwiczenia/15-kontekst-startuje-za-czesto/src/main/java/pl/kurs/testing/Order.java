package pl.kurs.testing;

/** Amounts in grosze. */
public record Order(long id, String email, String phone, long net, long gross, long shipping, boolean cancelled) {

    Order cancel() {
        return new Order(id, email, phone, net, gross, shipping, true);
    }
}
