package pl.kurs.testing;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(long id) {
        super("Nie ma zamówienia " + id);
    }
}
