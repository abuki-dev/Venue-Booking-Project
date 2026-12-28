package evbms.service;

import evbms.exception.DuplicateTransactionException;
import evbms.exception.GatewayException;
import evbms.exception.HoldExpiredException;
import evbms.exception.NotFoundException;
import evbms.exception.ValidationException;
import evbms.gateway.PaymentGateway;
import evbms.model.Booking;
import evbms.model.FailureRecord;
import evbms.model.NotificationType;
import evbms.model.Payment;
import evbms.model.PaymentMethod;
import evbms.model.PaymentOption;
import evbms.model.User;
import evbms.repository.InMemoryBookingRepository;
import evbms.repository.InMemoryFailureRecordRepository;
import evbms.repository.InMemoryPaymentOptionRepository;
import evbms.repository.InMemoryPaymentRepository;
import evbms.util.AccessGuard;
import evbms.util.Validator;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Handles payment verification, duplicate transaction checks, hold expiry, and failure recording.
 */
public class PaymentService {
    private final InMemoryPaymentRepository paymentRepository;
    private final InMemoryBookingRepository bookingRepository;
    private final InMemoryPaymentOptionRepository paymentOptionRepository;
    private final InMemoryFailureRecordRepository failureRecordRepository;
    private final PaymentGateway paymentGateway;
    private final RefundService refundService;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final Clock clock;

    /**
     * Creates a PaymentService.
     *
     * @param paymentRepository       payment repository
     * @param bookingRepository       booking repository
     * @param paymentOptionRepository payment option repository
     * @param failureRecordRepository failure record repository
     * @param paymentGateway          payment gateway
     * @param refundService           refund service
     * @param notificationService     notification service
     * @param activityLogService      activity log service
     * @param clock                   system clock
     */
    public PaymentService(InMemoryPaymentRepository paymentRepository,
            InMemoryBookingRepository bookingRepository,
            InMemoryPaymentOptionRepository paymentOptionRepository,
            InMemoryFailureRecordRepository failureRecordRepository,
            PaymentGateway paymentGateway,
            RefundService refundService,
            NotificationService notificationService,
            ActivityLogService activityLogService,
            Clock clock) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.paymentOptionRepository = paymentOptionRepository;
        this.failureRecordRepository = failureRecordRepository;
        this.paymentGateway = paymentGateway;
        this.refundService = refundService;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Processes payment for a booking (ADM-15, NFR-C7, CLI-17, CLI-25).
     *
     * @param actor     acting client
     * @param bookingId booking ID
     * @param method    payment method
     * @param txId      external transaction ID
     * @return recorded Payment
     */
    public Payment pay(User actor, String bookingId, PaymentMethod method, String txId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        AccessGuard.requireBookingClient(actor, booking);

        PaymentOption option = paymentOptionRepository.findById(method).orElse(null);
        if (option == null || !option.isEnabled()) {
            throw new ValidationException("Payment method " + method + " is currently disabled.");
        }

        String normalizedTx = Validator.requireNonBlank(txId, "Transaction ID").toUpperCase();
        if (paymentRepository.findByTransactionId(normalizedTx).isPresent()) {
            throw new DuplicateTransactionException("Transaction ID already used: " + normalizedTx);
        }

        LocalDateTime now = LocalDateTime.now(clock);
        if (booking.isHoldExpired(now)) {
            throw new HoldExpiredException("Booking hold has expired. Please create a new booking.");
        }

        Payment payment = new Payment(
                paymentRepository.nextId(),
                normalizedTx,
                booking.getTotalAmount(),
                method,
                booking,
                now);

        boolean verified;
        try {
            verified = payment.verifyPayment(paymentGateway);
        } catch (GatewayException e) {
            throw e;
        }

        paymentRepository.save(payment);
        booking.addPayment(payment);

        if (verified) {
            booking.markPaymentVerified();
            bookingRepository.save(booking);
            notificationService.notify(booking.getClient(), NotificationType.PAYMENT,
                    "Payment verified (" + normalizedTx + ") for booking " + bookingId);
            notificationService.notify(booking.getVenue().getManager(), NotificationType.BOOKING,
                    "Booking " + bookingId + " is PAYMENT_VERIFIED and awaiting your approval.");
            activityLogService.log(actor, "Payment verified for booking " + bookingId + " (" + normalizedTx + ")");
        } else {
            booking.markPaymentFailed();
            bookingRepository.save(booking);
            FailureRecord failure = new FailureRecord(
                    failureRecordRepository.nextId(),
                    booking,
                    payment,
                    "Payment declined by gateway for transaction " + normalizedTx,
                    now);
            failureRecordRepository.save(failure);
            notificationService.notify(booking.getClient(), NotificationType.PAYMENT,
                    "Payment failed (" + normalizedTx + ") for booking " + bookingId);
            notificationService.notify(booking.getVenue().getManager(), NotificationType.PAYMENT,
                    "Payment failed for booking " + bookingId + " (" + normalizedTx + ")");
            activityLogService.log(actor, "Payment failed for booking " + bookingId + " (" + normalizedTx + ")");
        }
        return payment;
    }

    /**
     * Allows a client to send a message to the venue manager regarding a booking (CLI-26).
     *
     * @param actor     acting client
     * @param bookingId booking ID
     * @param message   message text
     */
    public void contactManager(User actor, String bookingId, String message) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        AccessGuard.requireBookingClient(actor, booking);
        String cleanMsg = Validator.requireNonBlank(message, "Message");
        notificationService.notify(booking.getVenue().getManager(), NotificationType.GENERAL,
                "Message from " + actor.getName() + " (Booking " + bookingId + "): " + cleanMsg);
    }
}
