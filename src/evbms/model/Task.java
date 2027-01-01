package evbms.model;

import evbms.exception.InvalidStateException;
import evbms.util.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents an event preparation task assigned to a staff member.
 */
public class Task {
    private String taskId;
    private String description;
    private String instructions;
    private LocalDate deadline;
    private TaskPriority priority = TaskPriority.MEDIUM;
    private TaskType type;
    private TaskStatus status = TaskStatus.PENDING;
    private Booking booking;
    private Staff assignedStaff;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String problemReason;

    /**
     * Default no-arg constructor.
     */
    public Task() {
    }

    /**
     * Full constructor.
     *
     * @param taskId       unique task ID
     * @param description  task description
     * @param instructions task instructions
     * @param deadline     deadline date
     * @param priority     task priority
     * @param type         task type
     * @param booking      associated booking
     * @param createdAt    creation timestamp
     */
    public Task(String taskId, String description, String instructions, LocalDate deadline,
            TaskPriority priority, TaskType type, Booking booking, LocalDateTime createdAt) {
        setTaskId(taskId);
        setDescription(description);
        this.instructions = instructions;
        this.deadline = deadline;
        this.priority = priority == null ? TaskPriority.MEDIUM : priority;
        this.type = type;
        this.booking = booking;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    /**
     * Starts a PENDING task.
     */
    public void start() {
        if (status != TaskStatus.PENDING) {
            throw new InvalidStateException("Only PENDING tasks can be started.");
        }
        this.status = TaskStatus.IN_PROGRESS;
    }

    /**
     * Marks a task as COMPLETED.
     */
    public void markDone() {
        if (status == TaskStatus.COMPLETED) {
            throw new InvalidStateException("Task is already completed.");
        }
        this.status = TaskStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * Reports a problem on this task with a required reason.
     *
     * @param reason problem description
     */
    public void reportProblem(String reason) {
        this.problemReason = Validator.requireNonBlank(reason, "Problem reason");
    }

    /**
     * Checks whether this task is overdue as of the given date.
     *
     * @param today reference date
     * @return true if not completed and deadline is before today
     */
    public boolean isOverdue(LocalDate today) {
        return status != TaskStatus.COMPLETED && deadline != null && today != null && deadline.isBefore(today);
    }

    /**
     * Reassigns this task to a staff member.
     *
     * @param staff target staff member
     */
    public void reassign(Staff staff) {
        this.assignedStaff = staff;
        if (staff != null) {
            staff.addTask(this);
        }
    }

    /**
     * Updates task details.
     *
     * @param description  new description
     * @param instructions new instructions
     * @param deadline     new deadline
     * @param priority     new priority
     */
    public void update(String description, String instructions, LocalDate deadline, TaskPriority priority) {
        if (description != null && !description.trim().isEmpty()) {
            this.description = description.trim();
        }
        if (instructions != null) {
            this.instructions = instructions;
        }
        if (deadline != null) {
            this.deadline = deadline;
        }
        if (priority != null) {
            this.priority = priority;
        }
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = Validator.requireNonBlank(taskId, "Task ID");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = Validator.requireNonBlank(description, "Task description");
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskType getType() {
        return type;
    }

    public void setType(TaskType type) {
        this.type = type;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Staff getAssignedStaff() {
        return assignedStaff;
    }

    public void setAssignedStaff(Staff assignedStaff) {
        this.assignedStaff = assignedStaff;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getProblemReason() {
        return problemReason;
    }

    public void setProblemReason(String problemReason) {
        this.problemReason = problemReason;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Task)) {
            return false;
        }
        Task task = (Task) o;
        return Objects.equals(taskId, task.taskId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId);
    }

    @Override
    public String toString() {
        return "Task{taskId='" + taskId + "', type=" + type + ", priority=" + priority
                + ", status=" + status + ", deadline=" + deadline + "}";
    }
}
