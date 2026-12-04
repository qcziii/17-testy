package pl.kurs.testing;

import org.springframework.stereotype.Component;

/** Talks to the external e-mail provider. Must never be called for real from tests. */
@Component
public class EmailClient {

    public void send(String to, String text) {
        throw new IllegalStateException("Prawdziwy mail w teście! Zastąp EmailClient mockiem.");
    }
}
