package pl.kurs.testing;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Seats per event, in memory. In the web test it is replaced by a Spock mock (@SpringBean). */
@Service
public class ReservationService {

    private final Map<Long, Integer> freeSeats = new ConcurrentHashMap<>(Map.of(1L, 100, 2L, 5));
    private final AtomicLong ids = new AtomicLong();

    public synchronized Reservation reserve(long eventId, int seats) {
        int available = availableSeats(eventId);
        if (seats > available) {
            throw new SoldOutException(eventId, seats, available);
        }
        freeSeats.put(eventId, available - seats);
        return new Reservation(ids.incrementAndGet(), eventId, seats);
    }

    public int availableSeats(long eventId) {
        return freeSeats.getOrDefault(eventId, 0);
    }
}
