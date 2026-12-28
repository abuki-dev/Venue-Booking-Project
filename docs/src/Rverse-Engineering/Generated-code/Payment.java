import java.util.Date;

public class Payment {
    private int paymentId;
    private double amount;
    private String paymentMethod;
    private Date paymentDate;
    private String status;
    private Booking booking;

    public Payment() {}

    public Payment(int paymentId, double amount, String paymentMethod, Date paymentDate, String status) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void makePayment() {}
    public boolean verifyPayment() { return true; }
    public void refundPayment() {}
}
