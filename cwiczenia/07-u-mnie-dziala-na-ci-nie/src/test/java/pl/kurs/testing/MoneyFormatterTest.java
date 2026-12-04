package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyFormatterTest {

    private final MoneyFormatter formatter = new MoneyFormatter();

    @Test
    @DisplayName("kwota po polsku ma przecinek")
    void polishFormat() {
        assertThat(formatter.format(1250, Locale.getDefault())).isEqualTo("12,50");
    }

    @Test
    @DisplayName("kwota po angielsku ma kropkę")
    void englishFormat() {
        assertThat(formatter.format(1250, Locale.ENGLISH)).isEqualTo("12.50");
    }
}
