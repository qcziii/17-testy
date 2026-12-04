package pl.kurs.testing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Production sends e-mails; here we only log. */
@Component
public class LoggingNotifier implements Notifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotifier.class);

    @Override
    public void rentalConfirmed(Rental rental) {
        log.info("Rental confirmed: {}", rental);
    }
}
