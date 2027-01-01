package evbms.exception;

/**
 * Thrown when an actor lacks the required role or resource ownership.
 */
public class AccessDeniedException extends EvbmsException {
    /**
     * Creates an access denied exception.
     *
     * @param message error message
     */
    public AccessDeniedException(String message) {
        super(message);
    }
}
