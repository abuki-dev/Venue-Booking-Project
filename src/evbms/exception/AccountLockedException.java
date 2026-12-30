package evbms.exception;

/**
 * Thrown when a user account is temporarily locked after repeated failed logins.
 */
public class AccountLockedException extends EvbmsException {
    /**
     * Creates an account locked exception.
     *
     * @param message error message
     */
    public AccountLockedException(String message) {
        super(message);
    }
}
