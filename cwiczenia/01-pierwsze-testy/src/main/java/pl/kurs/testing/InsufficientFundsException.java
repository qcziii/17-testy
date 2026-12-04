package pl.kurs.testing;

public class InsufficientFundsException extends RuntimeException {

    private final long missing;

    public InsufficientFundsException(long missing) {
        super("Brakuje " + missing + " gr");
        this.missing = missing;
    }

    /** How much money is missing to make the withdrawal (in grosze). */
    public long getMissing() {
        return missing;
    }
}
