package evbms.service;

import evbms.exception.AuthenticationException;
import evbms.model.User;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Manages the active user session and enforces 15-minute inactivity timeout (NFR-M4, ADM-NFR-03).
 */
public class SessionManager {
    private User currentUser;
    private final Clock clock;

    /**
     * Creates a SessionManager.
     *
     * @param clock system clock
     */
    public SessionManager(Clock clock) {
        this.clock = clock;
    }

    /**
     * Starts a session for the authenticated user.
     *
     * @param user authenticated user
     */
    public void startSession(User user) {
        this.currentUser = user;
        if (user != null) {
            user.touch(LocalDateTime.now(clock));
        }
    }

    /**
     * Returns the current user if the session is active and not expired; otherwise logs out and throws.
     *
     * @return current user
     */
    public User requireActiveSession() {
        if (currentUser == null) {
            throw new AuthenticationException("No active session. Please log in.");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        if (currentUser.isSessionExpired(now)) {
            currentUser.logout();
            currentUser = null;
            throw new AuthenticationException("Session expired after 15 minutes of inactivity. Please log in again.");
        }
        currentUser.touch(now);
        return currentUser;
    }

    /**
     * Returns the current user without throwing if not logged in, or null if expired.
     *
     * @return current user or null
     */
    public User getCurrentUser() {
        if (currentUser == null) {
            return null;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        if (currentUser.isSessionExpired(now)) {
            currentUser.logout();
            currentUser = null;
            return null;
        }
        return currentUser;
    }

    /**
     * Ends the current session.
     */
    public void endSession() {
        if (currentUser != null) {
            currentUser.logout();
            currentUser = null;
        }
    }
}
