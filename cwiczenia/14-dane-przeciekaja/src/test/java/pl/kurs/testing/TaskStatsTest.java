package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class TaskStatsTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TaskRepository tasks;

    @Test
    @DisplayName("statystyki liczą zadania otwarte i zrobione")
    void stats() throws Exception {
        tasks.save(new Task("A"));
        tasks.save(new Task("B"));
        Task c = tasks.save(new Task("C"));
        mockMvc.perform(post("/api/tasks/{id}/done", c.getId()));

        mockMvc.perform(get("/api/tasks/stats"))
                .andExpect(jsonPath("$.open").value(2))
                .andExpect(jsonPath("$.done").value(1));
    }
}
