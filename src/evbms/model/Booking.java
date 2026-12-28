package evbms.model;

import evbms.exception.ConflictException;
import evbms.exception.InvalidStateException;
import evbms.util.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a venue booking request and its lifecycle state.
 */
public class Booking {
    public static final int HOLD_MINUTES = 15;

    private String bookingId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int guestCount;
    private String eventType;
    private BookingStatus status = BookingStatus.PENDING;
    private double totalAmount;
    private String rejectionReason;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime createdAt;
    private Client client;
    private Venue venue;
    private List<AddOn> addOns = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();

    /**
     * Default no-arg constructor.
     */
    public Booking() {
    }

    /**
     * Full constructor.
     *
     * @param bookingId  unique booking ID
     * @param client     client
     * @param venue      venue
     * @param startDate  start date
     * @param endDate    end date
     * @param startTime  start time
     * @param endTime    end time
     * @param guestCount guest count
     * @param eventType  event type
     * @param status     initial status
     * @param createdAt  creation timestamp
     */
    public Booking(String bookingId, Client client, Venue venue, LocalDate startDate, LocalDate endDate,
            LocalTime startTime, LocalTime endTime, int guestCount, String eventType,
            BookingStatus status, LocalDateTime createdAt) {
        setBookingId(bookingId);
        this.client = client;
        this.venue = venue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
        setGuestCount(guestCount);
        this.eventType = eventType;
        this.status = status == null ? BookingStatus.PENDING : status;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.holdExpiresAt = this.createdAt.plusMinutes(HOLD_MINUTES);
        this.totalAmount = calculateTotal();
    }

