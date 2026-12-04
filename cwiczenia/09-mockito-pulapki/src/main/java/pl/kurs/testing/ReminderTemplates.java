package pl.kurs.testing;

import java.util.Locale;

/** Texts of reminder e-mails. A real class with logic (not an interface). */
public class ReminderTemplates {

    public String subject(Customer customer) {
        return "Przypomnienie o płatności";
    }

    public String body(Customer customer, long amount) {
        return String.format(Locale.of("pl", "PL"), "Dzień dobry %s, prosimy o zapłatę %.2f zł.",
                customer.name(), amount / 100.0);
    }
}
