package evbms.exception;

/**
 * Thrown when authentication fails due to invalid credentials or inactive account.
 */
public class AuthenticationException extends EvbmsException {
    /**
     * Creates an authentication exception.
     *
     * @param message error message
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
