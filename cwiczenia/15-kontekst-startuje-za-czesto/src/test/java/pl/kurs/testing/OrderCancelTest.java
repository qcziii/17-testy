package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureMockMvc
class OrderCancelTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    OrderService orderService;

    @MockitoBean
    EmailClient emailClient;
    @MockitoBean
    SmsClient smsClient;

    @Test
    @DisplayName("anulowanie wysyła mail i SMS")
    void cancelNotifies() throws Exception {
        Order order = orderService.place("bartek@example.com", "600700800", 5000);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/orders/{id}/cancel", order.id()))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.cancelled").value(true));

        verify(smsClient).send(eq("600700800"), anyString());
        verify(emailClient).send(eq("bartek@example.com"), org.mockito.ArgumentMatchers.contains("anulowane"));
    }
}
