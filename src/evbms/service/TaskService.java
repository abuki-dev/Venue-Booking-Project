package evbms.service;

import evbms.exception.AccessDeniedException;
import evbms.exception.NotFoundException;
import evbms.model.Booking;
import evbms.model.NotificationType;
import evbms.model.Role;
import evbms.model.Staff;
import evbms.model.Task;
import evbms.model.TaskPriority;
import evbms.model.TaskStatus;
import evbms.model.TaskType;
import evbms.model.User;
import evbms.model.Venue;
import evbms.repository.InMemoryTaskRepository;
import evbms.repository.InMemoryUserRepository;
import evbms.util.AccessGuard;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages task creation on booking confirmation, assignment, updates, and staff execution.
 */
public class TaskService {
    private final InMemoryTaskRepository taskRepository;
    private final InMemoryUserRepository userRepository;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final Clock clock;

    /**
     * Creates a TaskService.
     *
     * @param taskRepository      task repository
     * @param userRepository      user repository
     * @param notificationService notification service
     * @param activityLogService  activity log service
     * @param clock               system clock
     */
    public TaskService(InMemoryTaskRepository taskRepository, InMemoryUserRepository userRepository,
            NotificationService notificationService, ActivityLogService activityLogService, Clock clock) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Creates 3 unassigned tasks (EQUIPMENT, SECURITY, CLEANING) when a booking is CONFIRMED.
     *
     * @param booking confirmed booking
     * @return list of created tasks
     */
    public List<Task> createDefaultTasksForBooking(Booking booking) {
        List<Task> created = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate deadline = booking.getStartDate();
        for (TaskType type : TaskType.values()) {
            Task task = new Task(
                    taskRepository.nextId(),
                    type.name() + " preparation for " + booking.getVenue().getName(),
                    "Prepare " + type.name().toLowerCase() + " for booking " + booking.getBookingId(),
                    deadline,
                    TaskPriority.MEDIUM,
                    type,
                    booking,
                    now);
            taskRepository.save(task);
            booking.addTask(task);
            created.add(task);
        }
        return created;
    }

    /**
     * Assigns or reassigns a task to a staff member of the manager's venue (MGR-22..27, STF-26).
     *
     * @param actor   acting manager
     * @param taskId  task ID
     * @param staffId staff user ID
     * @return updated Task
     */
    public Task assignTask(User actor, String taskId, String staffId) {
        Task task = getTask(taskId);
        Venue venue = task.getBooking().getVenue();
        AccessGuard.requireVenueManager(actor, venue);
        User target = userRepository.findById(staffId)
                .orElseThrow(() -> new NotFoundException("Staff not found: " + staffId));
        if (target.getRole() != Role.STAFF) {
            throw new AccessDeniedException("Target user is not Staff.");
        }
        Staff staff = (Staff) target;
        if (staff.getAssignedVenue() == null || !venue.getVenueId().equals(staff.getAssignedVenue().getVenueId())) {
            throw new AccessDeniedException("Staff member is not assigned to this venue.");
        }
        task.reassign(staff);
        taskRepository.save(task);
        notificationService.notify(staff, NotificationType.TASK,
                "Task assigned: " + task.getDescription() + " (Due: " + task.getDeadline() + ")");
        activityLogService.log(actor, "Assigned task " + taskId + " to " + staff.getName());
        return task;
    }

    /**
     * Updates task instructions, deadline, or priority.
     *
     * @param actor        acting manager
     * @param taskId       task ID
     * @param description  new description
     * @param instructions new instructions
     * @param deadline     new deadline
     * @param priority     new priority
     * @return updated Task
     */
    public Task updateTask(User actor, String taskId, String description, String instructions,
            LocalDate deadline, TaskPriority priority) {
        Task task = getTask(taskId);
        AccessGuard.requireVenueManager(actor, task.getBooking().getVenue());
        task.update(description, instructions, deadline, priority);
        taskRepository.save(task);
        if (task.getAssignedStaff() != null) {
            notificationService.notify(task.getAssignedStaff(), NotificationType.TASK,
                    "Task updated: " + task.getDescription());
        }
        return task;
    }

    /**
     * Returns tasks assigned to the acting staff member (STF-06..10).
     *
     * @param actor acting staff
     * @return list of tasks
     */
    public List<Task> getMyTasks(User actor) {
        AccessGuard.requireRole(actor, Role.STAFF);
        List<Task> result = new ArrayList<>();
        for (Task t : taskRepository.findAll()) {
            if (t.getAssignedStaff() != null && actor.getUserId().equals(t.getAssignedStaff().getUserId())) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Returns completed tasks for the acting staff member.
     *
     * @param actor acting staff
     * @return list of completed tasks
     */
    public List<Task> getMyCompletedTasks(User actor) {
        AccessGuard.requireRole(actor, Role.STAFF);
        List<Task> result = new ArrayList<>();
        for (Task t : getMyTasks(actor)) {
            if (t.getStatus() == TaskStatus.COMPLETED) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Starts a task assigned to the acting staff member.
     *
     * @param actor  acting staff
     * @param taskId task ID
     * @return updated Task
     */
    public Task startTask(User actor, String taskId) {
        Task task = getTask(taskId);
        AccessGuard.requireAssignedStaff(actor, task);
        task.start();
        taskRepository.save(task);
        notifyManagerOfTaskChange(task, "Task started by " + actor.getName() + ": " + task.getDescription());
        return task;
    }

    /**
     * Completes a task assigned to the acting staff member.
     *
     * @param actor  acting staff
     * @param taskId task ID
     * @return updated Task
     */
    public Task completeTask(User actor, String taskId) {
        Task task = getTask(taskId);
        AccessGuard.requireAssignedStaff(actor, task);
        task.markDone();
        taskRepository.save(task);
        notifyManagerOfTaskChange(task, "Task completed by " + actor.getName() + ": " + task.getDescription());
        return task;
    }

    /**
     * Reports a problem on a task and notifies the manager.
     *
     * @param actor  acting staff
     * @param taskId task ID
     * @param reason problem description
     * @return updated Task
     */
    public Task reportTaskProblem(User actor, String taskId, String reason) {
        Task task = getTask(taskId);
        AccessGuard.requireAssignedStaff(actor, task);
        task.reportProblem(reason);
        taskRepository.save(task);
        notifyManagerOfTaskChange(task, "Task problem reported by " + actor.getName() + ": " + reason);
        return task;
    }

    /**
     * Returns all tasks for a manager's venues.
     *
     * @param actor acting manager
     * @return list of tasks
     */
    public List<Task> getTasksForManager(User actor) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        List<Task> result = new ArrayList<>();
        for (Task t : taskRepository.findAll()) {
            if (t.getBooking() != null && t.getBooking().getVenue() != null
                    && t.getBooking().getVenue().getManager() != null
                    && actor.getUserId().equals(t.getBooking().getVenue().getManager().getUserId())) {
                result.add(t);
            }
        }
        return result;
    }

    private void notifyManagerOfTaskChange(Task task, String message) {
        if (task.getBooking() != null && task.getBooking().getVenue() != null) {
            notificationService.notify(task.getBooking().getVenue().getManager(), NotificationType.TASK, message);
        }
    }

    private Task getTask(String taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found: " + taskId));
    }
}
