package evbms.exception;

/**
 * Thrown when a requested entity cannot be found.
 */
public class NotFoundException extends EvbmsException {
    /**
     * Creates a not found exception.
     *
     * @param message error message
     */
    public NotFoundException(String message) {
        super(message);
    }
}
