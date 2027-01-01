package evbms.model;

import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Tracks a failed payment for manager follow-up.
 */
public class FailureRecord {
    private String recordId;
    private Booking booking;
    private Payment payment;
    private String reason;
    private LocalDateTime createdAt;
    private FailureStatus status = FailureStatus.OPEN;
    private String recommendation;

    /**
     * Default no-arg constructor.
     */
    public FailureRecord() {
    }

    /**
     * Full constructor.
     *
     * @param recordId  unique record ID
     * @param booking   associated booking
     * @param payment   associated failed payment
     * @param reason    failure reason
     * @param createdAt creation timestamp
     */
    public FailureRecord(String recordId, Booking booking, Payment payment, String reason, LocalDateTime createdAt) {
        setRecordId(recordId);
        this.booking = booking;
        this.payment = payment;
        setReason(reason);
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    /**
     * Marks that the client has been contacted.
     */
    public void contactClient() {
        this.status = FailureStatus.CLIENT_CONTACTED;
    }

    /**
     * Marks the failure record as resolved.
     */
    public void markResolved() {
        this.status = FailureStatus.RESOLVED;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = Validator.requireNonBlank(recordId, "Record ID");
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = Validator.requireNonBlank(reason, "Failure reason");
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public FailureStatus getStatus() {
        return status;
    }

    public void setStatus(FailureStatus status) {
        this.status = status;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FailureRecord)) {
            return false;
        }
        FailureRecord that = (FailureRecord) o;
        return Objects.equals(recordId, that.recordId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordId);
    }

    @Override
    public String toString() {
        return "FailureRecord{recordId='" + recordId + "', reason='" + reason + "', status=" + status + "}";
    }
}
