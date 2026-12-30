package evbms.service;

import evbms.model.Booking;
import evbms.model.BookingStatus;
import evbms.model.Role;
import evbms.model.Task;
import evbms.model.User;
import evbms.repository.InMemoryTaskRepository;
import evbms.util.AccessGuard;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides upcoming event schedules for staff members (STF-13..17).
 */
public class EventScheduleService {
    private final InMemoryTaskRepository taskRepository;
    private final Clock clock;

    /**
     * Creates an EventScheduleService.
     *
     * @param taskRepository task repository
     * @param clock          system clock
     */
    public EventScheduleService(InMemoryTaskRepository taskRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    /**
     * Returns upcoming CONFIRMED bookings for the acting staff member's assigned tasks.
     *
     * @param actor acting staff
     * @return list of upcoming bookings
     */
    public List<Booking> getUpcomingSchedule(User actor) {
        AccessGuard.requireRole(actor, Role.STAFF);
        LocalDate today = LocalDate.now(clock);
        List<Booking> result = new ArrayList<>();
        for (Task task : taskRepository.findAll()) {
            if (task.getAssignedStaff() != null
                    && actor.getUserId().equals(task.getAssignedStaff().getUserId())
                    && task.getBooking() != null) {
                Booking b = task.getBooking();
                if (b.getStatus() == BookingStatus.CONFIRMED
                        && (b.getEndDate() == null || !b.getEndDate().isBefore(today))
                        && !result.contains(b)) {
                    result.add(b);
                }
            }
        }
        return result;
    }
}
