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

    public boolean checkAvailability() { return true; }
    public void setPrice(double price) {}
    public String getDetails() { return ""; }
}
