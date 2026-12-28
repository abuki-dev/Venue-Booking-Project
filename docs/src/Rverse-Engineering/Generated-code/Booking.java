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

    public Booking() {}

    public Booking(int bookingId, Date bookingDate, Time startTime, Time endTime, String status, double totalAmount) {
        this.bookingId = bookingId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public Date getBookingDate() { return bookingDate; }
    public void setBookingDate(Date bookingDate) { this.bookingDate = bookingDate; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public void createBooking() {}
    public void approveBooking() {}
    public void cancelBooking() {}
    public double calculateTotal() { return totalAmount; }
}
