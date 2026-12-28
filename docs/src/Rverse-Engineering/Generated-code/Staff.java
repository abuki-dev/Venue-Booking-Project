import java.util.List;
import java.util.ArrayList;

public class Staff extends User {
    private List<Task> assignedTasks = new ArrayList<>();

    public List<Task> viewTasks() {
        return null;
    }

    public VenueIssue reportIssue(Venue venue, String description) {
        return null;
    }
}
