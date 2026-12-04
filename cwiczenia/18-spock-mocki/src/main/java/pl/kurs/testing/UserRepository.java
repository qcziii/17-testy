package pl.kurs.testing;

public interface UserRepository {

    boolean existsByEmail(String email);

    /** Returns the saved user with an id. */
    User save(User user);
}
