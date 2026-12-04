package pl.kurs.testing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Converts PLN to other currencies. In production the rates would come from an external API. */
@Component
public class CurrencyConverter {

    private static final Map<String, BigDecimal> RATES = Map.of("EUR", new BigDecimal("4.25"), "USD", new BigDecimal("3.90"));

    public BigDecimal fromPln(BigDecimal amount, String currency) {
        BigDecimal rate = RATES.get(currency);
        if (rate == null) {
            throw new IllegalArgumentException("Nieznana waluta " + currency);
        }
        return amount.divide(rate, 2, RoundingMode.HALF_UP);
    }
}
