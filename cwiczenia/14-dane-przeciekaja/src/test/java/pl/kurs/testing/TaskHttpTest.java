package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.annotation.Transactional;

/** A test over real HTTP (a real Tomcat on a random port). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Transactional // "rolls back the data after every test"... does it?
class TaskHttpTest {

    @Autowired
    RestTestClient client;
    @Autowired
    TaskRepository tasks;

    @Test
    @DisplayName("zadanie utworzone przez HTTP jest zapisane w bazie")
    void createOverHttp() {
        client.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"title\": \"Zadzwonić do mamy\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.title").isEqualTo("Zadzwonić do mamy");

        org.assertj.core.api.Assertions.assertThat(tasks.count()).isEqualTo(1);
    }
}
