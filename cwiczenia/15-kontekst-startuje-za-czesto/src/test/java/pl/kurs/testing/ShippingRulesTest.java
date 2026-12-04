package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = "shop.free-shipping-from=20000")
class ShippingRulesTest {

    @Autowired
    OrderService orderService;

    @MockitoBean
    EmailClient emailClient;

    @Test
    @DisplayName("darmowa wysyłka od 200 zł brutto")
    void freeShippingFrom200() {
        assertThat(orderService.place("c@example.com", "1", 16261).shipping()).isZero();     // gross 20001
        assertThat(orderService.place("c@example.com", "1", 16260).shipping()).isEqualTo(1500); // gross 19999
    }

    @Test
    @DisplayName("VAT 23% zaokrąglany w dół do grosza")
    void vatRounding() {
        assertThat(orderService.place("c@example.com", "1", 999).gross()).isEqualTo(1228);
    }
}
