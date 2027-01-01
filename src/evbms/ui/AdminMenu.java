package evbms.ui;

import evbms.exception.EvbmsException;
import evbms.model.ActivityLog;
import evbms.model.Booking;
import evbms.model.Payment;
import evbms.model.PaymentMethod;
import evbms.model.Refund;
import evbms.model.Role;
import evbms.model.User;
import evbms.service.AppContext;
import evbms.service.DataSnapshotExporter;
import java.io.IOException;
import java.nio.file.Paths;

/**
 * Console menu for Admin users.
 */
public class AdminMenu {
    private final AppContext ctx;
    private final ConsoleIO io;

    /**
     * Creates an AdminMenu.
     *
     * @param ctx application context
     * @param io  console IO helper
     */
    public AdminMenu(AppContext ctx, ConsoleIO io) {
        this.ctx = ctx;
        this.io = io;
    }

    /**
     * Runs the admin menu loop.
     */
    public void show() {
        while (true) {
            User actor = ctx.getSessionManager().requireActiveSession();
            io.println("\n=== ADMIN MENU (" + actor.getName() + ") ===");
            io.println("1. List Users");
            io.println("2. Create Manager / Staff");
            io.println("3. Deactivate / Reactivate User");
            io.println("4. Reset User Password");
            io.println("5. Manage Categories & Payment Options");
            io.println("6. View All Bookings");
            io.println("7. View Payments & Refunds (Read-Only)");
            io.println("8. System Reports");
            io.println("9. View Activity Log");
            io.println("10. Export Data Snapshot");
            io.println("0. Logout");

            int choice = io.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        for (User u : ctx.getAdminService().listUsers(actor, null, null)) {
                            io.println(u.toString());
                        }
                        break;
                    case 2:
                        createUser(actor);
                        break;
                    case 3:
                        toggleUser(actor);
                        break;
                    case 4:
                        String uid = io.readNonBlank("User ID: ");
                        String pw = io.readNonBlank("New password: ");
                        ctx.getAdminService().resetPassword(actor, uid, pw);
                        io.println("Password reset.");
                        break;
                    case 5:
                        manageCategoriesAndPayments(actor);
                        break;
                    case 6:
                        for (Booking b : ctx.getAdminService().viewAllBookings(actor, null)) {
                            io.println(b.toString());
                        }
                        break;
                    case 7:
                        for (Payment p : ctx.getAdminService().viewAllPayments(actor)) {
                            io.println(p.toString());
                        }
                        for (Refund r : ctx.getAdminService().viewAllRefunds(actor)) {
                            io.println(r.toString());
                        }
                        break;
                    case 8:
                        io.println("System Total Income: " + ctx.getReportService().getSystemTotalIncome(actor));
                        io.println("Income Per Venue: " + ctx.getReportService().getSystemIncomePerVenue(actor));
                        break;
                    case 9:
                        for (ActivityLog log : ctx.getAdminService().viewActivityLog(actor)) {
                            io.println(log.toString());
                        }
                        break;
                    case 10:
                        exportSnapshot();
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

    private void createUser(User actor) {
        String r = io.readNonBlank("Role (MANAGER/STAFF): ").toUpperCase();
        Role role = Role.valueOf(r);
        String name = io.readNonBlank("Name: ");
        String email = io.readNonBlank("Email: ");
        String phone = io.readNonBlank("Phone: ");
        String password = io.readNonBlank("Password: ");
        User created = ctx.getAdminService().createUser(actor, role, name, email, phone, password, null);
        io.println("Created: " + created.toString());
    }

    private void toggleUser(User actor) {
        String uid = io.readNonBlank("User ID: ");
        if (io.readConfirm("Deactivate user? (n to reactivate)")) {
            ctx.getAdminService().deactivateUser(actor, uid, true);
            io.println("User deactivated.");
        } else {
            ctx.getAdminService().reactivateUser(actor, uid);
            io.println("User reactivated.");
        }
    }

    private void manageCategoriesAndPayments(User actor) {
        io.println("Categories: " + ctx.getAdminService().listCategories());
        io.println("Payment Options: " + ctx.getAdminService().listPaymentOptions());
        if (io.readConfirm("Toggle a payment option?")) {
            PaymentMethod m = PaymentMethod.valueOf(io.readNonBlank("Method (TELEBIRR/CBE/OTHER_BANK): ").toUpperCase());
            boolean en = io.readConfirm("Enable?");
            ctx.getAdminService().setPaymentOptionEnabled(actor, m, en);
            io.println("Payment option updated.");
        }
    }

    private void exportSnapshot() {
        String path = io.readNonBlank("Output file path: ");
        try {
            DataSnapshotExporter.exportSnapshot(ctx, Paths.get(path));
            io.println("Snapshot exported to " + path);
        } catch (IOException e) {
            io.println("Export failed: " + e.getMessage());
        }
    }
}
