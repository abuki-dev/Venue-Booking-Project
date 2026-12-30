package evbms.util;

import evbms.exception.AccessDeniedException;
import evbms.exception.AuthenticationException;
import evbms.model.Booking;
import evbms.model.Client;
import evbms.model.Manager;
import evbms.model.Role;
import evbms.model.Staff;
import evbms.model.Task;
import evbms.model.User;
import evbms.model.Venue;

/**
 * Enforces role-based and resource-ownership access control.
 */
public final class AccessGuard {
    private AccessGuard() {
    }

    /**
     * Ensures a user is logged in and active.
     *
     * @param actor acting user
     */
    public static void requireAuthenticated(User actor) {
        if (actor == null) {
            throw new AuthenticationException("Login required.");
        }
        if (!actor.isActive()) {
            throw new AuthenticationException("Account is deactivated.");
        }
    }

    /**
     * Ensures the acting user has the expected role.
     *
     * @param actor        acting user
     * @param expectedRole required role
     */
    public static void requireRole(User actor, Role expectedRole) {
        requireAuthenticated(actor);
        if (actor.getRole() != expectedRole) {
            throw new AccessDeniedException("Access denied: requires role " + expectedRole);
        }
    }

    /**
     * Ensures the acting user is a Manager who owns the given venue.
     *
     * @param actor acting user
     * @param venue target venue
     * @return the acting Manager
     */
    public static Manager requireVenueManager(User actor, Venue venue) {
        requireRole(actor, Role.MANAGER);
        if (venue == null || venue.getManager() == null
                || !actor.getUserId().equals(venue.getManager().getUserId())) {
            throw new AccessDeniedException("Access denied: you do not manage this venue.");
        }
        return (Manager) actor;
    }

    /**
     * Ensures the acting user is the Client who owns the booking.
     *
     * @param actor   acting user
     * @param booking target booking
     * @return the acting Client
     */
    public static Client requireBookingClient(User actor, Booking booking) {
        requireRole(actor, Role.CLIENT);
        if (booking == null || booking.getClient() == null
                || !actor.getUserId().equals(booking.getClient().getUserId())) {
            throw new AccessDeniedException("Access denied: you do not own this booking.");
        }
        return (Client) actor;
    }

    /**
     * Ensures the acting user is the Staff member assigned to the task.
     *
     * @param actor acting user
     * @param task  target task
     * @return the acting Staff
     */
    public static Staff requireAssignedStaff(User actor, Task task) {
        requireRole(actor, Role.STAFF);
        if (task == null || task.getAssignedStaff() == null
                || !actor.getUserId().equals(task.getAssignedStaff().getUserId())) {
            throw new AccessDeniedException("Access denied: this task is not assigned to you.");
        }
        return (Staff) actor;
    }
}
