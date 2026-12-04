package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ConfigurationTest {

    @Autowired
    ShopProperties properties;

    @Test
    @DisplayName("konfiguracja sklepu jest wczytana z application.yml")
    void propertiesLoaded() {
        assertThat(properties.vatPercent()).isEqualTo(23);
        assertThat(properties.freeShippingFrom()).isEqualTo(20000);
    }
}
