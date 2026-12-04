package pl.kurs.testing;

import java.time.DateTimeException;
import java.time.LocalDate;

/**
 * Polish PESEL number: 11 digits, YYMMDD + serial + gender digit + check digit.
 * The month carries the century: 1800-1899 month+80, 1900-1999 month, 2000-2099 month+20.
 */
public final class Pesel {

    private static final int[] WEIGHTS = {1, 3, 7, 9, 1, 3, 7, 9, 1, 3};

    private Pesel() {
    }

    public static boolean isValid(String pesel) {
        if (pesel == null || pesel.length() != 11 || !pesel.chars().allMatch(Character::isDigit)) {
            return false;
        }
        if (checkDigit(pesel) != digit(pesel, 10)) {
            return false;
        }
        try {
            decodeBirthDate(pesel);
            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }

    /** Birth date encoded in a valid PESEL; IllegalArgumentException for an invalid one. */
    public static LocalDate birthDate(String pesel) {
        requireValid(pesel);
        return decodeBirthDate(pesel);
    }

    /** Odd 10th digit = male, even = female; IllegalArgumentException for an invalid PESEL. */
    public static Gender gender(String pesel) {
        requireValid(pesel);
        return digit(pesel, 9) % 2 == 1 ? Gender.MALE : Gender.FEMALE;
    }

    private static void requireValid(String pesel) {
        if (!isValid(pesel)) {
            throw new IllegalArgumentException("Niepoprawny PESEL: " + pesel);
        }
    }

    private static int checkDigit(String pesel) {
        int sum = 0;
        for (int i = 0; i < WEIGHTS.length; i++) {
            sum += digit(pesel, i) * WEIGHTS[i];
        }
        return (10 - sum % 10) % 10;
    }

    private static LocalDate decodeBirthDate(String pesel) {
        int year = digit(pesel, 0) * 10 + digit(pesel, 1);
        int month = digit(pesel, 2) * 10 + digit(pesel, 3);
        int day = digit(pesel, 4) * 10 + digit(pesel, 5);
        if (month > 80) {
            year += 1800;
            month -= 80;
        } else if (month > 20) {
            year += 2000;
            month -= 20;
        } else {
            year += 1900;
        }
        return LocalDate.of(year, month, 1).plusDays(day - 1);
    }

    private static int digit(String pesel, int index) {
        return pesel.charAt(index) - '0';
    }
}
