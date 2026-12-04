package pl.kurs.testing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderRequest(@NotBlank String customer, @Positive long total) {
}
