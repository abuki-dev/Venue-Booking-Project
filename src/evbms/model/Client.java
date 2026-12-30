package evbms.model;

import evbms.util.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Client user who browses venues, requests bookings, and makes payments.
 */
public class Client extends User {
    private List<Booking> bookings = new ArrayList<>();

    /**
     * Default no-arg constructor.
     */
    public Client() {
        super();
    }

    /**
     * Full constructor for Client.
     *
     * @param userId       unique user ID
     * @param name         full name
     * @param email        email address
     * @param phone        phone number
     * @param passwordHash hashed password
     * @param active       active flag
     */
    public Client(String userId, String name, String email, String phone, String passwordHash, boolean active) {
        super(userId, name, email, phone, passwordHash, active);
    }

    @Override
    public Role getRole() {
        return Role.CLIENT;
    }

    /**
     * Validates registration fields for this client (CLI-01).
     */
    public void register() {
        Validator.requireNonBlank(getName(), "Name");
        Validator.requireValidEmail(getEmail());
        Validator.requireValidPhone(getPhone());
        Validator.requireNonBlank(getPasswordHash(), "Password");
    }

    /**
     * Creates a booking request with default times and guest count.
     *
     * @param venue target venue
     * @param start start date
     * @param end   end date
     * @return created Booking
     */
    public Booking requestBooking(Venue venue, LocalDate start, LocalDate end) {
        return requestBooking(venue, start, end, LocalTime.of(9, 0), LocalTime.of(17, 0), 1, "General", null);
    }

    /**
     * Creates a booking request with full event details.
     *
     * @param venue     target venue
     * @param start     start date
     * @param end       end date
     * @param startTime event start time
     * @param endTime   event end time
     * @param guests    guest count
     * @param eventType event type
     * @param addOns    selected add-ons
     * @return created Booking
     */
    public Booking requestBooking(Venue venue, LocalDate start, LocalDate end,
            LocalTime startTime, LocalTime endTime, int guests, String eventType, List<AddOn> addOns) {
        Booking booking = new Booking();
        booking.setClient(this);
        booking.setVenue(venue);
        booking.setStartDate(start);
        booking.setEndDate(end);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setGuestCount(guests);
        booking.setEventType(eventType);
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        if (addOns != null) {
            booking.setAddOns(addOns);
        }
        booking.setTotalAmount(booking.calculateTotal());
        this.bookings.add(booking);
        return booking;
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings == null ? new ArrayList<>() : new ArrayList<>(bookings);
    }

    /**
     * Adds a booking to this client's list.
     *
     * @param booking booking to add
     */
    public void addBooking(Booking booking) {
        if (booking != null && !this.bookings.contains(booking)) {
            this.bookings.add(booking);
        }
    }
}
