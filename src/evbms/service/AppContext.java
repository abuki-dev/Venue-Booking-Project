package evbms.service;

import evbms.gateway.MockPaymentGateway;
import evbms.gateway.PaymentGateway;
import evbms.repository.InMemoryActivityLogRepository;
import evbms.repository.InMemoryBookingRepository;
import evbms.repository.InMemoryFailureRecordRepository;
import evbms.repository.InMemoryNotificationRepository;
import evbms.repository.InMemoryPaymentOptionRepository;
import evbms.repository.InMemoryPaymentRepository;
import evbms.repository.InMemoryRefundRepository;
import evbms.repository.InMemoryTaskRepository;
import evbms.repository.InMemoryUserRepository;
import evbms.repository.InMemoryVenueCategoryRepository;
import evbms.repository.InMemoryVenueIssueRepository;
import evbms.repository.InMemoryVenueRepository;
import evbms.util.IdGenerator;
import java.time.Clock;

/**
 * Wires all repositories, gateways, and services with constructor injection.
 */
public class AppContext {
    private final Clock clock;
    private final IdGenerator idGenerator;
    private final PaymentGateway paymentGateway;

    private final InMemoryUserRepository userRepository;
    private final InMemoryVenueRepository venueRepository;
    private final InMemoryVenueCategoryRepository categoryRepository;
    private final InMemoryBookingRepository bookingRepository;
    private final InMemoryPaymentRepository paymentRepository;
    private final InMemoryPaymentOptionRepository paymentOptionRepository;
    private final InMemoryRefundRepository refundRepository;
    private final InMemoryTaskRepository taskRepository;
    private final InMemoryVenueIssueRepository issueRepository;
    private final InMemoryNotificationRepository notificationRepository;
    private final InMemoryActivityLogRepository activityLogRepository;
    private final InMemoryFailureRecordRepository failureRecordRepository;

    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;
    private final SessionManager sessionManager;
    private final AuthService authService;
    private final VenueService venueService;
    private final TaskService taskService;
    private final RefundService refundService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final IssueService issueService;
    private final EventScheduleService eventScheduleService;
    private final FailedPaymentService failedPaymentService;
    private final ReportService reportService;
    private final AdminService adminService;

    /**
     * Creates an AppContext with the default system clock.
     */
    public AppContext() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Creates an AppContext with an injectable Clock for testing.
     *
     * @param clock system clock
     */
    public AppContext(Clock clock) {
        this.clock = clock;
        this.idGenerator = new IdGenerator();
        this.paymentGateway = new MockPaymentGateway();

        this.userRepository = new InMemoryUserRepository(idGenerator);
        this.venueRepository = new InMemoryVenueRepository(idGenerator);
        this.categoryRepository = new InMemoryVenueCategoryRepository(idGenerator);
        this.bookingRepository = new InMemoryBookingRepository(idGenerator);
        this.paymentRepository = new InMemoryPaymentRepository(idGenerator);
        this.paymentOptionRepository = new InMemoryPaymentOptionRepository();
        this.refundRepository = new InMemoryRefundRepository(idGenerator);
        this.taskRepository = new InMemoryTaskRepository(idGenerator);
        this.issueRepository = new InMemoryVenueIssueRepository(idGenerator);
        this.notificationRepository = new InMemoryNotificationRepository(idGenerator);
        this.activityLogRepository = new InMemoryActivityLogRepository(idGenerator);
        this.failureRecordRepository = new InMemoryFailureRecordRepository(idGenerator);

        this.activityLogService = new ActivityLogService(activityLogRepository, clock);
        this.notificationService = new NotificationService(notificationRepository, clock);
        this.sessionManager = new SessionManager(clock);
        this.authService = new AuthService(userRepository, sessionManager, activityLogService, clock);
        this.venueService = new VenueService(venueRepository, activityLogService, clock);
        this.taskService = new TaskService(taskRepository, userRepository, notificationService, activityLogService, clock);
        this.refundService = new RefundService(refundRepository, paymentRepository, bookingRepository,
                paymentGateway, notificationService, activityLogService, clock);
        this.bookingService = new BookingService(bookingRepository, venueRepository, taskService,
                refundService, notificationService, activityLogService, clock);
        this.paymentService = new PaymentService(paymentRepository, bookingRepository, paymentOptionRepository,
                failureRecordRepository, paymentGateway, refundService, notificationService, activityLogService, clock);
        this.issueService = new IssueService(issueRepository, venueRepository, notificationService,
                activityLogService, clock);
        this.eventScheduleService = new EventScheduleService(taskRepository, clock);
        this.failedPaymentService = new FailedPaymentService(failureRecordRepository, notificationService);
        this.reportService = new ReportService(bookingRepository, taskRepository);
        this.adminService = new AdminService(userRepository, venueRepository, categoryRepository,
                paymentOptionRepository, bookingRepository, paymentRepository, refundRepository, activityLogService);
    }

    public Clock getClock() {
        return clock;
    }

    public IdGenerator getIdGenerator() {
        return idGenerator;
    }

    public InMemoryUserRepository getUserRepository() {
        return userRepository;
    }

    public InMemoryVenueRepository getVenueRepository() {
        return venueRepository;
    }

    public InMemoryVenueCategoryRepository getCategoryRepository() {
        return categoryRepository;
    }

    public InMemoryBookingRepository getBookingRepository() {
        return bookingRepository;
    }

    public InMemoryPaymentRepository getPaymentRepository() {
        return paymentRepository;
    }

    public InMemoryPaymentOptionRepository getPaymentOptionRepository() {
        return paymentOptionRepository;
    }

    public InMemoryRefundRepository getRefundRepository() {
        return refundRepository;
    }

    public InMemoryTaskRepository getTaskRepository() {
        return taskRepository;
    }

    public InMemoryVenueIssueRepository getIssueRepository() {
        return issueRepository;
    }

    public InMemoryNotificationRepository getNotificationRepository() {
        return notificationRepository;
    }

    public InMemoryActivityLogRepository getActivityLogRepository() {
        return activityLogRepository;
    }

    public InMemoryFailureRecordRepository getFailureRecordRepository() {
        return failureRecordRepository;
    }

    public ActivityLogService getActivityLogService() {
        return activityLogService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public VenueService getVenueService() {
        return venueService;
    }

    public TaskService getTaskService() {
        return taskService;
    }

    public RefundService getRefundService() {
        return refundService;
    }

    public BookingService getBookingService() {
        return bookingService;
    }

    public PaymentService getPaymentService() {
        return paymentService;
    }

    public IssueService getIssueService() {
        return issueService;
    }

    public EventScheduleService getEventScheduleService() {
        return eventScheduleService;
    }

    public FailedPaymentService getFailedPaymentService() {
        return failedPaymentService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    public AdminService getAdminService() {
        return adminService;
    }
}
