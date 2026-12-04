package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Reference test written from the specification in ZADANIE.md. Do not change it. */
class TicketPricingReferenceTest {

    private final TicketPricing pricing = new TicketPricing();

    @ParameterizedTest(name = "wiek {0}, {1}: {2} gr")
    @DisplayName("bilet pojedynczy")
    @CsvSource({
            "6, MONDAY, 0", "7, MONDAY, 2000", "17, MONDAY, 2000", "18, MONDAY, 4000",
            "64, MONDAY, 4000", "65, MONDAY, 2800", "66, MONDAY, 2800",
            "30, TUESDAY, 3000", "65, TUESDAY, 2800", "10, TUESDAY, 2000", "5, TUESDAY, 0"
    })
    void single(int age, DayOfWeek day, long expected) {
        assertThat(pricing.price(age, day)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}, {1}: {2} gr")
    @DisplayName("grupa")
    @CsvSource(delimiter = ';', value = {
            "40,38,5,10; MONDAY; 8500",
            "40,38,3,5; MONDAY; 6800",
            "40,38,10; MONDAY; 10000",
            "40,10,12; MONDAY; 8000",
            "40,38,10,12; TUESDAY; 8500",
            "70,68,10,12; MONDAY; 8160"
    })
    void group(String ages, DayOfWeek day, long expected) {
        List<Integer> list = Arrays.stream(ages.split(",")).map(Integer::valueOf).toList();
        assertThat(pricing.groupPrice(list, day)).isEqualTo(expected);
    }
}
