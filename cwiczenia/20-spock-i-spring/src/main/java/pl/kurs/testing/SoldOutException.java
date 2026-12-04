package pl.kurs.testing;

public class SoldOutException extends RuntimeException {
    public SoldOutException(long eventId, int requested, int available) {
        super("Wydarzenie " + eventId + ": chcesz " + requested + " miejsc, wolnych " + available);
    }
}
