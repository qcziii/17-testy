package pl.kurs.testing;

/** Sends e-mails / SMS to customers. */
public interface Notifier {

    void rentalConfirmed(Rental rental);
}
