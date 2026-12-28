package evbms.ui;

import evbms.exception.EvbmsException;
import evbms.model.AddOn;
import evbms.model.Booking;
import evbms.model.Notification;
import evbms.model.Payment;
import evbms.model.PaymentMethod;
import evbms.model.User;
import evbms.model.Venue;
import evbms.service.AppContext;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Console menu for Client users.
 */
public class ClientMenu {
    private final AppContext ctx;
    private final ConsoleIO io;

    /**
     * Creates a ClientMenu.
     *
     * @param ctx application context
     * @param io  console IO helper
     */
    public ClientMenu(AppContext ctx, ConsoleIO io) {
        this.ctx = ctx;
        this.io = io;
    }

    /**
     * Runs the client menu loop until logout or session expiry.
     */
    public void show() {
        while (true) {
            User actor = ctx.getSessionManager().requireActiveSession();
            io.println("\n=== CLIENT MENU (" + actor.getName() + ") ===");
            io.println("1. Search & Filter Venues");
            io.println("2. Venue Details & Availability Calendar");
            io.println("3. Price Preview");
            io.println("4. Request Booking");
            io.println("5. Pay for Booking");
            io.println("6. Contact Manager");
            io.println("7. Cancel Booking");
            io.println("8. My Bookings & Status");
            io.println("9. Notifications");
            io.println("10. Update Profile");
            io.println("11. Change Password");
            io.println("0. Logout");

            int choice = io.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        browseVenues();
                        break;
                    case 2:
                        venueDetailsAndCalendar();
                        break;
                    case 3:
                        pricePreview();
                        break;
                    case 4:
                        requestBooking(actor);
                        break;
                    case 5:
                        payBooking(actor);
                        break;
                    case 6:
                        contactManager(actor);
                        break;
                    case 7:
                        cancelBooking(actor);
                        break;
                    case 8:
                        myBookings(actor);
                        break;
                    case 9:
                        notifications(actor);
                        break;
                    case 10:
                        updateProfile(actor);
                        break;
                    case 11:
                        changePassword(actor);
                        break;
                    case 0:
                        ctx.getAuthService().logout(actor);
                        io.println("Logged out.");
                        return;
                    default:
                        io.println("Invalid option.");
                }
            } catch (EvbmsException e) {
                io.println("Error: " + e.getMessage());
            }
        }
    }

    private void browseVenues() {
        Integer minCap = io.readOptionalInt("Min capacity (blank for any): ");
        String loc = io.readLine("Location filter (blank for any): ");
        Double maxPrice = io.readOptionalDouble("Max price per day (blank for any): ");
        List<Venue> venues = ctx.getVenueService().browseVenues(null, minCap, loc, maxPrice);
        if (venues.isEmpty()) {
            io.println("No matching venues found.");
            return;
        }
        for (Venue v : venues) {
            io.println(v.getVenueId() + " | " + v.getName() + " | " + v.getLocation()
                    + " | Cap: " + v.getCapacity() + " | Price/day: " + v.getPricePerDay());
        }
    }

    private void venueDetailsAndCalendar() {
        String venueId = io.readNonBlank("Venue ID: ");
        Venue v = ctx.getVenueService().getVenueDetails(venueId);
        io.println(v.toString());
        io.println("Add-ons: " + v.getAddOns());
        YearMonth ym = io.readYearMonth("Calendar month");
        Map<LocalDate, String> cal = ctx.getVenueService().getAvailabilityCalendar(venueId, ym);
        for (Map.Entry<LocalDate, String> entry : cal.entrySet()) {
            io.println(entry.getKey() + ": " + entry.getValue());
        }
    }

    private void pricePreview() {
        String venueId = io.readNonBlank("Venue ID: ");
        LocalDate start = io.readDate("Start date");
        LocalDate end = io.readDate("End date");
        List<AddOn> selected = selectAddOns(ctx.getVenueService().getVenueDetails(venueId));
        double total = ctx.getBookingService().previewTotal(venueId, start, end, selected);
        io.println("Estimated Total: " + total);
    }

    private void requestBooking(User actor) {
        String venueId = io.readNonBlank("Venue ID: ");
        Venue v = ctx.getVenueService().getVenueDetails(venueId);
        LocalDate start = io.readDate("Start date");
        LocalDate end = io.readDate("End date");
        LocalTime startTime = io.readTime("Start time");
        LocalTime endTime = io.readTime("End time");
        int guests = io.readInt("Guest count: ");
        String eventType = io.readNonBlank("Event type: ");
        List<AddOn> selected = selectAddOns(v);
        Booking b = ctx.getBookingService().requestBooking(actor, venueId, start, end,
                startTime, endTime, guests, eventType, selected);
        io.println("Booking created: " + b.getBookingId() + " | Total: " + b.getTotalAmount()
                + " | Hold expires at: " + b.getHoldExpiresAt());
    }

    private List<AddOn> selectAddOns(Venue venue) {
        List<AddOn> selected = new ArrayList<>();
        if (venue.getAddOns().isEmpty()) {
            return selected;
        }
        io.println("Available Add-ons:");
        for (int i = 0; i < venue.getAddOns().size(); i++) {
            AddOn a = venue.getAddOns().get(i);
            io.println((i + 1) + ". " + a.getName() + " (" + a.getPrice() + ")");
        }
        String input = io.readLine("Enter add-on numbers comma-separated (blank for none): ");
        if (!input.isEmpty()) {
            for (String part : input.split(",")) {
                try {
                    int idx = Integer.parseInt(part.trim()) - 1;
                    if (idx >= 0 && idx < venue.getAddOns().size()) {
                        selected.add(venue.getAddOns().get(idx));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return selected;
    }

    private void payBooking(User actor) {
        String bookingId = io.readNonBlank("Booking ID: ");
        io.println("Methods: 1. TELEBIRR  2. CBE  3. OTHER_BANK");
        int m = io.readInt("Choose method: ");
        PaymentMethod method = m == 2 ? PaymentMethod.CBE : (m == 3 ? PaymentMethod.OTHER_BANK : PaymentMethod.TELEBIRR);
        String txId = io.readNonBlank("Transaction ID: ");
        Payment p = ctx.getPaymentService().pay(actor, bookingId, method, txId);
        io.println("Payment result: " + p.getStatus() + " (ID: " + p.getPaymentId() + ")");
    }

    private void contactManager(User actor) {
        String bookingId = io.readNonBlank("Booking ID: ");
        String msg = io.readNonBlank("Message: ");
        ctx.getPaymentService().contactManager(actor, bookingId, msg);
        io.println("Message sent to manager.");
    }

    private void cancelBooking(User actor) {
        String bookingId = io.readNonBlank("Booking ID: ");
        Booking b = ctx.getBookingService().cancelBooking(actor, bookingId);
        io.println("Booking " + b.getBookingId() + " status: " + b.getStatus());
    }

    private void myBookings(User actor) {
        List<Booking> list = ctx.getBookingService().getClientBookings(actor);
        if (list.isEmpty()) {
            io.println("No bookings found.");
            return;
        }
        for (Booking b : list) {
            io.println(b.toString());
        }
    }

    private void notifications(User actor) {
        List<Notification> list = ctx.getNotificationService().getMyNotifications(actor);
        if (list.isEmpty()) {
            io.println("No notifications.");
            return;
        }
        for (Notification n : list) {
            io.println(n.toString());
            ctx.getNotificationService().markAsRead(actor, n.getNotificationId());
        }
    }

    private void updateProfile(User actor) {
        String name = io.readNonBlank("New name: ");
        String phone = io.readNonBlank("New phone: ");
        ctx.getAuthService().updateProfile(actor, name, phone);
        io.println("Profile updated.");
    }

    private void changePassword(User actor) {
        String oldPw = io.readNonBlank("Current password: ");
        String newPw = io.readNonBlank("New password: ");
        ctx.getAuthService().changePassword(actor, oldPw, newPw);
        io.println("Password changed.");
    }
}
