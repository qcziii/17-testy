package pl.kurs.testing;

import java.util.Locale;

public class RegistrationService {

    static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final MailSender mailSender;

    public RegistrationService(UserRepository users, PasswordHasher hasher, MailSender mailSender) {
        this.users = users;
        this.hasher = hasher;
        this.mailSender = mailSender;
    }

    public User register(String email, String name, String password) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Hasło musi mieć co najmniej " + MIN_PASSWORD_LENGTH + " znaków");
        }
        if (users.existsByEmail(normalized)) {
            throw new EmailTakenException(normalized);
        }
        User saved = users.save(new User(null, normalized, name, hasher.hash(password)));
        mailSender.sendWelcome(normalized, name);
        return saved;
    }
}
