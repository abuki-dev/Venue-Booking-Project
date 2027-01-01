package evbms.model;

import evbms.exception.InvalidStateException;
import evbms.gateway.PaymentGateway;
import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a refund associated with a verified payment.
 */
public class Refund {
    private String refundId;
    private double amount;
    private RefundStatus status = RefundStatus.REQUESTED;
    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime completedAt;
    private String rejectionReason;
    private Payment payment;

    /**
     * Default no-arg constructor.
     */
    public Refund() {
    }

    /**
     * Full constructor.
     *
     * @param refundId    unique refund ID
     * @param amount      refund amount
     * @param payment     associated payment
     * @param requestedAt request timestamp
     */
    public Refund(String refundId, double amount, Payment payment, LocalDateTime requestedAt) {
        setRefundId(refundId);
        setAmount(amount);
        this.payment = payment;
        this.requestedAt = requestedAt == null ? LocalDateTime.now() : requestedAt;
    }

    /**
     * Approves a REQUESTED refund.
     */
    public void approve() {
        if (status != RefundStatus.REQUESTED) {
            throw new InvalidStateException("Only REQUESTED refunds can be approved.");
        }
        this.status = RefundStatus.APPROVED;
        this.approvedAt = LocalDateTime.now();
    }

    /**
     * Rejects a REQUESTED refund with a reason.
     *
     * @param reason rejection reason
     */
    public void reject(String reason) {
        if (status != RefundStatus.REQUESTED) {
            throw new InvalidStateException("Only REQUESTED refunds can be rejected.");
        }
        this.rejectionReason = Validator.requireNonBlank(reason, "Rejection reason");
        this.status = RefundStatus.REJECTED;
    }

    /**
     * Completes an APPROVED refund without a gateway call.
     */
    public void complete() {
        if (status != RefundStatus.APPROVED) {
            throw new InvalidStateException("Only APPROVED refunds can be completed.");
        }
        this.status = RefundStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        if (payment != null) {
            payment.setStatus(PaymentStatus.REFUNDED);
        }
    }

    /**
     * Completes an APPROVED refund through the given PaymentGateway.
     *
     * @param gateway payment gateway
     * @return true if gateway refund succeeded
     */
    public boolean complete(PaymentGateway gateway) {
        if (status != RefundStatus.APPROVED) {
            throw new InvalidStateException("Only APPROVED refunds can be completed.");
        }
        String txId = payment != null ? payment.getTransactionId() : null;
        boolean ok = gateway.refund(txId, amount);
        if (ok) {
            complete();
        }
        return ok;
    }

    public String getRefundId() {
        return refundId;
    }

    public void setRefundId(String refundId) {
        this.refundId = Validator.requireNonBlank(refundId, "Refund ID");
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        Validator.requirePositive(amount, "Refund amount");
        this.amount = amount;
    }

    public RefundStatus getStatus() {
        return status;
    }

    public void setStatus(RefundStatus status) {
        this.status = status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Refund)) {
            return false;
        }
        Refund refund = (Refund) o;
        return Objects.equals(refundId, refund.refundId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(refundId);
    }

    @Override
    public String toString() {
        return "Refund{refundId='" + refundId + "', amount=" + amount + ", status=" + status + "}";
    }
}
