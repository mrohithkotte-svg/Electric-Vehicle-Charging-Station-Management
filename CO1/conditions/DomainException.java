package CO1.conditions;

/**
 * Runtime exception thrown when a CO1 domain invariant is violated.
 * Distinguishes invalid domain state from low-level I/O or system errors.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
