package evbms.model;

import evbms.exception.AccessDeniedException;
import evbms.util.Validator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manager user who manages assigned venues, bookings, staff tasks, issues, and refunds.
 */
public class Manager extends User {
    private List<Venue> venues = new ArrayList<>();

    /**
     * Default no-arg constructor.
     */
    public Manager() {
        super();
    }

    /**
     * Full constructor for Manager.
     *
     * @param userId       unique user ID
     * @param name         full name
     * @param email        email address
     * @param phone        phone number
     * @param passwordHash hashed password
     * @param active       active flag
     */
    public Manager(String userId, String name, String email, String phone, String passwordHash, boolean active) {
        super(userId, name, email, phone, passwordHash, active);
    }

    @Override
    public Role getRole() {
        return Role.MANAGER;
    }

    private void requireOwnsVenue(Venue venue) {
        if (venue == null || venue.getManager() == null
                || !getUserId().equals(venue.getManager().getUserId())) {
            throw new AccessDeniedException("Manager does not own venue.");
        }
    }

    /**
     * Approves a payment-verified booking for an owned venue.
     *
     * @param booking booking to approve
     */
    public void approveBooking(Booking booking) {
        requireOwnsVenue(booking.getVenue());
        booking.approve();
    }

    /**
     * Rejects a booking for an owned venue with a required reason.
     *
     * @param booking booking to reject
     * @param reason  rejection reason
     */
    public void rejectBooking(Booking booking, String reason) {
        requireOwnsVenue(booking.getVenue());
        booking.reject(reason);
    }

    /**
     * Assigns a task to a staff member of the same managed venue.
     *
     * @param task  task to assign
     * @param staff target staff member
     */
    public void assignTask(Task task, Staff staff) {
        if (task.getBooking() != null) {
            requireOwnsVenue(task.getBooking().getVenue());
        }
        if (staff == null || staff.getAssignedVenue() == null) {
            throw new AccessDeniedException("Staff must be assigned to a venue.");
        }
        requireOwnsVenue(staff.getAssignedVenue());
        task.reassign(staff);
    }

    /**
     * Marks a confirmed booking as not held.
     *
     * @param booking booking to mark
     */
    public void markEventNotHeld(Booking booking) {
        requireOwnsVenue(booking.getVenue());
        booking.markEventNotHeld();
    }

    /**
     * Approves a refund request for a booking at an owned venue.
     *
     * @param refund refund to approve
     */
    public void approveRefund(Refund refund) {
        if (refund.getPayment() != null && refund.getPayment().getBooking() != null) {
            requireOwnsVenue(refund.getPayment().getBooking().getVenue());
        }
        refund.approve();
    }

    /**
     * Responds to a venue issue at an owned venue.
     *
     * @param issue venue issue
     * @param reply manager reply
     */
    public void respondToIssue(VenueIssue issue, String reply) {
        requireOwnsVenue(issue.getVenue());
        issue.respond(reply);
    }

    /**
     * Recommends an alternative date range for a booking.
     *
     * @param booking booking
     * @param start   recommended start date
     * @param end     recommended end date
     * @return formatted recommendation message
     */
    public String recommendAnotherTime(Booking booking, LocalDate start, LocalDate end) {
        requireOwnsVenue(booking.getVenue());
        Validator.requireValidDateRange(start, end);
        return "Recommended alternative dates for " + booking.getVenue().getName() + ": " + start + " to " + end;
    }

    /**
     * Contacts a client regarding a booking at an owned venue.
     *
     * @param booking target booking
     * @param message message text
     * @return formatted message
     */
    public String contactClient(Booking booking, String message) {
        requireOwnsVenue(booking.getVenue());
        return Validator.requireNonBlank(message, "Message");
    }

    /**
     * Updates the daily price of an owned venue.
     *
     * @param venue    owned venue
     * @param newPrice new price per day
     */
    public void setPrice(Venue venue, double newPrice) {
        requireOwnsVenue(venue);
        venue.setPricePerDay(newPrice, getName());
    }

    /**
     * Adds a pricing rule to an owned venue.
     *
     * @param venue owned venue
     * @param rule  pricing rule
     */
    public void addPricingRule(Venue venue, PricingRule rule) {
        requireOwnsVenue(venue);
        venue.addPricingRule(rule);
    }

    /**
     * Returns pending/payment-verified bookings across owned venues.
     *
     * @return list of pending bookings
     */
    public List<Booking> viewPendingBookings() {
        List<Booking> result = new ArrayList<>();
        for (Venue venue : venues) {
            for (Booking b : venue.getBookings()) {
                if (b.getStatus() == BookingStatus.PENDING || b.getStatus() == BookingStatus.PAYMENT_VERIFIED) {
                    result.add(b);
                }
            }
        }
        return result;
    }

    /**
     * Returns staff members assigned to owned venues.
     *
     * @return list of staff
     */
    public List<Staff> viewStaff() {
        List<Staff> result = new ArrayList<>();
        for (Venue venue : venues) {
            for (Staff s : venue.getStaffMembers()) {
                if (!result.contains(s)) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    public List<Venue> getVenues() {
        return Collections.unmodifiableList(venues);
    }

    public void setVenues(List<Venue> venues) {
        this.venues = venues == null ? new ArrayList<>() : new ArrayList<>(venues);
    }

    /**
     * Adds a venue to this manager's managed list.
     *
     * @param venue venue to add
     */
    public void addVenue(Venue venue) {
        if (venue != null && !this.venues.contains(venue)) {
            this.venues.add(venue);
        }
    }
}
