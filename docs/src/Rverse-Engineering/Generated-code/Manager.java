import java.util.ArrayList;
import java.util.List;

public class Manager extends User {
    private int userId;
    private String name;
    private List<Booking> approvedBookings = new ArrayList<>();

    public Manager() {
        super();
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public void approveBooking() {}
    public void manageBooking() {}
}
