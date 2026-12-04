package pl.kurs.testing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Product(Long id, String name, BigDecimal price, LocalDate availableFrom) {
}
