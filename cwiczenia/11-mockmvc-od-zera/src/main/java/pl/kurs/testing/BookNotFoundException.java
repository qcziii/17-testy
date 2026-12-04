package pl.kurs.testing;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(long id) {
        super("Nie ma książki o id " + id);
    }
}
