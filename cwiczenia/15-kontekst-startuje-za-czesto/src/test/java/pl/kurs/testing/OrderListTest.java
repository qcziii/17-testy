package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.annotation.DirtiesContext;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // fresh, empty repository for every test
class OrderListTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    OrderService orderService;

    @MockitoBean
    EmailClient emailClient;

    @Test
    @DisplayName("pusta lista zamówień")
    void emptyList() throws Exception {
        mockMvc.perform(get("/api/orders")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("lista zawiera złożone zamówienia w kolejności id")
    void listInOrder() throws Exception {
        orderService.place("a@example.com", "1", 100);
        orderService.place("b@example.com", "2", 200);

        mockMvc.perform(get("/api/orders"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].email").value("a@example.com"));
    }
}
