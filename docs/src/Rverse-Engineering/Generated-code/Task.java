import java.util.Date;

public class Task {
    private int taskId;
    private String description;
    private String status;
    private Date assignedDate;
    private Staff assignedBy;
    private Report generatedReport;

    public Task() {}

    public Task(int taskId, String description, String status, Date assignedDate) {
        this.taskId = taskId;
        this.description = description;
        this.status = status;
        this.assignedDate = assignedDate;
    }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getAssignedDate() { return assignedDate; }
    public void setAssignedDate(Date assignedDate) { this.assignedDate = assignedDate; }

    public void assignTask() {}
    public void viewTasks() {}
    public void markTaskDone() { this.status = "Done"; }
}
