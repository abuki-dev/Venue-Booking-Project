package evbms.exception;

/**
 * Thrown when a booking hold has expired before payment.
 */
public class HoldExpiredException extends EvbmsException {
    /**
     * Creates a hold expired exception.
     *
     * @param message error message
     */
    public HoldExpiredException(String message) {
        super(message);
    }
}
