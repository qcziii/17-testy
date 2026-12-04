package pl.kurs.testing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Product(Long id, String name, BigDecimal price, @com.fasterxml.jackson.annotation.JsonIgnore LocalDate availableFrom) {
}