    /**
     * Calculates total amount: sum of venue.priceForDate(d) for every day from startDate to endDate INCLUSIVE
     * plus selected add-on prices (CLI-18/19).
     *
     * @return calculated total amount
     */
    public double calculateTotal() {
        if (venue == null || startDate == null || endDate == null) {
            return 0.0;
        }
        double total = 0.0;
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            total += venue.priceForDate(current);
            current = current.plusDays(1);
        }
        for (AddOn addOn : addOns) {
            total += addOn.getPrice();
        }
        return total;
    }

    /**
     * Checks whether this booking overlaps with another booking on the same venue.
     *
     * @param other another booking
     * @return true if same venue and date ranges intersect
     */
    public boolean overlaps(Booking other) {
        if (other == null || this.venue == null || other.venue == null) {
            return false;
        }
        if (!Objects.equals(this.venue.getVenueId(), other.venue.getVenueId())) {
            return false;
        }
        return overlapsDates(other.startDate, other.endDate);
    }

    /**
     * Checks whether this booking's date range intersects [start, end].
     *
     * @param start start date
     * @param end   end date
     * @return true if ranges intersect
     */
    public boolean overlapsDates(LocalDate start, LocalDate end) {
        if (startDate == null || endDate == null || start == null || end == null) {
            return false;
        }
        return !end.isBefore(startDate) && !start.isAfter(endDate);
    }

    /**
     * Checks whether this booking currently blocks venue dates.
     *
     * @param now current timestamp
     * @return true if CONFIRMED, PAYMENT_VERIFIED, or PENDING with unexpired hold
     */
    public boolean blocksDates(LocalDateTime now) {
        if (status == BookingStatus.CONFIRMED || status == BookingStatus.PAYMENT_VERIFIED) {
            return true;
        }
        if (status == BookingStatus.PENDING) {
            return !isHoldExpired(now);
        }
        return false;
    }

    /**
     * Checks whether the 15-minute payment hold has expired.
     *
     * @param now current timestamp
     * @return true if expired
     */
    public boolean isHoldExpired(LocalDateTime now) {
        if (holdExpiresAt == null) {
            return false;
        }
        return !now.isBefore(holdExpiresAt);
    }

    /**
     * Approves a PAYMENT_VERIFIED booking after re-checking overlap against CONFIRMED bookings.
     */
    public void approve() {
        if (status != BookingStatus.PAYMENT_VERIFIED) {
            throw new InvalidStateException("Only PAYMENT_VERIFIED bookings can be approved.");
        }
        if (venue != null) {
            for (Booking other : venue.getBookings()) {
                if (other != this && other.getStatus() == BookingStatus.CONFIRMED && this.overlaps(other)) {
                    throw new ConflictException("Slot is already confirmed for another booking.");
                }
            }
        }
        this.status = BookingStatus.CONFIRMED;
    }

    /**
     * Rejects a booking with a required reason (MGR-10).
     *
     * @param reason rejection reason
     */
    public void reject(String reason) {
        if (status != BookingStatus.PENDING
                && status != BookingStatus.PAYMENT_VERIFIED
                && status != BookingStatus.PAYMENT_FAILED) {
            throw new InvalidStateException("Cannot reject booking in status " + status + ".");
        }
        this.rejectionReason = Validator.requireNonBlank(reason, "Rejection reason");
        this.status = BookingStatus.REJECTED;
    }

    /**
     * Cancels a booking if it is PENDING or PAYMENT_FAILED (CLI-35/36).
     */
    public void cancel() {
        if (status != BookingStatus.PENDING && status != BookingStatus.PAYMENT_FAILED) {
            throw new InvalidStateException("Cannot cancel booking in status " + status + ".");
        }
        this.status = BookingStatus.CANCELLED;
    }

    /**
     * Marks booking as PAYMENT_VERIFIED.
     */
    public void markPaymentVerified() {
        if (status != BookingStatus.PENDING && status != BookingStatus.PAYMENT_FAILED) {
            throw new InvalidStateException("Cannot mark payment verified from status " + status + ".");
        }
        this.status = BookingStatus.PAYMENT_VERIFIED;
    }

    /**
     * Marks booking as PAYMENT_FAILED.
     */
    public void markPaymentFailed() {
        if (status != BookingStatus.PENDING && status != BookingStatus.PAYMENT_FAILED) {
            throw new InvalidStateException("Cannot mark payment failed from status " + status + ".");
        }
        this.status = BookingStatus.PAYMENT_FAILED;
    }

    /**
     * Marks a CONFIRMED booking as NOT_HELD.
     */
    public void markEventNotHeld() {
        if (status != BookingStatus.CONFIRMED) {
            throw new InvalidStateException("Only CONFIRMED bookings can be marked as NOT_HELD.");
        }
        this.status = BookingStatus.NOT_HELD;
    }

    /**
     * Marks a booking as REFUNDED.
     */
    public void markRefunded() {
        if (status != BookingStatus.NOT_HELD && status != BookingStatus.REJECTED) {
            throw new InvalidStateException("Only NOT_HELD or REJECTED bookings can be marked REFUNDED.");
        }
        this.status = BookingStatus.REFUNDED;
    }

    /**
     * Adds a payment to this booking.
     *
     * @param payment payment
     */
    public void addPayment(Payment payment) {
        if (payment != null && !this.payments.contains(payment)) {
            this.payments.add(payment);
        }
    }

    /**
     * Adds a task to this booking.
     *
     * @param task task
     */
    public void addTask(Task task) {
        if (task != null && !this.tasks.contains(task)) {
            this.tasks.add(task);
        }
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = Validator.requireNonBlank(bookingId, "Booking ID");
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(int guestCount) {
        Validator.requirePositiveInt(guestCount, "Guest count");
        this.guestCount = guestCount;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        Validator.requireNonNegative(totalAmount, "Total amount");
        this.totalAmount = totalAmount;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getHoldExpiresAt() {
        return holdExpiresAt;
    }

    public void setHoldExpiresAt(LocalDateTime holdExpiresAt) {
        this.holdExpiresAt = holdExpiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    public List<AddOn> getAddOns() {
        return Collections.unmodifiableList(addOns);
    }

    public void setAddOns(List<AddOn> addOns) {
        this.addOns = addOns == null ? new ArrayList<>() : new ArrayList<>(addOns);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments == null ? new ArrayList<>() : new ArrayList<>(payments);
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks == null ? new ArrayList<>() : new ArrayList<>(tasks);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Booking)) {
            return false;
        }
        Booking booking = (Booking) o;
        return Objects.equals(bookingId, booking.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }

    @Override
    public String toString() {
        return "Booking{bookingId='" + bookingId + "', venue=" + (venue != null ? venue.getName() : "null")
                + ", startDate=" + startDate + ", endDate=" + endDate
                + ", status=" + status + ", totalAmount=" + totalAmount + "}";
    }
}
