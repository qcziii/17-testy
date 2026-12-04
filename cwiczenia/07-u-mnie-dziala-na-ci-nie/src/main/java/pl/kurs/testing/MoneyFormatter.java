package pl.kurs.testing;

import java.util.Locale;

public class MoneyFormatter {

    /** 1250 gr -> "12,50" for Polish, "12.50" for English: the separator depends on the given locale. */
    public String format(long grosze, Locale locale) {
        return String.format(locale, "%.2f", grosze / 100.0);
    }
}
