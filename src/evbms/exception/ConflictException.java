package evbms.exception;

/**
 * Thrown when an operation conflicts with existing confirmed state.
 */
public class ConflictException extends EvbmsException {
    /**
     * Creates a conflict exception.
     *
     * @param message error message
     */
    public ConflictException(String message) {
        super(message);
    }
}
