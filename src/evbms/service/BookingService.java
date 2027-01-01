package evbms.service;

import evbms.exception.NotFoundException;
import evbms.exception.SlotUnavailableException;
import evbms.exception.ValidationException;
import evbms.model.AddOn;
import evbms.model.Booking;
import evbms.model.BookingStatus;
import evbms.model.Client;
import evbms.model.NotificationType;
import evbms.model.PaymentStatus;
import evbms.model.Role;
import evbms.model.User;
import evbms.model.Venue;
import evbms.repository.InMemoryBookingRepository;
import evbms.repository.InMemoryVenueRepository;
import evbms.util.AccessGuard;
import evbms.util.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages booking requests, concurrency-safe availability checks, holds, approvals, rejections, and cancellations.
 */
public class BookingService {
    private final InMemoryBookingRepository bookingRepository;
    private final InMemoryVenueRepository venueRepository;
    private final TaskService taskService;
    private final RefundService refundService;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final Clock clock;
    private final Map<String, Object> venueLocks = new ConcurrentHashMap<>();

    /**
     * Creates a BookingService.
     *
     * @param bookingRepository   booking repository
     * @param venueRepository     venue repository
     * @param taskService         task service
     * @param refundService       refund service
     * @param notificationService notification service
     * @param activityLogService  activity log service
     * @param clock               system clock
     */
    public BookingService(InMemoryBookingRepository bookingRepository,
            InMemoryVenueRepository venueRepository,
            TaskService taskService,
            RefundService refundService,
            NotificationService notificationService,
            ActivityLogService activityLogService,
            Clock clock) {
        this.bookingRepository = bookingRepository;
        this.venueRepository = venueRepository;
        this.taskService = taskService;
        this.refundService = refundService;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Previews the total price for a venue, date range, and selected add-ons (CLI-20/21).
     *
     * @param venueId venue ID
     * @param start   start date
     * @param end     end date
     * @param addOns  selected add-ons
     * @return calculated total
     */
    public double previewTotal(String venueId, LocalDate start, LocalDate end, List<AddOn> addOns) {
        Venue venue = getVenue(venueId);
        Validator.requireValidDateRange(start, end);
        Booking temp = new Booking();
        temp.setVenue(venue);
        temp.setStartDate(start);
        temp.setEndDate(end);
        temp.setAddOns(addOns);
        return temp.calculateTotal();
    }

    /**
     * Requests a new booking with per-venue locking to prevent double bookings (CLI-10..16, NFR-C5, NFR-M7).
     *
     * @param actor     acting client
     * @param venueId   venue ID
     * @param start     start date
     * @param end       end date
     * @param startTime start time
     * @param endTime   end time
     * @param guests    guest count
     * @param eventType event type
     * @param addOns    selected add-ons
     * @return created Booking
     */
    public Booking requestBooking(User actor, String venueId, LocalDate start, LocalDate end,
            LocalTime startTime, LocalTime endTime, int guests, String eventType, List<AddOn> addOns) {
        AccessGuard.requireRole(actor, Role.CLIENT);
        Client client = (Client) actor;
        Venue venue = getVenue(venueId);

        if (!venue.isActive()) {
            throw new ValidationException("Venue is not active.");
        }
        Validator.requireValidDateRange(start, end);
        LocalDate today = LocalDate.now(clock);
        if (start.isBefore(today)) {
            throw new ValidationException("Start date cannot be in the past.");
        }
        if (guests < 1 || guests > venue.getCapacity()) {
            throw new ValidationException("Guest count must be between 1 and " + venue.getCapacity() + ".");
        }
        if (addOns != null) {
            for (AddOn addOn : addOns) {
                if (!venue.getAddOns().contains(addOn)) {
                    throw new ValidationException("Add-on " + addOn.getName() + " does not belong to this venue.");
                }
            }
        }

        Object lock = venueLocks.computeIfAbsent(venueId, k -> new Object());
        synchronized (lock) {
            LocalDateTime now = LocalDateTime.now(clock);
            if (!venue.checkAvailability(start, end, now)) {
                throw new SlotUnavailableException("Selected dates are not available for " + venue.getName() + ".");
            }
            Booking booking = new Booking(
                    bookingRepository.nextId(),
                    client,
                    venue,
                    start,
                    end,
                    startTime,
                    endTime,
                    guests,
                    eventType,
                    BookingStatus.PENDING,
                    now);
            booking.setAddOns(addOns);
            booking.setTotalAmount(booking.calculateTotal());

            bookingRepository.save(booking);
            venue.addBooking(booking);
            venueRepository.save(venue);
            client.addBooking(booking);
            activityLogService.log(client, "Requested booking " + booking.getBookingId() + " for " + venue.getName());
            return booking;
        }
    }

    /**
     * Cancels a client's PENDING or PAYMENT_FAILED booking (CLI-35/36).
     *
     * @param actor     acting client
     * @param bookingId booking ID
     * @return cancelled Booking
     */
    public Booking cancelBooking(User actor, String bookingId) {
        Booking booking = getBooking(bookingId);
        AccessGuard.requireBookingClient(actor, booking);
        booking.cancel();
        bookingRepository.save(booking);
        notificationService.notify(booking.getVenue().getManager(), NotificationType.BOOKING,
                "Booking " + bookingId + " was cancelled by client " + actor.getName());
        activityLogService.log(actor, "Cancelled booking " + bookingId);
        return booking;
    }

    /**
     * Releases all PENDING bookings whose 15-minute hold has expired.
     *
     * @return number of released bookings
     */
    public int releaseExpiredHolds() {
        LocalDateTime now = LocalDateTime.now(clock);
        int count = 0;
        for (Booking b : bookingRepository.findAll()) {
            if (b.getStatus() == BookingStatus.PENDING && b.isHoldExpired(now)) {
                b.cancel();
                bookingRepository.save(b);
                count++;
            }
        }
        return count;
    }

    /**
     * Manager approves a PAYMENT_VERIFIED booking and creates 3 default tasks (MGR-13).
     *
     * @param actor     acting manager
     * @param bookingId booking ID
     * @return confirmed Booking
     */
    public Booking approveBooking(User actor, String bookingId) {
        Booking booking = getBooking(bookingId);
        AccessGuard.requireVenueManager(actor, booking.getVenue());
        booking.approve();
        bookingRepository.save(booking);
        taskService.createDefaultTasksForBooking(booking);
        notificationService.notify(booking.getClient(), NotificationType.BOOKING,
                "Your booking " + bookingId + " for " + booking.getVenue().getName() + " has been CONFIRMED.");
        activityLogService.log(actor, "Approved booking " + bookingId);
        return booking;
    }

    /**
     * Manager rejects a booking with a reason and creates a refund if already paid (MGR-10, CLI-27).
     *
     * @param actor     acting manager
     * @param bookingId booking ID
     * @param reason    rejection reason
     * @return rejected Booking
     */
    public Booking rejectBooking(User actor, String bookingId, String reason) {
        Booking booking = getBooking(bookingId);
        AccessGuard.requireVenueManager(actor, booking.getVenue());
        boolean wasPaid = booking.getStatus() == BookingStatus.PAYMENT_VERIFIED;
        booking.reject(reason);
        bookingRepository.save(booking);
        if (wasPaid) {
            refundService.createRefundForBooking(booking);
        }
        notificationService.notify(booking.getClient(), NotificationType.BOOKING,
                "Your booking " + bookingId + " was REJECTED. Reason: " + reason);
        activityLogService.log(actor, "Rejected booking " + bookingId + " (" + reason + ")");
        return booking;
    }

    /**
     * Manager marks a CONFIRMED booking as NOT_HELD and triggers refund creation (MGR-42).
     *
     * @param actor     acting manager
     * @param bookingId booking ID
     * @return updated Booking
     */
    public Booking markEventNotHeld(User actor, String bookingId) {
        Booking booking = getBooking(bookingId);
        AccessGuard.requireVenueManager(actor, booking.getVenue());
        booking.markEventNotHeld();
        bookingRepository.save(booking);
        refundService.createRefundForBooking(booking);
        notificationService.notify(booking.getClient(), NotificationType.BOOKING,
                "Event for booking " + bookingId + " was marked NOT_HELD. A refund has been requested.");
        activityLogService.log(actor, "Marked booking " + bookingId + " as NOT_HELD");
        return booking;
    }

    /**
     * Returns bookings for the acting client (CLI-32..34).
     *
     * @param actor acting client
     * @return list of client bookings
     */
    public List<Booking> getClientBookings(User actor) {
        AccessGuard.requireRole(actor, Role.CLIENT);
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookingRepository.findAll()) {
            if (b.getClient() != null && actor.getUserId().equals(b.getClient().getUserId())) {
                result.add(b);
            }
        }
        return result;
    }

