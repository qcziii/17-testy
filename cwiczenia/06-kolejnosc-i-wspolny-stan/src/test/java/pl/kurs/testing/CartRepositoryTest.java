package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CartRepositoryTest {

    private static final CartRepository repository = new CartRepository();
    private static String savedId;

    @Test
    @DisplayName("zapisany koszyk dostaje id cart-1")
    void saveAssignsId() {
        savedId = repository.save(TestData.cartWith(TestData.BREAKFAST));

        assertThat(savedId).isEqualTo("cart-1");
    }

    @Test
    @DisplayName("zapisany koszyk da się odczytać")
    void findSaved() {
        assertThat(repository.findById(savedId)).isPresent();
    }

    @Test
    @DisplayName("odczytany koszyk ma te same pozycje")
    void savedItems() {
        TestData.BREAKFAST.add(new CartItem("Dżem", 1, 1590));
        String id = repository.save(TestData.cartWith(TestData.BREAKFAST));

        assertThat(repository.findById(id)).get().asList().hasSize(3);
    }

    @Test
    @DisplayName("nieznane id: pusty wynik")
    void unknownId() {
        assertThat(repository.findById("cart-999")).isEmpty();
    }
}
