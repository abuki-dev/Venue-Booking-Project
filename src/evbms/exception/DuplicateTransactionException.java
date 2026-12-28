package evbms.exception;

/**
 * Thrown when a payment transaction ID has already been used.
 */
public class DuplicateTransactionException extends EvbmsException {
    /**
     * Creates a duplicate transaction exception.
     *
     * @param message error message
     */
    public DuplicateTransactionException(String message) {
        super(message);
    }
}
