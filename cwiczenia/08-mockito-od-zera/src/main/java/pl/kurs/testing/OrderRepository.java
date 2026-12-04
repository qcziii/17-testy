package pl.kurs.testing;

import java.util.Optional;

public interface OrderRepository {

    /** Saves the order; returns the saved order (a new order gets its id here). */
    Order save(Order order);

    Optional<Order> findById(long id);
}
