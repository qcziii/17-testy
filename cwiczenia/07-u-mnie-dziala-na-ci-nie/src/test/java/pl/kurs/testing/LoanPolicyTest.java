package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class LoanPolicyTest {

    @Test
    @DisplayName("termin zwrotu to dziś + 14 dni")
    void dueDateIsTwoWeeksFromToday() {
        LoanPolicy policy = new LoanPolicy(Clock.systemUTC());

        assertThat(policy.dueDate()).isEqualTo(LocalDate.now().plusDays(14));
    }

    @Test
    @DisplayName("3 dni spóźnienia to 1,50 zł kary")
    void feeForThreeDaysLate() {
        LoanPolicy policy = new LoanPolicy(Clock.systemDefaultZone());

        // written on 2025-03-04: the book was due on 2025-03-01
        assertThat(policy.lateFee(LocalDate.of(2025, 3, 1))).isEqualTo(150);
    }

    @Test
    @DisplayName("zwrot w dniu terminu to nie spóźnienie")
    void returnOnDueDateIsNotOverdue() {
        LoanPolicy policy = new LoanPolicy(Clock.systemDefaultZone());

        assertThat(policy.isOverdue(LocalDate.of(2025, 3, 4))).isFalse();
        assertThat(policy.lateFee(LocalDate.of(2025, 3, 4))).isZero();
    }
}
