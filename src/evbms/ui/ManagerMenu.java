package evbms.ui;

import evbms.exception.EvbmsException;
import evbms.model.Booking;
import evbms.model.BookingStatus;
import evbms.model.FailureRecord;
import evbms.model.Manager;
import evbms.model.Notification;
import evbms.model.Refund;
import evbms.model.ReportPeriod;
import evbms.model.Task;
import evbms.model.User;
import evbms.model.Venue;
import evbms.model.VenueIssue;
import evbms.service.AppContext;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Console menu for Manager users.
 */
public class ManagerMenu {
    private final AppContext ctx;
    private final ConsoleIO io;

    /**
     * Creates a ManagerMenu.
     *
     * @param ctx application context
     * @param io  console IO helper
     */
    public ManagerMenu(AppContext ctx, ConsoleIO io) {
        this.ctx = ctx;
        this.io = io;
    }

    /**
     * Runs the manager menu loop.
     */
    public void show() {
        while (true) {
            User actor = ctx.getSessionManager().requireActiveSession();
            io.println("\n=== MANAGER MENU (" + actor.getName() + ") ===");
            io.println("1. View Pending / Filtered Bookings");
            io.println("2. Approve Booking");
            io.println("3. Reject Booking");
            io.println("4. Set Venue Price / Add Pricing Rule / Block Dates");
            io.println("5. Assign / View Tasks");
            io.println("6. Reports (Income & Bookings)");
            io.println("7. Failed Payments Follow-up");
            io.println("8. Mark Event Not Held & Manage Refunds");
            io.println("9. Venue Issues");
            io.println("10. Notifications");
            io.println("11. Update Profile");
            io.println("0. Logout");

            int choice = io.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        viewBookings(actor);
                        break;
                    case 2:
                        approveBooking(actor);
                        break;
                    case 3:
                        rejectBooking(actor);
                        break;
                    case 4:
                        pricingAndBlocking(actor);
                        break;
                    case 5:
                        manageTasks(actor);
                        break;
                    case 6:
                        reports(actor);
                        break;
                    case 7:
                        failedPayments(actor);
                        break;
                    case 8:
                        notHeldAndRefunds(actor);
                        break;
                    case 9:
                        venueIssues(actor);
                        break;
                    case 10:
                        notifications(actor);
                        break;
                    case 11:
                        String name = io.readNonBlank("New name: ");
                        String phone = io.readNonBlank("New phone: ");
                        ctx.getAuthService().updateProfile(actor, name, phone);
                        io.println("Profile updated.");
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

    private void viewBookings(User actor) {
        String st = io.readLine("Filter status (PENDING, PAYMENT_VERIFIED, CONFIRMED, etc. or blank): ");
        BookingStatus status = st.isEmpty() ? null : BookingStatus.valueOf(st.toUpperCase());
        List<Booking> list = ctx.getBookingService().filterManagerBookings(actor, null, status, null);
        if (list.isEmpty()) {
            io.println("No bookings found.");
            return;
        }
        for (Booking b : list) {
            io.println(b.toString());
        }
    }

    private void approveBooking(User actor) {
        String bookingId = io.readNonBlank("Booking ID to approve: ");
        Booking b = ctx.getBookingService().approveBooking(actor, bookingId);
        io.println("Approved: " + b.getBookingId() + " (" + b.getStatus() + ")");
    }

    private void rejectBooking(User actor) {
        String bookingId = io.readNonBlank("Booking ID to reject: ");
        String reason = io.readNonBlank("Rejection reason: ");
        Booking b = ctx.getBookingService().rejectBooking(actor, bookingId, reason);
        io.println("Rejected: " + b.getBookingId());
    }

    private void pricingAndBlocking(User actor) {
        Manager mgr = (Manager) actor;
        for (Venue v : mgr.getVenues()) {
            io.println(v.toString());
        }
        io.println("1. Set Base Price  2. Add Weekend Rule  3. Block Dates");
        int op = io.readInt("Choose: ");
        String venueId = io.readNonBlank("Venue ID: ");
        if (op == 1) {
            double price = io.readDouble("New price per day: ");
            ctx.getVenueService().setPrice(actor, venueId, price);
            io.println("Price updated.");
        } else if (op == 2) {
            String name = io.readNonBlank("Rule name: ");
            double price = io.readDouble("Weekend price per day: ");
            Set<DayOfWeek> weekend = EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
            ctx.getVenueService().addPricingRule(actor, venueId, ctx.getIdGenerator().nextId("RUL"),
                    name, null, null, weekend, price);
            io.println("Pricing rule added.");
        } else if (op == 3) {
            LocalDate start = io.readDate("Start date");
            LocalDate end = io.readDate("End date");
            String reason = io.readNonBlank("Reason: ");
            ctx.getVenueService().blockDates(actor, venueId, start, end, reason);
            io.println("Dates blocked.");
        }
    }

    private void manageTasks(User actor) {
        List<Task> tasks = ctx.getTaskService().getTasksForManager(actor);
        for (Task t : tasks) {
            io.println(t.toString() + " | Staff: "
                    + (t.getAssignedStaff() != null ? t.getAssignedStaff().getName() : "UNASSIGNED"));
        }
        if (io.readConfirm("Assign a task?")) {
            String taskId = io.readNonBlank("Task ID: ");
            String staffId = io.readNonBlank("Staff User ID: ");
            ctx.getTaskService().assignTask(actor, taskId, staffId);
            io.println("Task assigned.");
        }
    }

    private void reports(User actor) {
        io.println("Total Confirmed Income: " + ctx.getReportService().getManagerTotalIncome(actor));
        io.println("Monthly Income: " + ctx.getReportService().getManagerIncomeByPeriod(actor, ReportPeriod.MONTHLY));
        io.println("Bookings by Status: " + ctx.getReportService().getManagerBookingsByStatus(actor, null, null));
    }

    private void failedPayments(User actor) {
        List<FailureRecord> records = ctx.getFailedPaymentService().getFailureRecordsForManager(actor);
        if (records.isEmpty()) {
            io.println("No failed payment records.");
            return;
        }
        for (FailureRecord r : records) {
            io.println(r.toString());
        }
        if (io.readConfirm("Contact client on a record?")) {
            String id = io.readNonBlank("Record ID: ");
            String msg = io.readNonBlank("Message: ");
            ctx.getFailedPaymentService().contactClient(actor, id, msg);
            io.println("Client contacted.");
        }
    }

    private void notHeldAndRefunds(User actor) {
        io.println("1. Mark Event Not Held  2. List Refunds  3. Approve Refund  4. Complete Refund");
        int op = io.readInt("Choose: ");
        if (op == 1) {
            String bookingId = io.readNonBlank("Booking ID: ");
            ctx.getBookingService().markEventNotHeld(actor, bookingId);
            io.println("Marked NOT_HELD and refund requested.");
        } else if (op == 2) {
            for (Refund r : ctx.getRefundService().getRefundsForManager(actor)) {
                io.println(r.toString());
            }
        } else if (op == 3) {
            String refundId = io.readNonBlank("Refund ID: ");
            ctx.getRefundService().approveRefund(actor, refundId);
            io.println("Refund approved.");
        } else if (op == 4) {
            String refundId = io.readNonBlank("Refund ID: ");
            ctx.getRefundService().completeRefund(actor, refundId);
            io.println("Refund completed.");
        }
    }

    private void venueIssues(User actor) {
        List<VenueIssue> issues = ctx.getIssueService().getIssuesForManager(actor);
        for (VenueIssue i : issues) {
            io.println(i.toString());
        }
        if (!issues.isEmpty() && io.readConfirm("Respond to an issue?")) {
            String id = io.readNonBlank("Issue ID: ");
            String reply = io.readNonBlank("Reply: ");
            ctx.getIssueService().respondToIssue(actor, id, reply);
            io.println("Response sent.");
        }
    }

    private void notifications(User actor) {
        for (Notification n : ctx.getNotificationService().getMyNotifications(actor)) {
            io.println(n.toString());
            ctx.getNotificationService().markAsRead(actor, n.getNotificationId());
        }
    }
}
