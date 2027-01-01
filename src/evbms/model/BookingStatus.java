package evbms.model;

/**
 * Lifecycle statuses of a venue booking.
 */
public enum BookingStatus {
    PENDING,
    PAYMENT_VERIFIED,
    PAYMENT_FAILED,
    CONFIRMED,
    REJECTED,
    CANCELLED,
    NOT_HELD,
    REFUNDED
}
