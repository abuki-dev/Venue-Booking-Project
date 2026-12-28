package evbms.service;

import evbms.model.AddOn;
import evbms.model.Admin;
import evbms.model.Booking;
import evbms.model.BookingStatus;
import evbms.model.Client;
import evbms.model.IssueType;
import evbms.model.Manager;
import evbms.model.NotificationType;
import evbms.model.PaymentMethod;
import evbms.model.PaymentOption;
import evbms.model.Staff;
import evbms.model.Task;
import evbms.model.TaskPriority;
import evbms.model.TaskType;
import evbms.model.Venue;
import evbms.model.VenueCategory;
import evbms.model.VenueIssue;
import evbms.util.PasswordHasher;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Populates initial sample data for EVBMS.
 */
public final class SeedData {
    private SeedData() {
    }

    /**
     * Loads sample users, categories, venues, payment options, bookings, tasks, issues, and notifications.
     *
     * @param ctx application context
     */
    public static void load(AppContext ctx) {
        // 1 Admin
        Admin admin = new Admin(ctx.getUserRepository().nextId(), "System Admin",
                "admin@evbms.com", "+251911000001", PasswordHasher.hash("Admin@123"), true);
        ctx.getUserRepository().save(admin);

        // 2 Managers
        Manager mgr1 = new Manager(ctx.getUserRepository().nextId(), "Abebe Bikila",
                "abebe.mgr@evbms.com", "+251911000002", PasswordHasher.hash("Manager@123"), true);
        Manager mgr2 = new Manager(ctx.getUserRepository().nextId(), "Sara Tadesse",
                "sara.mgr@evbms.com", "+251911000003", PasswordHasher.hash("Manager@123"), true);
        ctx.getUserRepository().save(mgr1);
        ctx.getUserRepository().save(mgr2);

        // 3 Staff
        Staff stf1 = new Staff(ctx.getUserRepository().nextId(), "Dawit Kebede",
                "dawit.staff@evbms.com", "+251911000004", PasswordHasher.hash("Staff@123"), true);
        Staff stf2 = new Staff(ctx.getUserRepository().nextId(), "Hanna Alemu",
                "hanna.staff@evbms.com", "+251911000005", PasswordHasher.hash("Staff@123"), true);
        Staff stf3 = new Staff(ctx.getUserRepository().nextId(), "Yonas Tesfaye",
                "yonas.staff@evbms.com", "+251911000006", PasswordHasher.hash("Staff@123"), true);
        ctx.getUserRepository().save(stf1);
        ctx.getUserRepository().save(stf2);
        ctx.getUserRepository().save(stf3);

        // 3 Clients
        Client cli1 = new Client(ctx.getUserRepository().nextId(), "Meron Bekele",
                "meron.client@evbms.com", "+251911000007", PasswordHasher.hash("Client@123"), true);
        Client cli2 = new Client(ctx.getUserRepository().nextId(), "Biniyam Hailu",
                "biniyam.client@evbms.com", "+251911000008", PasswordHasher.hash("Client@123"), true);
        Client cli3 = new Client(ctx.getUserRepository().nextId(), "Selamawit Girma",
                "selam.client@evbms.com", "+251911000009", PasswordHasher.hash("Client@123"), true);
        ctx.getUserRepository().save(cli1);
        ctx.getUserRepository().save(cli2);
        ctx.getUserRepository().save(cli3);

        // 3 Categories
        VenueCategory cat1 = new VenueCategory(ctx.getCategoryRepository().nextId(), "Conference Hall");
        VenueCategory cat2 = new VenueCategory(ctx.getCategoryRepository().nextId(), "Banquet Hall");
        VenueCategory cat3 = new VenueCategory(ctx.getCategoryRepository().nextId(), "Outdoor Garden");
        ctx.getCategoryRepository().save(cat1);
        ctx.getCategoryRepository().save(cat2);
        ctx.getCategoryRepository().save(cat3);

        // 5 Venues with add-ons
        Venue v1 = new Venue(ctx.getVenueRepository().nextId(), "Grand Millennium Hall",
                "Bole, Addis Ababa", cat1, 500, 15000.0, true, mgr1);
        v1.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Projector", 500.0));
        v1.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Sound System", 1200.0));
        mgr1.addVenue(v1);
        stf1.setAssignedVenue(v1);
        v1.addStaffMember(stf1);

        Venue v2 = new Venue(ctx.getVenueRepository().nextId(), "Skylight Ballroom",
                "Bole, Addis Ababa", cat2, 350, 12000.0, true, mgr1);
        v2.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Stage Lighting", 800.0));
        v2.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Catering Setup", 1500.0));
        mgr1.addVenue(v2);
        stf2.setAssignedVenue(v2);
        v2.addStaffMember(stf2);

        Venue v3 = new Venue(ctx.getVenueRepository().nextId(), "Entoto Garden Pavilion",
                "Entoto, Addis Ababa", cat3, 250, 9000.0, true, mgr2);
        v3.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Tent Canopy", 1000.0));
        v3.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Generator", 700.0));
        mgr2.addVenue(v3);
        stf3.setAssignedVenue(v3);
        v3.addStaffMember(stf3);

        Venue v4 = new Venue(ctx.getVenueRepository().nextId(), "Sheraton Executive Suite",
                "Kirkos, Addis Ababa", cat1, 80, 5500.0, true, mgr2);
        v4.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Video Conferencing", 400.0));
        mgr2.addVenue(v4);

        Venue v5 = new Venue(ctx.getVenueRepository().nextId(), "Unity Park Amphitheater",
                "Arada, Addis Ababa", cat3, 800, 22000.0, true, mgr1);
        v5.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "Security Barriers", 900.0));
        v5.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"), "PA System", 1500.0));
        mgr1.addVenue(v5);

        ctx.getVenueRepository().save(v1);
        ctx.getVenueRepository().save(v2);
        ctx.getVenueRepository().save(v3);
        ctx.getVenueRepository().save(v4);
        ctx.getVenueRepository().save(v5);

        // Payment options enabled
        for (PaymentMethod method : PaymentMethod.values()) {
            ctx.getPaymentOptionRepository().save(new PaymentOption(method, true));
        }

        // Sample bookings
        LocalDate today = LocalDate.now(ctx.getClock());
        LocalDateTime now = LocalDateTime.now(ctx.getClock());

        Booking b1 = new Booking(ctx.getBookingRepository().nextId(), cli1, v1,
                today.plusDays(10), today.plusDays(11), LocalTime.of(9, 0), LocalTime.of(17, 0),
                200, "Tech Conference", BookingStatus.CONFIRMED, now);
        ctx.getBookingRepository().save(b1);
        v1.addBooking(b1);
        cli1.addBooking(b1);

        Booking b2 = new Booking(ctx.getBookingRepository().nextId(), cli2, v3,
                today.plusDays(15), today.plusDays(15), LocalTime.of(14, 0), LocalTime.of(22, 0),
                120, "Wedding Reception", BookingStatus.PENDING, now);
        ctx.getBookingRepository().save(b2);
        v3.addBooking(b2);
        cli2.addBooking(b2);

        // Sample task for b1
        Task t1 = new Task(ctx.getTaskRepository().nextId(), "Setup stage and projector",
                "Check HDMI cables", b1.getStartDate(), TaskPriority.HIGH, TaskType.EQUIPMENT, b1, now);
        t1.reassign(stf1);
        ctx.getTaskRepository().save(t1);
        b1.addTask(t1);

        // Sample issue
        VenueIssue issue = new VenueIssue(ctx.getIssueRepository().nextId(), IssueType.EQUIPMENT,
                "Backup microphone battery needs replacement", v1, stf1, now);
        ctx.getIssueRepository().save(issue);

        // Sample notifications
        ctx.getNotificationService().notify(cli1, NotificationType.BOOKING,
                "Welcome to EVBMS! Your booking " + b1.getBookingId() + " is CONFIRMED.");
        ctx.getNotificationService().notify(stf1, NotificationType.TASK,
                "You have an assigned task: " + t1.getDescription());
    }
}
