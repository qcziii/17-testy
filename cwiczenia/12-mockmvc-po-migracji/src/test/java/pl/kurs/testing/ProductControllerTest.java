package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Written for Spring Boot 3.3. The project is now on Spring Boot 4.
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    static final Product MUG = new Product(1L, "Kubek", new BigDecimal("42.50"), LocalDate.of(2026, 1, 15));

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ProductService productService;

    @Test
    @DisplayName("GET produktu zwraca JSON z produktem")
    void getProduct() throws Exception {
        when(productService.get(1)).thenReturn(MUG);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"name\":\"Kubek\",\"availableFrom\":\"2026-01-15\",\"price\":42.5}"));
    }

    @Test
    @DisplayName("GET nieistniejącego produktu: 404")
    void getMissingProduct() throws Exception {
        when(productService.get(9)).thenThrow(new ProductNotFoundException(9));

        mockMvc.perform(get("/api/products/9"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("cena w złotych")
    void priceInPln() throws Exception {
        when(productService.get(1)).thenReturn(MUG);

        mockMvc.perform(get("/api/products/1/price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(42.5))
                .andExpect(jsonPath("$.currency").value("PLN"));
    }

    @Test
    @DisplayName("cena przeliczona na euro")
    void priceInEuro() throws Exception {
        when(productService.get(1)).thenReturn(MUG);

        mockMvc.perform(get("/api/products/1/price").param("currency", "EUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(10.0))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    @DisplayName("POST tworzy produkt: 201 i Location")
    void createProduct() throws Exception {
        when(productService.create(any())).thenReturn(MUG);

        mockMvc.perform(post("/api/products")
                        .content("{\"name\":\"Kubek\",\"price\":42.50,\"availableFrom\":\"2026-01-15\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/products/1"))
                .andExpect(jsonPath("$.id").value("1"));
    }
}
