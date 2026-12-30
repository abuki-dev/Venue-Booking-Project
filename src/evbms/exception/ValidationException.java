package evbms.exception;

/**
 * Thrown when input data fails validation rules.
 */
public class ValidationException extends EvbmsException {
    /**
     * Creates a validation exception.
     *
     * @param message validation failure message
     */
    public ValidationException(String message) {
        super(message);
    }
}
