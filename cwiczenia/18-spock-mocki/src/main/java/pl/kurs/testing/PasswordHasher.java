package pl.kurs.testing;

public interface PasswordHasher {

    String hash(String rawPassword);
}
