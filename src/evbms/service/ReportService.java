package evbms.service;

import evbms.model.Booking;
import evbms.model.BookingStatus;
import evbms.model.Report;
import evbms.model.ReportPeriod;
import evbms.model.Role;
import evbms.model.Staff;
import evbms.model.Task;
import evbms.model.User;
import evbms.repository.InMemoryBookingRepository;
import evbms.repository.InMemoryTaskRepository;
import evbms.util.AccessGuard;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Provides manager and admin reporting services (MGR-28..35, ADM-18).
 */
public class ReportService {
    private final InMemoryBookingRepository bookingRepository;
    private final InMemoryTaskRepository taskRepository;
    private final Report report = new Report();

    /**
     * Creates a ReportService.
     *
     * @param bookingRepository booking repository
     * @param taskRepository    task repository
     */
    public ReportService(InMemoryBookingRepository bookingRepository, InMemoryTaskRepository taskRepository) {
        this.bookingRepository = bookingRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * Calculates total confirmed income for a manager's venues.
     *
     * @param actor acting manager
     * @return total income
     */
    public double getManagerTotalIncome(User actor) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        return report.totalIncome(getManagerBookings(actor));
    }

    /**
     * Groups confirmed income by period for a manager's venues.
     *
     * @param actor  acting manager
     * @param period report period
     * @return map of period to income
     */
    public Map<String, Double> getManagerIncomeByPeriod(User actor, ReportPeriod period) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        return report.incomeByPeriod(getManagerBookings(actor), period);
    }

    /**
     * Summarizes booking counts by status for a manager's venues.
     *
     * @param actor acting manager
     * @param from  optional start date
     * @param to    optional end date
     * @return map of status to count
     */
    public Map<BookingStatus, Long> getManagerBookingsByStatus(User actor, LocalDate from, LocalDate to) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        return report.bookingsByStatus(getManagerBookings(actor), from, to);
    }

    /**
     * Returns staff task performance for a staff member.
     *
     * @param actor acting manager
     * @param staff target staff
     * @return map of completed, overdue, pending counts
     */
    public Map<String, Long> getStaffTaskPerformance(User actor, Staff staff) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        List<Task> tasks = taskRepository.findAll();
        return report.staffTaskPerformance(staff, tasks);
    }

    /**
     * Generates system-wide income per venue for Admin.
     *
     * @param actor acting admin
     * @return map of venue name to income
     */
    public Map<String, Double> getSystemIncomePerVenue(User actor) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        return report.incomePerVenue(bookingRepository.findAll());
    }

    /**
     * Generates system-wide total income for Admin.
     *
     * @param actor acting admin
     * @return total income
     */
    public double getSystemTotalIncome(User actor) {
        AccessGuard.requireRole(actor, Role.ADMIN);
        return report.totalIncome(bookingRepository.findAll());
    }

    private List<Booking> getManagerBookings(User actor) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookingRepository.findAll()) {
            if (b.getVenue() != null && b.getVenue().getManager() != null
                    && actor.getUserId().equals(b.getVenue().getManager().getUserId())) {
                result.add(b);
            }
        }
        return result;
    }
}
