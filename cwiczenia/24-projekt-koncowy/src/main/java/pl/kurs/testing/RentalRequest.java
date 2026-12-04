package pl.kurs.testing;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RentalRequest(@NotBlank String equipment, @NotBlank String customer,
                            @Min(1) @Max(30) int days, long dailyRate, boolean member) {
}
