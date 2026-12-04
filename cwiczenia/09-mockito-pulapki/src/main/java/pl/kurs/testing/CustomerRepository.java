package pl.kurs.testing;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository {

    Optional<Customer> findById(long id);

    /** Customers with invoices unpaid on the given day. */
    List<Customer> findWithUnpaidInvoices(LocalDate asOf);
}
