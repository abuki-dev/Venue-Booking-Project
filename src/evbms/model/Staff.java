package evbms.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Staff user assigned to a venue to execute tasks and report venue issues.
 */
public class Staff extends User {
    private Venue assignedVenue;
    private List<Task> assignedTasks = new ArrayList<>();
    private List<VenueIssue> reportedIssues = new ArrayList<>();

    /**
     * Default no-arg constructor.
     */
    public Staff() {
        super();
    }

    /**
     * Full constructor for Staff.
     *
     * @param userId       unique user ID
     * @param name         full name
     * @param email        email address
     * @param phone        phone number
     * @param passwordHash hashed password
     * @param active       active flag
     */
    public Staff(String userId, String name, String email, String phone, String passwordHash, boolean active) {
        super(userId, name, email, phone, passwordHash, active);
    }

    @Override
    public Role getRole() {
        return Role.STAFF;
    }

    /**
     * Returns all tasks assigned to this staff member.
     *
     * @return list of tasks
     */
    public List<Task> viewTasks() {
        return Collections.unmodifiableList(assignedTasks);
    }

    /**
     * Returns completed tasks assigned to this staff member.
     *
     * @return list of completed tasks
     */
    public List<Task> viewCompletedTasks() {
        List<Task> completed = new ArrayList<>();
        for (Task task : assignedTasks) {
            if (task.getStatus() == TaskStatus.COMPLETED) {
                completed.add(task);
            }
        }
        return completed;
    }

    /**
     * Starts an assigned task.
     *
     * @param task task to start
     */
    public void startTask(Task task) {
        task.start();
    }

    /**
     * Completes an assigned task.
     *
     * @param task task to complete
     */
    public void completeTask(Task task) {
        task.markDone();
    }

    /**
     * Reports a problem on an assigned task.
     *
     * @param task   task
     * @param reason problem description
     */
    public void reportTaskProblem(Task task, String reason) {
        task.reportProblem(reason);
    }

    /**
     * Returns upcoming confirmed bookings at the assigned venue that have tasks for this staff member.
     *
     * @return list of bookings
     */
    public List<Booking> viewSchedule() {
        List<Booking> schedule = new ArrayList<>();
        for (Task task : assignedTasks) {
            Booking b = task.getBooking();
            if (b != null && b.getStatus() == BookingStatus.CONFIRMED && !schedule.contains(b)) {
                schedule.add(b);
            }
        }
        return schedule;
    }

    /**
     * Reports a venue issue with default OTHER type.
     *
     * @param venue       venue
     * @param description issue description
     * @return created VenueIssue
     */
    public VenueIssue reportIssue(Venue venue, String description) {
        return reportIssue(venue, IssueType.OTHER, description, Collections.emptyList());
    }

    /**
     * Reports a venue issue with full details.
     *
     * @param venue       venue
     * @param type        issue type
     * @param description issue description
     * @param photos      optional photo filenames
     * @return created VenueIssue
     */
    public VenueIssue reportIssue(Venue venue, IssueType type, String description, List<String> photos) {
        VenueIssue issue = new VenueIssue();
        issue.setVenue(venue);
        issue.setStaff(this);
        issue.setType(type);
        issue.setDescription(description);
        issue.setPhotos(photos);
        issue.validate();
        this.reportedIssues.add(issue);
        return issue;
    }

    /**
     * Returns issues reported by this staff member.
     *
     * @return list of issues
     */
    public List<VenueIssue> viewMyIssues() {
        return Collections.unmodifiableList(reportedIssues);
    }

    /**
     * Adds a task to this staff member's list.
     *
     * @param task task to add
     */
    public void addTask(Task task) {
        if (task != null && !this.assignedTasks.contains(task)) {
            this.assignedTasks.add(task);
        }
    }

    public Venue getAssignedVenue() {
        return assignedVenue;
    }

    public void setAssignedVenue(Venue assignedVenue) {
        this.assignedVenue = assignedVenue;
    }

    public List<Task> getAssignedTasks() {
        return Collections.unmodifiableList(assignedTasks);
    }

    public void setAssignedTasks(List<Task> assignedTasks) {
        this.assignedTasks = assignedTasks == null ? new ArrayList<>() : new ArrayList<>(assignedTasks);
    }

    public List<VenueIssue> getReportedIssues() {
        return Collections.unmodifiableList(reportedIssues);
    }

    public void setReportedIssues(List<VenueIssue> reportedIssues) {
        this.reportedIssues = reportedIssues == null ? new ArrayList<>() : new ArrayList<>(reportedIssues);
    }
}
