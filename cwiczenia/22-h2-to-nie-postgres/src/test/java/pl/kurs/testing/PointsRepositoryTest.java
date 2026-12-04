package pl.kurs.testing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PointsRepositoryTest {

    @Autowired
    PointsRepository points;

    @BeforeEach
    void clean() {
        points.deleteAll();
    }

    @Test
    @DisplayName("pierwszy zakup zakłada konto z punktami")
    void firstPurchase() {
        points.addPoints("anna", 120);

        assertThat(points.points("anna")).contains(120);
    }

    @Test
    @DisplayName("kolejne zakupy dodają punkty")
    void pointsAccumulate() {
        points.addPoints("anna", 120);
        points.addPoints("anna", 30);

        assertThat(points.points("anna")).contains(150);
    }

    @Test
    @DisplayName("ranking: najwięcej punktów pierwsze, remis alfabetycznie")
    void ranking() {
        points.addPoints("celina", 50);
        points.addPoints("bartek", 80);
        points.addPoints("anna", 50);
        points.addPoints("darek", 10);

        assertThat(points.top(3)).containsExactly(
                new CustomerPoints("bartek", 80),
                new CustomerPoints("anna", 50),
                new CustomerPoints("celina", 50));
    }
}
