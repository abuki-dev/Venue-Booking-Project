package evbms.service;

import evbms.exception.NotFoundException;
import evbms.model.FailureRecord;
import evbms.model.NotificationType;
import evbms.model.Role;
import evbms.model.User;
import evbms.repository.InMemoryFailureRecordRepository;
import evbms.util.AccessGuard;
import evbms.util.Validator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages failed payment follow-up for managers (MGR-36..41).
 */
public class FailedPaymentService {
    private final InMemoryFailureRecordRepository failureRecordRepository;
    private final NotificationService notificationService;

    /**
     * Creates a FailedPaymentService.
     *
     * @param failureRecordRepository failure record repository
     * @param notificationService     notification service
     */
    public FailedPaymentService(InMemoryFailureRecordRepository failureRecordRepository,
            NotificationService notificationService) {
        this.failureRecordRepository = failureRecordRepository;
        this.notificationService = notificationService;
    }

    /**
     * Lists failure records for the manager's venues.
     *
     * @param actor acting manager
     * @return list of FailureRecords
     */
    public List<FailureRecord> getFailureRecordsForManager(User actor) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        List<FailureRecord> result = new ArrayList<>();
        for (FailureRecord r : failureRecordRepository.findAll()) {
            if (r.getBooking() != null && r.getBooking().getVenue() != null
                    && r.getBooking().getVenue().getManager() != null
                    && actor.getUserId().equals(r.getBooking().getVenue().getManager().getUserId())) {
                result.add(r);
            }
        }
        return result;
    }

    /**
     * Contacts the client regarding a failed payment.
     *
     * @param actor    acting manager
     * @param recordId failure record ID
     * @param message  message text
     */
    public void contactClient(User actor, String recordId, String message) {
        FailureRecord record = getRecord(recordId);
        AccessGuard.requireVenueManager(actor, record.getBooking().getVenue());
        String cleanMsg = Validator.requireNonBlank(message, "Message");
        record.contactClient();
        failureRecordRepository.save(record);
        notificationService.notify(record.getBooking().getClient(), NotificationType.PAYMENT,
                "Manager message regarding failed payment (" + record.getBooking().getBookingId() + "): " + cleanMsg);
    }

    /**
     * Recommends an alternative date range to the client.
     *
     * @param actor    acting manager
     * @param recordId failure record ID
     * @param start    recommended start date
     * @param end      recommended end date
     */
    public void recommendAlternativeTime(User actor, String recordId, LocalDate start, LocalDate end) {
        FailureRecord record = getRecord(recordId);
        AccessGuard.requireVenueManager(actor, record.getBooking().getVenue());
        Validator.requireValidDateRange(start, end);
        String rec = "Recommended alternative dates: " + start + " to " + end;
        record.setRecommendation(rec);
        record.contactClient();
        failureRecordRepository.save(record);
        notificationService.notify(record.getBooking().getClient(), NotificationType.BOOKING,
                "Alternative time recommended for " + record.getBooking().getVenue().getName() + ": "
                        + start + " to " + end);
    }

    /**
     * Marks a failure record as resolved.
     *
     * @param actor    acting manager
     * @param recordId failure record ID
     */
    public void markResolved(User actor, String recordId) {
        FailureRecord record = getRecord(recordId);
        AccessGuard.requireVenueManager(actor, record.getBooking().getVenue());
        record.markResolved();
        failureRecordRepository.save(record);
    }

    private FailureRecord getRecord(String recordId) {
        return failureRecordRepository.findById(recordId)
                .orElseThrow(() -> new NotFoundException("Failure record not found: " + recordId));
    }
}
