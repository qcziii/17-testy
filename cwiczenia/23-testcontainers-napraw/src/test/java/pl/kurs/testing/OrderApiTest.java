package pl.kurs.testing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OrderApiTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    // works on my machine (local PostgreSQL from docker run -p 5432:5432)
    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:postgresql://localhost:5432/test");
        registry.add("spring.datasource.username", () -> "test");
        registry.add("spring.datasource.password", () -> "test");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderRepository orders;

    @BeforeEach
    void clean() {
        orders.deleteAll();
    }

    @Test
    @DisplayName("POST zapisuje zamówienie (201, nadane id, klient bez spacji)")
    void create() throws Exception {
        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "  Anna ", "total": 1999}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customer").value("Anna"))
                .andExpect(jsonPath("$.total").value(1999));
    }

    @Test
    @DisplayName("POST z kwotą 0 albo bez klienta: 400")
    void invalid() throws Exception {
        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "Anna", "total": 0}
                                """))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": " ", "total": 100}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /top zwraca ranking klientów")
    void top() throws Exception {
        orders.save(new PurchaseOrder("anna", 1000));
        orders.save(new PurchaseOrder("bartek", 4000));

        mvc.perform(get("/api/orders/top").param("n", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].customer").value("bartek"))
                .andExpect(jsonPath("$[0].spent").value(4000));
    }
}
