import java.util.ArrayList;
import java.util.List;

public class Admin extends User {
    private int adminId;
    private List<Booking> managedBookings = new ArrayList<>();

    public void manageSystem() {}
}
