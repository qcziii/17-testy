package pl.kurs.testing;

import java.time.Clock;
import java.time.LocalDate;
import java.util.NoSuchElementException;

public class ReminderService {

    private final CustomerRepository customers;
    private final MailSender mailSender;
    private final ReminderTemplates templates;
    private final Clock clock;

    public ReminderService(CustomerRepository customers, MailSender mailSender, ReminderTemplates templates, Clock clock) {
        this.customers = customers;
        this.mailSender = mailSender;
        this.templates = templates;
        this.clock = clock;
    }

    /**
     * Sends one reminder to every customer with unpaid invoices as of today,
     * except VIP customers (they are handled by phone). Returns the number of e-mails sent.
     */
    public int sendReminders() {
        int sent = 0;
        for (Customer customer : customers.findWithUnpaidInvoices(LocalDate.now(clock))) {
            if (customer.vip() || customer.unpaidAmount() <= 0) {
                continue;
            }
            send(customer);
            if (customer.unpaidAmount() > 10000) {
                send(customer);
            }
            sent++;
        }
        return sent;
    }

    /** Reminder for one customer on demand (also VIP). Nothing unpaid: IllegalStateException. */
    public void remindOne(long customerId) {
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("Nie ma klienta " + customerId));
        if (customer.unpaidAmount() <= 0) {
            throw new IllegalStateException("Klient " + customerId + " nie ma zaległości");
        }
        send(customer);
    }

    private void send(Customer customer) {
        mailSender.send(customer.email(), templates.subject(customer), templates.body(customer, customer.unpaidAmount()));
    }
}
