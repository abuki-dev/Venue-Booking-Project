package evbms.service;

import evbms.exception.NotFoundException;
import evbms.exception.ValidationException;
import evbms.model.ActivityLog;
import evbms.model.Admin;
import evbms.model.Booking;
import evbms.model.BookingStatus;
import evbms.model.Manager;
import evbms.model.Payment;
import evbms.model.PaymentMethod;
import evbms.model.PaymentOption;
import evbms.model.Refund;
import evbms.model.Role;
import evbms.model.Staff;
import evbms.model.User;
import evbms.model.Venue;
import evbms.model.VenueCategory;
import evbms.repository.InMemoryBookingRepository;
import evbms.repository.InMemoryPaymentOptionRepository;
import evbms.repository.InMemoryPaymentRepository;
import evbms.repository.InMemoryRefundRepository;
import evbms.repository.InMemoryUserRepository;
import evbms.repository.InMemoryVenueCategoryRepository;
import evbms.repository.InMemoryVenueRepository;
import evbms.util.AccessGuard;
import evbms.util.PasswordHasher;
import evbms.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Provides administrative operations for users, venues, categories, payment options, and oversight (ADM-04..19).
 */
public class AdminService {
    private final InMemoryUserRepository userRepository;
    private final InMemoryVenueRepository venueRepository;
    private final InMemoryVenueCategoryRepository categoryRepository;
    private final InMemoryPaymentOptionRepository paymentOptionRepository;
    private final InMemoryBookingRepository bookingRepository;
    private final InMemoryPaymentRepository paymentRepository;
    private final InMemoryRefundRepository refundRepository;
    private final ActivityLogService activityLogService;

    /**
     * Creates an AdminService.
     */
    public AdminService(InMemoryUserRepository userRepository,
            InMemoryVenueRepository venueRepository,
            InMemoryVenueCategoryRepository categoryRepository,
            InMemoryPaymentOptionRepository paymentOptionRepository,
            InMemoryBookingRepository bookingRepository,
            InMemoryPaymentRepository paymentRepository,
            InMemoryRefundRepository refundRepository,
            ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.venueRepository = venueRepository;
        this.categoryRepository = categoryRepository;
        this.paymentOptionRepository = paymentOptionRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.activityLogService = activityLogService;
    }

