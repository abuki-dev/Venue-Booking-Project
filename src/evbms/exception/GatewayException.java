package evbms.exception;

/**
 * Thrown when the payment gateway experiences an outage or communication error.
 */
public class GatewayException extends EvbmsException {
    /**
     * Creates a gateway exception.
     *
     * @param message error message
     */
    public GatewayException(String message) {
        super(message);
    }
}
