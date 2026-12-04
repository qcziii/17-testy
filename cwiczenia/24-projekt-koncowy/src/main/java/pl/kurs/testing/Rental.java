package pl.kurs.testing;

import java.time.LocalDate;

public record Rental(Long id, String equipment, String customer, LocalDate rentedOn, LocalDate dueOn,
                     long price, LocalDate returnedOn) {
}
