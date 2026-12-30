package evbms.model;

import evbms.exception.AccountLockedException;
import evbms.exception.AuthenticationException;
import evbms.util.PasswordHasher;
import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base class for all EVBMS users.
 */
public abstract class User {
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final int LOCK_MINUTES = 15;
    public static final int SESSION_TIMEOUT_MINUTES = 15;

    private String userId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private boolean active = true;
    private int failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private LocalDateTime lastActivity;
    private List<Notification> notifications = new ArrayList<>();

    /**
     * Default no-arg constructor.
     */
    protected User() {
    }

    /**
     * Full constructor for User.
     *
     * @param userId       unique user ID
     * @param name         full name
     * @param email        email address
     * @param phone        phone number
     * @param passwordHash hashed password
     * @param active       active flag
     */
    protected User(String userId, String name, String email, String phone, String passwordHash, boolean active) {
        setUserId(userId);
        setName(name);
        setEmail(email);
        setPhone(phone);
        setPasswordHash(passwordHash);
        this.active = active;
    }

    /**
     * Returns the user's role.
     *
     * @return user role
     */
    public abstract Role getRole();

    /**
     * Authenticates the user with email and plain-text password at the current system time.
     *
     * @param email    login email
     * @param password plain-text password
     */
    public void login(String email, String password) {
        login(email, password, LocalDateTime.now());
    }

    /**
     * Authenticates the user with email and plain-text password at a given timestamp.
     *
     * @param email    login email
     * @param password plain-text password
     * @param now      current timestamp
     */
    public void login(String email, String password, LocalDateTime now) {
        if (!active) {
            throw new AuthenticationException("Account is deactivated.");
        }
        if (lockedUntil != null && now.isBefore(lockedUntil)) {
            throw new AccountLockedException("Account is locked until " + lockedUntil + ".");
        }
        if (lockedUntil != null && !now.isBefore(lockedUntil)) {
            lockedUntil = null;
            failedLoginAttempts = 0;
        }
        if (email == null || !this.email.equalsIgnoreCase(email.trim())
                || !PasswordHasher.verify(password, this.passwordHash)) {
            failedLoginAttempts++;
            if (failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
                lockedUntil = now.plusMinutes(LOCK_MINUTES);
                throw new AccountLockedException(
                        "Account locked for " + LOCK_MINUTES + " minutes due to repeated failed logins.");
            }
            throw new AuthenticationException("Invalid email or password.");
        }
        failedLoginAttempts = 0;
        lockedUntil = null;
        lastActivity = now;
    }

    /**
     * Logs the user out by clearing last activity.
     */
    public void logout() {
        this.lastActivity = null;
    }

    /**
     * Changes the user's password after verifying the old password and enforcing password policy.
     *
     * @param oldPassword current plain-text password
     * @param newPassword new plain-text password
     */
    public void changePassword(String oldPassword, String newPassword) {
        if (!PasswordHasher.verify(oldPassword, this.passwordHash)) {
            throw new AuthenticationException("Current password is incorrect.");
        }
        Validator.requireValidPassword(newPassword);
        this.passwordHash = PasswordHasher.hash(newPassword);
    }

    /**
     * Updates the user's profile name and phone number.
     *
     * @param name  new name
     * @param phone new phone
     */
    public void updateProfile(String name, String phone) {
        setName(name);
        setPhone(phone);
    }

    /**
     * Updates the last activity timestamp.
     *
     * @param now current timestamp
     */
    public void touch(LocalDateTime now) {
        this.lastActivity = now;
    }

    /**
     * Checks whether the user's session has expired due to inactivity.
     *
     * @param now current timestamp
     * @return true if expired
     */
    public boolean isSessionExpired(LocalDateTime now) {
        if (lastActivity == null) {
            return true;
        }
        return !now.isBefore(lastActivity.plusMinutes(SESSION_TIMEOUT_MINUTES));
    }

    /**
     * Adds a notification to this user.
     *
     * @param notification notification to add
     */
    public void addNotification(Notification notification) {
        if (notification != null) {
            this.notifications.add(notification);
        }
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = Validator.requireNonBlank(userId, "User ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireNonBlank(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validator.requireValidEmail(email);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Validator.requireValidPhone(phone);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Validator.requireNonBlank(passwordHash, "Password hash");
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        if (failedLoginAttempts < 0) {
            throw new IllegalArgumentException("Failed login attempts cannot be negative.");
        }
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public LocalDateTime getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(LocalDateTime lastActivity) {
        this.lastActivity = lastActivity;
    }

    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications == null ? new ArrayList<>() : new ArrayList<>(notifications);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User)) {
            return false;
        }
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return getRole() + "{userId='" + userId + "', name='" + name + "', email='" + email
                + "', active=" + active + "}";
    }
}
