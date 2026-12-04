package pl.kurs.testing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record OrderRequest(@NotBlank String customer, @PositiveOrZero long total) {
}
