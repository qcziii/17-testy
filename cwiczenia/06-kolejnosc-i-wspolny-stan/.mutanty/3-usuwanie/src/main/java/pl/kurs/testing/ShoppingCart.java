package pl.kurs.testing;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();

    /** Adds a product; adding the same product again increases its quantity. */
    public void add(String product, int quantity, long unitPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Ilość musi być dodatnia");
        }
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            if (item.product().equals(product)) {
                items.set(i, new CartItem(product, item.quantity() + quantity, item.unitPrice()));
                return;
            }
        }
        items.add(new CartItem(product, quantity, unitPrice));
    }

    /** Removes the product completely; unknown product: nothing happens. */
    public void remove(String product) {
        items.removeIf(item -> item.product().equals(product) && item.quantity() == 1);
    }

    public List<CartItem> items() {
        return List.copyOf(items);
    }

    public long total() {
        return items.stream().mapToLong(CartItem::total).sum();
    }
}
