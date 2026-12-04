package pl.kurs.testing;

/** Business errors of the library; ApiErrorHandler maps them to HTTP statuses. */
public final class LibraryExceptions {

    private LibraryExceptions() {
    }

    /** 404 */
    public static class NotFound extends RuntimeException {
        public NotFound(String message) { super(message); }
    }

    /** 409: the book is already borrowed, or the loan was already returned */
    public static class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }

    /** 422: the reader has reached the loan limit */
    public static class LimitReached extends RuntimeException {
        public LimitReached(String message) { super(message); }
    }
}
