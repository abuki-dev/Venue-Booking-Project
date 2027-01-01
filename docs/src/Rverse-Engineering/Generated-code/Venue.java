import java.time.LocalDate;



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
		return active && start != null && end != null && !end.isBefore(start);
	}

	/**
	 * 
	 * @param price
	 */
	public void setPricePerDay(double price){
		if (price <= 0) {
			throw new IllegalArgumentException("Price must be positive");
		}
		pricePerDay = price;
	}

	public void deactive(){
		active = false;
	}

	public Venue(int venueId, String name, String location, int capacity, double pricePerDay, boolean active){
		this.venueId = venueId;
		this.name = name;
		this.location = location;
		this.capacity = capacity;
		this.pricePerDay = pricePerDay;
		this.active = active;
	}

	public int getVenueId(){
		return venueId;
	}

	public void setVenueId(int venueId){
		this.venueId = venueId;
	}

	public String getName(){
		return name;
	}

	public void setName(String name){
		this.name = name;
	}

	public String getLocation(){
		return location;
	}

	public void setLocation(String location){
		this.location = location;
	}

	public int getCapacity(){
		return capacity;
	}

	public void setCapacity(int capacity){
		this.capacity = capacity;
	}

	public double getPricePerDay(){
		return pricePerDay;
	}

	public boolean isActive(){
		return active;
	}

	public void setActive(boolean active){
		this.active = active;
	}
}//end Venue