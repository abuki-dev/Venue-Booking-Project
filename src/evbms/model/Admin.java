package evbms.model;

import evbms.exception.ValidationException;
import evbms.util.PasswordHasher;
import evbms.util.Validator;

/**
 * Administrator user who manages users, venues, categories, payment options, and system oversight.
 */
public class Admin extends User {
    /**
     * Default no-arg constructor.
     */
    public Admin() {
        super();
    }

    /**
     * Full constructor for Admin.
     *
     * @param userId       unique user ID
     * @param name         full name
     * @param email        email address
     * @param phone        phone number
     * @param passwordHash hashed password
     * @param active       active flag
     */
    public Admin(String userId, String name, String email, String phone, String passwordHash, boolean active) {
        super(userId, name, email, phone, passwordHash, active);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    /**
     * Validates creation of a Manager or Staff user (ADM-04).
     *
     * @param user user to create
     */
    public void createUser(User user) {
        if (user == null || (user.getRole() != Role.MANAGER && user.getRole() != Role.STAFF)) {
            throw new ValidationException("Admin can only create Manager or Staff accounts.");
        }
    }

    /**
     * Deactivates a user account.
     *
     * @param user target user
     */
    public void deactivateUser(User user) {
        if (user != null) {
            user.setActive(false);
        }
    }

    /**
     * Reactivates a user account.
     *
     * @param user target user
     */
    public void reactivateUser(User user) {
        if (user != null) {
            user.setActive(true);
        }
    }

    /**
     * Resets a user's password without displaying it.
     *
     * @param user        target user
     * @param newPassword new plain-text password
     */
    public void resetPassword(User user, String newPassword) {
        Validator.requireValidPassword(newPassword);
        user.setPasswordHash(PasswordHasher.hash(newPassword));
    }

    /**
     * Assigns a venue to a manager.
     *
     * @param venue   venue
     * @param manager manager
     */
    public void addVenue(Venue venue, Manager manager) {
        if (venue != null && manager != null) {
            venue.setManager(manager);
            manager.addVenue(venue);
        }
    }
}
