package pl.kurs.testing;

import java.math.BigDecimal;

public record PriceResponse(BigDecimal amount, String currency) {
}
