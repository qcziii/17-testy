package pl.kurs.testing;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Products of the category, cheapest first. */
    @Query("select p from Product p where p.category = :category order by p.price desc")
    List<Product> findByCategoryOrderByPriceAsc(@Param("category") String category);

    /** ACTIVE products with price <= max (inclusive), cheapest first. */
    @Query("select p from Product p where p.active = true and p.price <= :max order by p.price")
    List<Product> findActiveUpTo(@Param("max") BigDecimal max);

    /** Name contains the fragment, letter case ignored. */
    List<Product> findByNameContainingIgnoreCase(String fragment);

    /** A page of active products (sorting from the Pageable). */
    Page<Product> findByActiveTrue(Pageable pageable);

    /** Deactivates products created BEFORE the date (the date itself is not included). Returns how many. */
    @Modifying
    @Query("update Product p set p.active = false where p.createdAt < :date")
    int deactivateCreatedBefore(@Param("date") LocalDate date);
}
