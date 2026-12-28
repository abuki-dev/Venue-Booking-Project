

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
		return 0;
	}

	/**
	 * 
	 * @param other
	 */
	public boolean overlaps(Booking other){
		return false;
	}

	public void approve(){

	}

	/**
	 * 
	 * @param reason
	 */
	public void reject(String reason){

	}

	public void cancel(){

	}
}//end Booking