package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.DayOfWeek;
import java.util.List;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.TUESDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TicketPricingTest {

    private final TicketPricing pricing = new TicketPricing();

    @ParameterizedTest(name = "wiek {0}: {1} gr")
    @DisplayName("ceny w poniedziałek")
    @CsvSource({
            "0, 0",
            "6, 0",
            "7, 0",
            "12, 2000",
            "17, 2000",
            "18, 4000",
            "64, 4000",
            "65, 2800",
            "80, 2800"
    })
    void mondayPrices(int age, long expected) {
        assertThat(pricing.price(age, MONDAY)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "wiek {0} we wtorek: {1} gr")
    @DisplayName("ceny we wtorek")
    @CsvSource({
            "30, 3000",
            "12, 2000",
            "70, 1800"
    })
    void tuesdayPrices(int age, long expected) {
        assertThat(pricing.price(age, TUESDAY)).isEqualTo(expected);
    }

    @Test
    @DisplayName("ujemny wiek jest odrzucany")
    void negativeAge() {
        assertThatThrownBy(() -> pricing.price(-1, MONDAY)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("rodzina 2+2 (w tym przedszkolak) ma 15% zniżki")
    void familyWithPreschooler() {
        // 4000 + 4000 + 0 + 2000 = 10000, -15% = 8500
        assertThat(pricing.groupPrice(List.of(40, 38, 5, 10), MONDAY)).isEqualTo(8500);
    }

    @Test
    @DisplayName("rodzina 2+2 uczniów we wtorek")
    void familyOnTuesday() {
        // 3000 + 3000 + 2000 + 2000 = 10000, -15% = 8500
        assertThat(pricing.groupPrice(List.of(40, 38, 10, 12), DayOfWeek.TUESDAY)).isEqualTo(8500);
    }

    @Test
    @DisplayName("jeden dorosły z dziećmi to nie rodzina 2+2")
    void oneAdultIsNotFamily() {
        assertThat(pricing.groupPrice(List.of(40, 10, 12), MONDAY)).isEqualTo(8000);
    }
}
