package evbms.exception;

/**
 * Thrown when an entity state transition is not permitted.
 */
public class InvalidStateException extends EvbmsException {
    /**
     * Creates an invalid state exception.
     *
     * @param message error message
     */
    public InvalidStateException(String message) {
        super(message);
    }
}
