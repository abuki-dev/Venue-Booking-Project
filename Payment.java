package evbms.model;

import evbms.gateway.PaymentGateway;
import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a payment transaction for a booking.
 */
public class Payment {
    private String paymentId;
    private String transactionId;
    private double amount;
    private PaymentMethod method;
    private PaymentStatus status = PaymentStatus.PENDING;
    private LocalDateTime paidAt;
    private Booking booking;
    private Refund refund;

    /**
     * Default no-arg constructor.
     */
    public Payment() {
    }

    /**
     * Full constructor.
     *
     * @param paymentId     unique payment ID
     * @param transactionId external transaction ID
     * @param amount        payment amount
     * @param method        payment method
     * @param booking       associated booking
     * @param paidAt        timestamp
     */
    public Payment(String paymentId, String transactionId, double amount, PaymentMethod method,
            Booking booking, LocalDateTime paidAt) {
        setPaymentId(paymentId);
        setTransactionId(transactionId);
        setAmount(amount);
        this.method = method;
        this.booking = booking;
        this.paidAt = paidAt;
    }

    /**
     * Verifies this payment against the given PaymentGateway and updates status.
     *
     * @param gateway payment gateway
     * @return true if verified, false if declined
     */
    public boolean verifyPayment(PaymentGateway gateway) {
        boolean ok = gateway.verifyTransaction(transactionId, amount);
        this.status = ok ? PaymentStatus.VERIFIED : PaymentStatus.FAILED;
        return ok;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = Validator.requireNonBlank(paymentId, "Payment ID");
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = Validator.requireNonBlank(transactionId, "Transaction ID");
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        Validator.requirePositive(amount, "Payment amount");
        this.amount = amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Refund getRefund() {
        return refund;
    }

    public void setRefund(Refund refund) {
        this.refund = refund;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Payment)) {
            return false;
        }
        Payment payment = (Payment) o;
        return Objects.equals(paymentId, payment.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }

    @Override
    public String toString() {
        return "Payment{paymentId='" + paymentId + "', transactionId='" + transactionId
                + "', amount=" + amount + ", method=" + method + ", status=" + status + "}";
    }
}