    /**
     * Creates a Manager or Staff user (ADM-04).
     */
    public User createUser(User actor, Role role, String name, String email, String phone, String password,
            Venue assignedVenue) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        if (role != Role.MANAGER && role != Role.STAFF) {
            throw new ValidationException("Admin can only create Manager or Staff accounts.");
        }
        String normalizedEmail = Validator.requireValidEmail(email);
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ValidationException("Email already exists: " + normalizedEmail);
        }
        Validator.requireValidPassword(password);
        String id = userRepository.nextId();
        String hash = PasswordHasher.hash(password);
        User created;
        if (role == Role.MANAGER) {
            created = new Manager(id, name, normalizedEmail, phone, hash, true);
        } else {
            Staff staff = new Staff(id, name, normalizedEmail, phone, hash, true);
            if (assignedVenue != null) {
                staff.setAssignedVenue(assignedVenue);
                assignedVenue.addStaffMember(staff);
            }
            created = staff;
        }
        ((Admin) actor).createUser(created);
        userRepository.save(created);
        activityLogService.log(actor, "Created " + role + " user: " + normalizedEmail);
        return created;
    }

    /**
     * Edits a user's name and phone.
     */
    public User editUser(User actor, String userId, String name, String phone) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        User target = getUser(userId);
        target.updateProfile(name, phone);
        userRepository.save(target);
        activityLogService.log(actor, "Edited user " + target.getEmail());
        return target;
    }

    /**
     * Deactivates a user account with explicit confirmation.
     */
    public void deactivateUser(User actor, String userId, boolean confirmed) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        if (!confirmed) {
            throw new ValidationException("Deactivation requires explicit confirmation.");
        }
        User target = getUser(userId);
        ((Admin) actor).deactivateUser(target);
        userRepository.save(target);
        activityLogService.log(actor, "Deactivated user " + target.getEmail());
    }

    /**
     * Reactivates a user account.
     */
    public void reactivateUser(User actor, String userId) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        User target = getUser(userId);
        ((Admin) actor).reactivateUser(target);
        userRepository.save(target);
        activityLogService.log(actor, "Reactivated user " + target.getEmail());
    }

    /**
     * Resets a user's password without displaying it (ADM-NFR-10).
     */
    public void resetPassword(User actor, String userId, String newPassword) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        User target = getUser(userId);
        ((Admin) actor).resetPassword(target, newPassword);
        userRepository.save(target);
        activityLogService.log(actor, "Reset password for user " + target.getEmail());
    }

    /**
     * Lists users filtered by optional role and active status.
     */
    public List<User> listUsers(User actor, Role role, Boolean active) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        List<User> result = new ArrayList<>();
        for (User u : userRepository.findAll()) {
            if (role != null && u.getRole() != role) {
                continue;
            }
            if (active != null && u.isActive() != active) {
                continue;
            }
            result.add(u);
        }
        return result;
    }

    /**
     * Adds a new venue and assigns it to a manager.
     */
    public Venue addVenue(User actor, String name, String location, VenueCategory category,
            int capacity, double pricePerDay, Manager manager) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        Venue venue = new Venue(venueRepository.nextId(), name, location, category, capacity, pricePerDay, true, manager);
        ((Admin) actor).addVenue(venue, manager);
        venueRepository.save(venue);
        activityLogService.log(actor, "Added venue " + venue.getName() + " assigned to " + manager.getEmail());
        return venue;
    }

    /**
     * Edits venue details.
     */
    public Venue editVenue(User actor, String venueId, String name, String location, int capacity) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new NotFoundException("Venue not found: " + venueId));
        venue.setName(name);
        venue.setLocation(location);
        venue.setCapacity(capacity);
        venueRepository.save(venue);
        activityLogService.log(actor, "Edited venue " + venue.getName());
        return venue;
    }

    /**
     * Deactivates a venue with explicit confirmation, returning a warning if confirmed bookings exist (ADM-NFR-06).
     */
    public String deactivateVenue(User actor, String venueId, boolean confirmed) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        if (!confirmed) {
            throw new ValidationException("Venue deactivation requires explicit confirmation.");
        }
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new NotFoundException("Venue not found: " + venueId));
        long confirmedCount = venue.getBookings().stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .count();
        venue.deactivate();
        venueRepository.save(venue);
        activityLogService.log(actor, "Deactivated venue " + venue.getName());
        if (confirmedCount > 0) {
            return "Warning: Venue has " + confirmedCount + " confirmed booking(s) that remain preserved.";
        }
        return "Venue deactivated.";
    }

    /**
     * Creates a new venue category.
     */
    public VenueCategory addCategory(User actor, String name) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        VenueCategory cat = new VenueCategory(categoryRepository.nextId(), name);
        categoryRepository.save(cat);
        return cat;
    }

    /**
     * Lists all venue categories.
     */
    public List<VenueCategory> listCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Enables or disables a payment method (ADM-15).
     */
    public void setPaymentOptionEnabled(User actor, PaymentMethod method, boolean enabled) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        paymentOptionRepository.save(new PaymentOption(method, enabled));
        activityLogService.log(actor, "Set payment option " + method + " enabled=" + enabled);
    }

    /**
     * Returns all payment options.
     */
    public List<PaymentOption> listPaymentOptions() {
        return paymentOptionRepository.findAll();
    }

    /**
     * Views all bookings with optional status filter.
     */
    public List<Booking> viewAllBookings(User actor, BookingStatus status) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookingRepository.findAll()) {
            if (status == null || b.getStatus() == status) {
                result.add(b);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Returns unmodifiable list of all payments.
     */
    public List<Payment> viewAllPayments(User actor) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        return Collections.unmodifiableList(paymentRepository.findAll());
    }

    /**
     * Returns unmodifiable list of all refunds.
     */
    public List<Refund> viewAllRefunds(User actor) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        return Collections.unmodifiableList(refundRepository.findAll());
    }

    /**
     * Returns all activity logs.
     */
    public List<ActivityLog> viewActivityLog(User actor) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        return activityLogService.getAllLogs();
    }

    private User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }
}
