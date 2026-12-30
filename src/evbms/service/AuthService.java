package evbms.service;

import evbms.exception.AuthenticationException;
import evbms.exception.ValidationException;
import evbms.model.Client;
import evbms.model.User;
import evbms.repository.InMemoryUserRepository;
import evbms.util.AccessGuard;
import evbms.util.PasswordHasher;
import evbms.util.Validator;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Handles client registration, login, logout, profile updates, and password changes.
 */
public class AuthService {
    private final InMemoryUserRepository userRepository;
    private final SessionManager sessionManager;
    private final ActivityLogService activityLogService;
    private final Clock clock;

    /**
     * Creates an AuthService.
     *
     * @param userRepository     user repository
     * @param sessionManager     session manager
     * @param activityLogService activity log service
     * @param clock              system clock
     */
    public AuthService(InMemoryUserRepository userRepository, SessionManager sessionManager,
            ActivityLogService activityLogService, Clock clock) {
        this.userRepository = userRepository;
        this.sessionManager = sessionManager;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Registers a new Client account (CLI-01).
     *
     * @param name     full name
     * @param email    email address
     * @param phone    phone number
     * @param password plain-text password
     * @return registered Client
     */
    public Client registerClient(String name, String email, String phone, String password) {
        String normalizedEmail = Validator.requireValidEmail(email);
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ValidationException("Email is already registered: " + normalizedEmail);
        }
        Validator.requireValidPassword(password);
        Client client = new Client(
                userRepository.nextId(),
                Validator.requireNonBlank(name, "Name"),
                normalizedEmail,
                Validator.requireValidPhone(phone),
                PasswordHasher.hash(password),
                true);
        client.register();
        userRepository.save(client);
        activityLogService.log(client, "Client registered: " + client.getEmail());
        return client;
    }

    /**
     * Authenticates a user and starts a session.
     *
     * @param email    email address
     * @param password plain-text password
     * @return authenticated User
     */
    public User login(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            throw new AuthenticationException("Email is required.");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password."));
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            user.login(email, password, now);
        } catch (RuntimeException e) {
            userRepository.save(user);
            throw e;
        }
        userRepository.save(user);
        sessionManager.startSession(user);
        activityLogService.log(user, "User logged in");
        return user;
    }

    /**
     * Logs out the acting user.
     *
     * @param actor acting user
     */
    public void logout(User actor) {
        if (actor != null) {
            actor.logout();
            activityLogService.log(actor, "User logged out");
        }
        sessionManager.endSession();
    }

    /**
     * Changes the acting user's password.
     *
     * @param actor       acting user
     * @param oldPassword current password
     * @param newPassword new password
     */
    public void changePassword(User actor, String oldPassword, String newPassword) {
        AccessGuard.requireAuthenticated(actor);
        actor.changePassword(oldPassword, newPassword);
        userRepository.save(actor);
        activityLogService.log(actor, "Password changed");
    }

    /**
     * Updates the acting user's profile.
     *
     * @param actor acting user
     * @param name  new name
     * @param phone new phone
     */
    public void updateProfile(User actor, String name, String phone) {
        AccessGuard.requireAuthenticated(actor);
        actor.updateProfile(name, phone);
        userRepository.save(actor);
        activityLogService.log(actor, "Profile updated");
    }
}
