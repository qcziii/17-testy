package pl.kurs.testing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest
class OrderRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    OrderRepository orders;

    @BeforeEach
    void clean() {
        orders.deleteAll();
    }

    @Test
    @DisplayName("zamówienia klienta: od najnowszego, wielkość liter bez znaczenia")
    void byCustomer() {
        orders.save(new PurchaseOrder("Anna", 1000));
        orders.save(new PurchaseOrder("Bartek", 500));
        orders.save(new PurchaseOrder("anna", 2500));

        assertThat(orders.findByCustomerIgnoreCaseOrderByIdDesc("ANNA"))
                .extracting(PurchaseOrder::getTotal)
                .containsExactly(2500L, 1000L);
    }

    @Test
    @DisplayName("najlepsi klienci: suma wydatków malejąco, remis alfabetycznie")
    void topCustomers() {
        orders.save(new PurchaseOrder("celina", 3000));
        orders.save(new PurchaseOrder("anna", 1000));
        orders.save(new PurchaseOrder("anna", 2000));
        orders.save(new PurchaseOrder("bartek", 4000));
        orders.save(new PurchaseOrder("darek", 100));

        assertThat(orders.topCustomers(3))
                .extracting(OrderRepository.CustomerSpend::getCustomer, OrderRepository.CustomerSpend::getSpent)
                .containsExactly(tuple("bartek", 4000L), tuple("anna", 3000L), tuple("celina", 3000L));
    }
}
