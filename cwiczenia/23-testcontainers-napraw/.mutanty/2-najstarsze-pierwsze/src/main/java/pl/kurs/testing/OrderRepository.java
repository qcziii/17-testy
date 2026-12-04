package pl.kurs.testing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {

    /** Customer's orders, newest first; customer name is case-insensitive. */
    @Query("select o from PurchaseOrder o where lower(o.customer) = lower(?1) order by o.id")
    List<PurchaseOrder> findByCustomerIgnoreCaseOrderByIdDesc(String customer);

    /** Customers with the highest total spend; PostgreSQL-specific SQL. */
    @Query(value = """
            select customer, sum(total) as spent
            from purchase_order
            group by customer
            order by spent desc, customer
            limit :n
            """, nativeQuery = true)
    List<CustomerSpend> topCustomers(int n);

    interface CustomerSpend {
        String getCustomer();

        long getSpent();
    }
}
