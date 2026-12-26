import java.util.ArrayList;
import java.util.List;

public class Admin extends User {
    private int adminId;
    private List<Booking> managedBookings = new ArrayList<>();

    public Admin() {
        super();
    }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public void manageSystem() {}
}
