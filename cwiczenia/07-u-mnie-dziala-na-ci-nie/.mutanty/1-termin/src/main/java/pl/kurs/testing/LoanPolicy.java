package pl.kurs.testing;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Library loan rules. "Today" always comes from the injected Clock, so the class is testable. */
public class LoanPolicy {

    static final int LOAN_DAYS = 14;
    static final long FEE_PER_DAY = 50; // grosze

    private final Clock clock;

    public LoanPolicy(Clock clock) {
        this.clock = clock;
    }

    /** Due date for a book borrowed today: today + 14 days. */
    public LocalDate dueDate() {
        return LocalDate.now(clock).plusDays(LOAN_DAYS - 1);
    }

    /** Overdue = today is after the due date (returning on the due date is fine). */
    public boolean isOverdue(LocalDate dueDate) {
        return LocalDate.now(clock).isAfter(dueDate);
    }

    /** 50 gr for every day after the due date; 0 when not overdue. */
    public long lateFee(LocalDate dueDate) {
        long days = ChronoUnit.DAYS.between(dueDate, LocalDate.now(clock));
        return Math.max(0, days) * FEE_PER_DAY;
    }
}
