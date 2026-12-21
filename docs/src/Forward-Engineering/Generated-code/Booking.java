import java.sql.Time;
import java.util.Date;

public class Booking {
    private int bookingId;
    private Date bookingDate;
    private Time startTime;
    private Time endTime;
    private String status;
    private double totalAmount;
    private Payment payment;

    public void createBooking() {}
    public void approveBooking() {}
    public void cancelBooking() {}
    public double calculateTotal() { return totalAmount; }
}
