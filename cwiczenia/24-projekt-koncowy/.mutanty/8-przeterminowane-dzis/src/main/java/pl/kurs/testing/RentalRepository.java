package pl.kurs.testing;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Rentals in PostgreSQL. */
@Repository
public class RentalRepository {

    private final JdbcClient jdbc;

    public RentalRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Saves a new rental and returns it with the generated id. */
    public Rental save(Rental rental) {
        Long id = jdbc.sql("""
                        insert into rental (equipment, customer, rented_on, due_on, price)
                        values (:equipment, :customer, :rentedOn, :dueOn, :price)
                        returning id
                        """)
                .param("equipment", rental.equipment())
                .param("customer", rental.customer())
                .param("rentedOn", rental.rentedOn())
                .param("dueOn", rental.dueOn())
                .param("price", rental.price())
                .query(Long.class)
                .single();
        return new Rental(id, rental.equipment(), rental.customer(), rental.rentedOn(), rental.dueOn(),
                rental.price(), null);
    }

    public Optional<Rental> findById(long id) {
        return jdbc.sql("select id, equipment, customer, rented_on, due_on, price, returned_on from rental where id = :id")
                .param("id", id)
                .query(Rental.class)
                .optional();
    }

    /** Is the equipment rented right now (not returned yet)? */
    public boolean isRented(String equipment) {
        return jdbc.sql("select exists (select 1 from rental where equipment = :equipment and returned_on is null)")
                .param("equipment", equipment)
                .query(Boolean.class)
                .single();
    }

    /** Marks the rental as returned; false if it does not exist or was already returned. */
    public boolean markReturned(long id, LocalDate day) {
        return jdbc.sql("update rental set returned_on = :day where id = :id and returned_on is null")
                .param("day", day)
                .param("id", id)
                .update() == 1;
    }

    /** Not returned and the due date is before the given day; oldest due date first. */
    public List<Rental> overdue(LocalDate today) {
        return jdbc.sql("""
                        select id, equipment, customer, rented_on, due_on, price, returned_on
                        from rental
                        where returned_on is null and due_on <= :today
                        order by due_on, id
                        """)
                .param("today", today)
                .query(Rental.class)
                .list();
    }

    public void deleteAll() {
        jdbc.sql("delete from rental").update();
    }
}
