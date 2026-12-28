

/**
 * @author Limna
 * @version 1.0
 * @created 27-Dec-2026 02:37:34
 */
public class Venue {

	private int venueId;
	private String name;
	private String location;
	private int capacity;
	private double pricePerDay;
	private boolean active;
	public AddOn m_AddOn;

	public Venue(){

	}

	public void finalize() throws Throwable {

	}
	/**
	 * 
	 * @param start
	 * @param end
	 */
	public boolean checkAvailability(LocalDate start, LocalDate end){
		return false;
	}

	/**
	 * 
	 * @param price
	 */
	public void setPricePerDay(double price){

	}

	public void deactive(){

	}
}//end Venue