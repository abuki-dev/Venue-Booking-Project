package evbms.ui;

import evbms.exception.EvbmsException;
import evbms.model.User;
import evbms.model.Venue;
import evbms.service.AppContext;
import java.util.List;

/**
 * Top-level console application loop for EVBMS.
 */
public class ConsoleApp {
    private final AppContext ctx;
    private final ConsoleIO io;

    /**
     * Creates a ConsoleApp.
     *
     * @param ctx application context
     * @param io  console IO helper
     */
    public ConsoleApp(AppContext ctx, ConsoleIO io) {
        this.ctx = ctx;
        this.io = io;
    }

    /**
     * Starts the main console loop.
     */
    public void run() {
        io.println("===========================================");
        io.println("  Event Venue Booking & Management System  ");
        io.println("===========================================");
        while (true) {
            io.println("\n=== MAIN MENU ===");
            io.println("1. Browse Venues");
            io.println("2. Register (Client)");
            io.println("3. Login");
            io.println("0. Exit");
            int choice = io.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        browsePublicVenues();
                        break;
                    case 2:
                        registerClient();
                        break;
                    case 3:
                        login();
                        break;
                    case 0:
                        io.println("Goodbye!");
                        return;
                    default:
                        io.println("Invalid option.");
                }
            } catch (EvbmsException e) {
                io.println("Error: " + e.getMessage());
            }
        }
    }

    private void browsePublicVenues() {
        List<Venue> venues = ctx.getVenueService().browseVenues(null, null, null, null);
        if (venues.isEmpty()) {
            io.println("No active venues available.");
            return;
        }
        for (Venue v : venues) {
            io.println(v.getVenueId() + " | " + v.getName() + " | " + v.getLocation()
                    + " | Cap: " + v.getCapacity() + " | Price/day: " + v.getPricePerDay());
        }
    }

    private void registerClient() {
        String name = io.readNonBlank("Full name: ");
        String email = io.readNonBlank("Email: ");
        String phone = io.readNonBlank("Phone: ");
        String password = io.readNonBlank("Password (8+ chars, letter + digit): ");
        User client = ctx.getAuthService().registerClient(name, email, phone, password);
        io.println("Registration successful! Your ID is " + client.getUserId());
    }

    private void login() {
        String email = io.readNonBlank("Email: ");
        String password = io.readNonBlank("Password: ");
        User user = ctx.getAuthService().login(email, password);
        io.println("Welcome, " + user.getName() + " (" + user.getRole() + ")");
        switch (user.getRole()) {
            case CLIENT:
                new ClientMenu(ctx, io).show();
                break;
            case MANAGER:
                new ManagerMenu(ctx, io).show();
                break;
            case STAFF:
                new StaffMenu(ctx, io).show();
                break;
            case ADMIN:
                new AdminMenu(ctx, io).show();
                break;
            default:
                break;
        }
    }
}
