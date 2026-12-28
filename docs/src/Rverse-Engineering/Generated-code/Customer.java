import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private List<Booking> bookings = new ArrayList<>();

    public Customer() {
        super();
    }

    public Customer(int userId, String name, String email, String password, String role) {
        super(userId, name, email, password, role);
    }

    public Booking requestBooking() {
        return new Booking();
    }
}
