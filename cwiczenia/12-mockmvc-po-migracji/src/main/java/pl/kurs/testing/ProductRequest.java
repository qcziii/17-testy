package pl.kurs.testing;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductRequest(@NotBlank String name, @NotNull @DecimalMin("0.01") BigDecimal price, LocalDate availableFrom) {
}
