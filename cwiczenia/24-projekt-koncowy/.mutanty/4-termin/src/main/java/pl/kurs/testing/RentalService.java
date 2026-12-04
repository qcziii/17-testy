package pl.kurs.testing;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class RentalService {

    private final RentalRepository rentals;
    private final PriceCalculator prices;
    private final Notifier notifier;
    private final Clock clock;

    public RentalService(RentalRepository rentals, PriceCalculator prices, Notifier notifier, Clock clock) {
        this.rentals = rentals;
        this.prices = prices;
        this.notifier = notifier;
        this.clock = clock;
    }

    /**
     * Rents the equipment from today for the given number of days (due date = today + days).
     * Already rented equipment: EquipmentUnavailableException, nothing is saved and nobody is notified.
     * The customer is notified about the saved rental (with its id).
     */
    public Rental rent(RentalRequest request) {
        if (rentals.isRented(request.equipment())) {
            throw new EquipmentUnavailableException(request.equipment());
        }
        LocalDate today = LocalDate.now(clock);
        long price = prices.price(request.dailyRate(), request.days(), request.member());
        Rental rental = new Rental(null, request.equipment(), request.customer(), today,
                today.plusDays(request.days() - 1), price, null);
        Rental saved = rentals.save(rental);
        notifier.rentalConfirmed(saved);
        return saved;
    }

    /** Returns the equipment today. Unknown or already returned rental: RentalNotFoundException. */
    public void returnEquipment(long rentalId) {
        if (!rentals.markReturned(rentalId, LocalDate.now(clock))) {
            throw new RentalNotFoundException(rentalId);
        }
    }
}
