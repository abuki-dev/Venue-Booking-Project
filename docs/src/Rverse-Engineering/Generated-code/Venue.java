import java.util.ArrayList;
import java.util.List;

public class Venue {
    private int venueId;
    private String name;
    private String location;
    private int capacity;
    private double pricePerHour;
    private String status;
    private User user;
    private List<RoomFacility> roomFacilities = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();

    public Venue() {}

    public Venue(int venueId, String name, String location, int capacity, double pricePerHour, String status) {
        this.venueId = venueId;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
        this.pricePerHour = pricePerHour;
        this.status = status;
    }

    public int getVenueId() { return venueId; }
    public void setVenueId(int venueId) { this.venueId = venueId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean checkAvailability() { return true; }
    public void setPrice(double price) { this.pricePerHour = price; }
    public String getDetails() { return name + " - " + location; }
}
