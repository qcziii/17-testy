package pl.kurs.testing;

import org.springframework.stereotype.Component;

/** Talks to the external SMS gateway. Must never be called for real from tests. */
@Component
public class SmsClient {

    public void send(String phone, String text) {
        throw new IllegalStateException("Prawdziwy SMS w teście! Zastąp SmsClient mockiem.");
    }
}
