package evbms.exception;

/**
 * Base unchecked exception for all EVBMS domain and application errors.
 */
public class EvbmsException extends RuntimeException {
    /**
     * Creates a new exception with a message.
     *
     * @param message error description
     */
    public EvbmsException(String message) {
        super(message);
    }

    /**
     * Creates a new exception with a message and cause.
     *
     * @param message error description
     * @param cause   underlying cause
     */
    public EvbmsException(String message, Throwable cause) {
        super(message, cause);
    }
}
