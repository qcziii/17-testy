package pl.kurs.testing;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Loyalty points. Production runs on PostgreSQL 17. */
@Repository
public class PointsRepository {

    private final JdbcClient jdbc;

    public PointsRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Adds points; the first purchase creates the customer's account. */
    public void addPoints(String customer, int points) {
        jdbc.sql("""
                        insert into loyalty_points (customer, points) values (:customer, :points)
                        on conflict (customer) do update set points = loyalty_points.points + excluded.points
                        """)
                .param("customer", customer)
                .param("points", points)
                .update();
    }

    public Optional<Integer> points(String customer) {
        return jdbc.sql("select points from loyalty_points where customer = :customer")
                .param("customer", customer)
                .query(Integer.class)
                .optional();
    }

    /** The n customers with the most points; equal points: alphabetically. */
    public List<CustomerPoints> top(int n) {
        return jdbc.sql("select customer, points from loyalty_points order by points desc, customer limit :n")
                .param("n", n)
                .query(CustomerPoints.class)
                .list();
    }

    public void deleteAll() {
        jdbc.sql("delete from loyalty_points").update();
    }
}
