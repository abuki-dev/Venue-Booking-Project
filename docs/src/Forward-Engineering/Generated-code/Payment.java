import java.util.Date;

public class Payment {
    private int paymentId;
    private double amount;
    private String paymentMethod;
    private Date paymentDate;
    private String status;
    private Booking booking;

    public void makePayment() {}
    public boolean verifyPayment() { return true; }
    public void refundPayment() {}
}
