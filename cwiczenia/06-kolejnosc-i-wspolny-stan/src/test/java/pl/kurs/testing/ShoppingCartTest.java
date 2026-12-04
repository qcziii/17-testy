package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShoppingCartTest {

    private static final ShoppingCart cart = new ShoppingCart();

    @Test
    @DisplayName("dodanie produktu do koszyka")
    void addProduct() {
        cart.add("Kawa", 2, 1230);

        assertThat(cart.items()).extracting(CartItem::product).containsExactly("Kawa");
    }

    @Test
    @DisplayName("suma koszyka z dwoma produktami")
    void totalOfTwoProducts() {
        cart.add("Herbata", 1, 999);

        assertThat(cart.total()).isEqualTo(2 * 1230 + 999);
    }

    @Test
    @DisplayName("usunięcie produktu zmniejsza sumę")
    void removeProduct() {
        cart.remove("Kawa");

        assertThat(cart.total()).isEqualTo(999);
    }

    @Test
    @DisplayName("ponowne dodanie produktu zwiększa ilość")
    void addSameProductTwice() {
        ShoppingCart breakfast = TestData.cartWith(TestData.BREAKFAST);

        breakfast.add("Kawa", 1, 1230);

        assertThat(breakfast.items()).hasSize(2);
        assertThat(breakfast.total()).isEqualTo(2 * 1230 + 4 * 90);
    }
}
