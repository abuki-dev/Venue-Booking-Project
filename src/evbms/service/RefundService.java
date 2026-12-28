package evbms.service;

import evbms.exception.NotFoundException;
import evbms.gateway.PaymentGateway;
import evbms.model.Booking;
import evbms.model.NotificationType;
import evbms.model.Payment;
import evbms.model.PaymentStatus;
import evbms.model.Refund;
import evbms.model.Role;
import evbms.model.User;
import evbms.repository.InMemoryBookingRepository;
import evbms.repository.InMemoryPaymentRepository;
import evbms.repository.InMemoryRefundRepository;
import evbms.util.AccessGuard;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages refund creation, manager approval, and gateway completion (CLI-27..31, MGR-43).
 */
public class RefundService {
    private final InMemoryRefundRepository refundRepository;
    private final InMemoryPaymentRepository paymentRepository;
    private final InMemoryBookingRepository bookingRepository;
    private final PaymentGateway paymentGateway;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final Clock clock;

    /**
     * Creates a RefundService.
     *
     * @param refundRepository    refund repository
     * @param paymentRepository   payment repository
     * @param bookingRepository   booking repository
     * @param paymentGateway      payment gateway
     * @param notificationService notification service
     * @param activityLogService  activity log service
     * @param clock               system clock
     */
    public RefundService(InMemoryRefundRepository refundRepository,
            InMemoryPaymentRepository paymentRepository,
            InMemoryBookingRepository bookingRepository,
            PaymentGateway paymentGateway,
            NotificationService notificationService,
            ActivityLogService activityLogService,
            Clock clock) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Automatically creates a refund request for a paid booking (CLI-27).
     *
     * @param booking target booking
     * @return created Refund, or null if no verified payment exists
     */
    public Refund createRefundForBooking(Booking booking) {
        Payment verifiedPayment = null;
        for (Payment p : booking.getPayments()) {
            if (p.getStatus() == PaymentStatus.VERIFIED) {
                verifiedPayment = p;
                break;
            }
        }
        if (verifiedPayment == null) {
            return null;
        }
        Refund refund = new Refund(
                refundRepository.nextId(),
                verifiedPayment.getAmount(),
                verifiedPayment,
                LocalDateTime.now(clock));
        verifiedPayment.setRefund(refund);
        refundRepository.save(refund);
        paymentRepository.save(verifiedPayment);
        notificationService.notify(booking.getClient(), NotificationType.REFUND,
                "Refund requested (" + refund.getRefundId() + ") for booking " + booking.getBookingId()
                        + " amount " + refund.getAmount());
        return refund;
    }

    /**
     * Manager approves a refund request (MGR-43).
     *
     * @param actor    acting manager
     * @param refundId refund ID
     * @return approved Refund
     */
    public Refund approveRefund(User actor, String refundId) {
        Refund refund = getRefund(refundId);
        Booking booking = refund.getPayment().getBooking();
        AccessGuard.requireVenueManager(actor, booking.getVenue());
        refund.approve();
        refundRepository.save(refund);
        notificationService.notify(booking.getClient(), NotificationType.REFUND,
                "Refund " + refundId + " approved for booking " + booking.getBookingId());
        activityLogService.log(actor, "Approved refund " + refundId);
        return refund;
    }

    /**
     * Completes an approved refund via the payment gateway and releases the booking slot (CLI-28..31).
     *
     * @param actor    acting manager
     * @param refundId refund ID
     * @return completed Refund
     */
    public Refund completeRefund(User actor, String refundId) {
        Refund refund = getRefund(refundId);
        Booking booking = refund.getPayment().getBooking();
        AccessGuard.requireVenueManager(actor, booking.getVenue());
        boolean ok = refund.complete(paymentGateway);
        if (!ok) {
            throw new IllegalStateException("Gateway declined refund for " + refundId);
        }
        refundRepository.save(refund);
        paymentRepository.save(refund.getPayment());
        booking.markRefunded();
        bookingRepository.save(booking);
        notificationService.notify(booking.getClient(), NotificationType.REFUND,
                "Refund " + refundId + " completed. Booking " + booking.getBookingId() + " is now REFUNDED.");
        activityLogService.log(actor, "Completed refund " + refundId + " for booking " + booking.getBookingId());
        return refund;
    }

    /**
     * Returns refunds for a manager's venues.
     *
     * @param actor acting manager
     * @return list of refunds
     */
    public List<Refund> getRefundsForManager(User actor) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        List<Refund> result = new ArrayList<>();
        for (Refund r : refundRepository.findAll()) {
            if (r.getPayment() != null && r.getPayment().getBooking() != null
                    && r.getPayment().getBooking().getVenue() != null
                    && r.getPayment().getBooking().getVenue().getManager() != null
                    && actor.getUserId().equals(r.getPayment().getBooking().getVenue().getManager().getUserId())) {
                result.add(r);
            }
        }
        return result;
    }

    private Refund getRefund(String refundId) {
        return refundRepository.findById(refundId)
                .orElseThrow(() -> new NotFoundException("Refund not found: " + refundId));
    }
}
