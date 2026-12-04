package pl.kurs.testing;

public class EmailTakenException extends RuntimeException {
    public EmailTakenException(String email) {
        super("E-mail zajęty: " + email);
    }
}
