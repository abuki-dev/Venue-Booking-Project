package evbms.exception;

/**
 * Thrown when a venue date range is unavailable for booking.
 */
public class SlotUnavailableException extends EvbmsException {
    /**
     * Creates a slot unavailable exception.
     *
     * @param message error message
     */
    public SlotUnavailableException(String message) {
        super(message);
    }
}
