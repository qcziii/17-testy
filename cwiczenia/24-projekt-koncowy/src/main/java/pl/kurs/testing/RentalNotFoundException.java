package pl.kurs.testing;

public class RentalNotFoundException extends RuntimeException {

    public RentalNotFoundException(long id) {
        super("Nie ma wypożyczenia " + id);
    }
}
