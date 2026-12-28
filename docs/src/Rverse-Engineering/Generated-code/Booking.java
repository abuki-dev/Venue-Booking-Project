import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;



/**
 * @author Limna
 * @version 1.0
 * @created 27-Dec-2026 02:37:34
 */
public class Booking {

	private int bookingid;
	private LocalDate startDate;
	private LocalDate endDate;
	private LocalTime startTime;
	private LocalTime endTime;
	private int guestCount;
	private String eventType;
	private BookingStatus status;
	private double totalAmount;
	public Venue m_Venue;
	public payment m_payment;
	public Task m_Task;
	public AddOn m_AddOn;

	public Booking(){

	}

	public void finalize() throws Throwable {

	}
	public double calculateTotal(){
		long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
		totalAmount = days * m_Venue.getPricePerDay();
		return totalAmount;
	}

	/**
	 * 
	 * @param other
	 */
	public boolean overlaps(Booking other){
		return !startDate.isAfter(other.endDate) && !endDate.isBefore(other.startDate);
	}

	public void approve(){
		status = BookingStatus.CONFIRMED;
	}

	/**
	 * 
	 * @param reason
	 */
	public void reject(String reason){
		status = BookingStatus.REJECTED;
	}

	public void cancel(){
		status = BookingStatus.CANCELLED;
	}

	public Booking(int bookingid, LocalDate startDate, LocalDate endDate, LocalTime startTime, LocalTime endTime, int guestCount, String eventType, BookingStatus status, double totalAmount){
		this.bookingid = bookingid;
		this.startDate = startDate;
		this.endDate = endDate;
		this.startTime = startTime;
		this.endTime = endTime;
		this.guestCount = guestCount;
		this.eventType = eventType;
		this.status = status;
		this.totalAmount = totalAmount;
	}

	public int getBookingid(){
		return bookingid;
	}

	public void setBookingid(int bookingid){
		this.bookingid = bookingid;
	}

	public LocalDate getStartDate(){
		return startDate;
	}

	public void setStartDate(LocalDate startDate){
		this.startDate = startDate;
	}

	public LocalDate getEndDate(){
		return endDate;
	}

	public void setEndDate(LocalDate endDate){
		this.endDate = endDate;
	}

	public LocalTime getStartTime(){
		return startTime;
	}

	public void setStartTime(LocalTime startTime){
		this.startTime = startTime;
	}

	public LocalTime getEndTime(){
		return endTime;
	}

	public void setEndTime(LocalTime endTime){
		this.endTime = endTime;
	}

	public int getGuestCount(){
		return guestCount;
	}

	public void setGuestCount(int guestCount){
		this.guestCount = guestCount;
	}

	public String getEventType(){
		return eventType;
	}

	public void setEventType(String eventType){
		this.eventType = eventType;
	}

	public BookingStatus getStatus(){
		return status;
	}

	public void setStatus(BookingStatus status){
		this.status = status;
	}

	public double getTotalAmount(){
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount){
		this.totalAmount = totalAmount;
	}
}//end Booking