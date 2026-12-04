package pl.kurs.testing;

import java.time.DayOfWeek;
import java.util.List;

/** Swimming pool ticket prices in grosze. The rules are in ZADANIE.md. */
public class TicketPricing {

    static final long BASE = 4000;
    static final long TUESDAY_DISCOUNT = 1000;

    public long price(int age, DayOfWeek day) {
        if (age < 0) {
            throw new IllegalArgumentException("Wiek nie może być ujemny");
        }
        if (age < 7) {
            return 0;
        }
        if (age <= 17) {
            return BASE / 2;
        }
        if (age >= 65) {
            return BASE * 70 / 100;
        }
        return day == DayOfWeek.TUESDAY ? BASE - TUESDAY_DISCOUNT : BASE;
    }

    public long groupPrice(List<Integer> ages, DayOfWeek day) {
        long total = 0;
        int adults = 0;
        int children = 0;
        for (int age : ages) {
            total += price(age, day);
            if (age >= 18) {
                adults++;
            } else if (age >= 7) {
                children++;
            }
        }
        boolean family = adults >= 2 && children >= 2;
        return family ? total * 85 / 100 : total;
    }
}
