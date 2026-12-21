import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private List<Booking> bookings = new ArrayList<>();

    public Booking requestBooking() {
        return new Booking();
    }
}