    /**
     * Filters bookings for a manager's venues by optional date, booking status, and payment status (MGR-14).
     *
     * @param actor         acting manager
     * @param date          optional date filter
     * @param status        optional booking status
     * @param paymentStatus optional payment status
     * @return matching bookings
     */
    public List<Booking> filterManagerBookings(User actor, LocalDate date, BookingStatus status,
            PaymentStatus paymentStatus) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookingRepository.findAll()) {
            if (b.getVenue() == null || b.getVenue().getManager() == null
                    || !actor.getUserId().equals(b.getVenue().getManager().getUserId())) {
                continue;
            }
            if (date != null && (b.getStartDate().isAfter(date) || b.getEndDate().isBefore(date))) {
                continue;
            }
            if (status != null && b.getStatus() != status) {
                continue;
            }
            if (paymentStatus != null) {
                boolean hasPaymentStatus = b.getPayments().stream().anyMatch(p -> p.getStatus() == paymentStatus);
                if (!hasPaymentStatus) {
                    continue;
                }
            }
            result.add(b);
        }
        return result;
    }

    /**
     * Finds a booking by ID.
     *
     * @param bookingId booking ID
     * @return Booking
     */
    public Booking getBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
    }

    private Venue getVenue(String venueId) {
        return venueRepository.findById(venueId)
                .orElseThrow(() -> new NotFoundException("Venue not found: " + venueId));
    }
}
