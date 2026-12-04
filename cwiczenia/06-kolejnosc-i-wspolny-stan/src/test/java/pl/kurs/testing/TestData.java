package pl.kurs.testing;

import java.util.ArrayList;
import java.util.List;

/** Shared test data used by several test classes. */
class TestData {

    static final List<CartItem> BREAKFAST = new ArrayList<>(List.of(
            new CartItem("Kawa", 1, 1230),
            new CartItem("Bułka", 4, 90)));

    static ShoppingCart cartWith(List<CartItem> items) {
        ShoppingCart cart = new ShoppingCart();
        for (CartItem item : items) {
            cart.add(item.product(), item.quantity(), item.unitPrice());
        }
        return cart;
    }
}
