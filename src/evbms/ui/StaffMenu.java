package evbms.ui;

import evbms.exception.EvbmsException;
import evbms.model.Booking;
import evbms.model.IssueType;
import evbms.model.Notification;
import evbms.model.Staff;
import evbms.model.Task;
import evbms.model.User;
import evbms.model.VenueIssue;
import evbms.service.AppContext;
import java.util.Collections;
import java.util.List;

/**
 * Console menu for Staff users.
 */
public class StaffMenu {
    private final AppContext ctx;
    private final ConsoleIO io;

    /**
     * Creates a StaffMenu.
     *
     * @param ctx application context
     * @param io  console IO helper
     */
    public StaffMenu(AppContext ctx, ConsoleIO io) {
        this.ctx = ctx;
        this.io = io;
    }

    /**
     * Runs the staff menu loop.
     */
    public void show() {
        while (true) {
            User actor = ctx.getSessionManager().requireActiveSession();
            io.println("\n=== STAFF MENU (" + actor.getName() + ") ===");
            io.println("1. My Tasks");
            io.println("2. Start Task");
            io.println("3. Complete Task");
            io.println("4. Report Task Problem");
            io.println("5. Completed Task History");
            io.println("6. Upcoming Event Schedule");
            io.println("7. Report Venue Issue");
            io.println("8. My Reported Issues");
            io.println("9. Notifications");
            io.println("0. Logout");

            int choice = io.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        for (Task t : ctx.getTaskService().getMyTasks(actor)) {
                            io.println(t.toString());
                        }
                        break;
                    case 2:
                        ctx.getTaskService().startTask(actor, io.readNonBlank("Task ID: "));
                        io.println("Task started.");
                        break;
                    case 3:
                        ctx.getTaskService().completeTask(actor, io.readNonBlank("Task ID: "));
                        io.println("Task completed.");
                        break;
                    case 4:
                        String tid = io.readNonBlank("Task ID: ");
                        String reason = io.readNonBlank("Problem description: ");
                        ctx.getTaskService().reportTaskProblem(actor, tid, reason);
                        io.println("Problem reported.");
                        break;
                    case 5:
                        for (Task t : ctx.getTaskService().getMyCompletedTasks(actor)) {
                            io.println(t.toString());
                        }
                        break;
                    case 6:
                        List<Booking> schedule = ctx.getEventScheduleService().getUpcomingSchedule(actor);
                        for (Booking b : schedule) {
                            io.println(b.toString() + " | Location: " + b.getVenue().getLocation());
                        }
                        break;
                    case 7:
                        Staff staff = (Staff) actor;
                        if (staff.getAssignedVenue() == null) {
                            io.println("No assigned venue.");
                            break;
                        }
                        String desc = io.readNonBlank("Issue description: ");
                        VenueIssue issue = ctx.getIssueService().reportIssue(actor,
                                staff.getAssignedVenue().getVenueId(), IssueType.EQUIPMENT, desc,
                                Collections.emptyList());
                        io.println("Issue reported: " + issue.getIssueId());
                        break;
                    case 8:
                        for (VenueIssue i : ctx.getIssueService().getMyIssues(actor)) {
                            io.println(i.toString() + " | Reply: " + i.getReply());
                        }
                        break;
                    case 9:
                        for (Notification n : ctx.getNotificationService().getMyNotifications(actor)) {
                            io.println(n.toString());
                            ctx.getNotificationService().markAsRead(actor, n.getNotificationId());
                        }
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
}
