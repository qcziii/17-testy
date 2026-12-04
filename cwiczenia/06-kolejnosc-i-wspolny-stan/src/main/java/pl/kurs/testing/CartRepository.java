package pl.kurs.testing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Stores snapshots of carts in memory. Each repository instance has its own storage. */
public class CartRepository {

    private final Map<String, List<CartItem>> storage = new HashMap<>();
    private int nextId = 1;

    /** Saves a copy of the cart's items and returns the new id ("cart-1", "cart-2", ...). */
    public String save(ShoppingCart cart) {
        String id = "cart-" + nextId++;
        storage.put(id, cart.items());
        return id;
    }

    public Optional<List<CartItem>> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public int count() {
        return storage.size();
    }
}
