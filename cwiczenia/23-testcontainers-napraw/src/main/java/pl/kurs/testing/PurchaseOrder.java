package pl.kurs.testing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;

    /** Total in grosze (1/100 PLN). */
    private long total;

    protected PurchaseOrder() {
    }

    public PurchaseOrder(String customer, long total) {
        this.customer = customer;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public long getTotal() {
        return total;
    }
}
