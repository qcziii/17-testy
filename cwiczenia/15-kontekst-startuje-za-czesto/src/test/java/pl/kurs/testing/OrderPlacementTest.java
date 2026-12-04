package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderPlacementTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EmailClient emailClient;

    @Test
    @DisplayName("zamówienie: brutto = netto + 23% VAT, mail z podziękowaniem")
    void placeOrder() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"anna@example.com\", \"phone\": \"500100200\", \"net\": 10000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gross").value(12300));

        verify(emailClient).send(org.mockito.ArgumentMatchers.eq("anna@example.com"), contains("Dziękujemy"));
    }

    @Test
    @DisplayName("mała paczka płaci za wysyłkę 15 zł")
    void paidShipping() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"anna@example.com\", \"phone\": \"500100200\", \"net\": 1000}"))
                .andExpect(jsonPath("$.shipping").value(1500));
    }
}
