package evbms.model;

import evbms.util.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents an event venue available for booking.
 */
public class Venue {
    private String venueId;
    private String name;
    private String location;
    private VenueCategory category;
    private int capacity;
    private double pricePerDay;
    private boolean active = true;
    private List<String> photos = new ArrayList<>();
    private List<AddOn> addOns = new ArrayList<>();
    private Manager manager;
    private List<Staff> staffMembers = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private List<BlockedRange> blockedRanges = new ArrayList<>();
    private List<PricingRule> pricingRules = new ArrayList<>();
    private List<PriceHistory> priceHistory = new ArrayList<>();

    /**
     * Default no-arg constructor.
     */
    public Venue() {
    }

    /**
     * Full constructor.
     *
     * @param venueId     unique venue ID
     * @param name        venue name
     * @param location    venue location
     * @param category    venue category
     * @param capacity    maximum guest capacity
     * @param pricePerDay base price per day
     * @param active      active status
     * @param manager     assigned manager
     */
    public Venue(String venueId, String name, String location, VenueCategory category,
            int capacity, double pricePerDay, boolean active, Manager manager) {
        setVenueId(venueId);
        setName(name);
        setLocation(location);
        setCategory(category);
        setCapacity(capacity);
        setPricePerDay(pricePerDay);
        this.active = active;
        this.manager = manager;
    }

    /**
     * Checks availability for [start, end] at the current time.
     *
     * @param start start date
     * @param end   end date
     * @return true if available
     */
    public boolean checkAvailability(LocalDate start, LocalDate end) {
        return checkAvailability(start, end, LocalDateTime.now());
    }

    /**
     * Checks availability for [start, end] against blocked ranges and active/held bookings.
     *
     * @param start start date
     * @param end   end date
     * @param now   current timestamp for hold expiry checks
     * @return true if available
     */
    public boolean checkAvailability(LocalDate start, LocalDate end, LocalDateTime now) {
        Validator.requireValidDateRange(start, end);
        if (!active) {
            return false;
        }
        for (BlockedRange range : blockedRanges) {
            if (range.overlaps(start, end)) {
                return false;
            }
        }
        for (Booking booking : bookings) {
            if (booking.blocksDates(now) && booking.overlapsDates(start, end)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Updates the base daily price and records a PriceHistory entry.
     *
     * @param newPrice  new price per day (> 0)
     * @param changedBy actor name
     */
    public void setPricePerDay(double newPrice, String changedBy) {
        Validator.requirePositive(newPrice, "Price per day");
        if (this.pricePerDay > 0) {
            this.priceHistory.add(new PriceHistory(this.pricePerDay, newPrice, LocalDateTime.now(), changedBy));
        }
        this.pricePerDay = newPrice;
    }

    /**
     * Returns the effective price for a specific date, applying any matching PricingRule (MGR-17).
     *
     * @param date target date
     * @return effective price for that date
     */
    public double priceForDate(LocalDate date) {
        for (PricingRule rule : pricingRules) {
            if (rule.appliesTo(date)) {
                return rule.getPricePerDay();
            }
        }
        return pricePerDay;
    }

    /**
     * Blocks a date range on this venue.
     *
     * @param start  start date
     * @param end    end date
     * @param reason reason for blocking
     */
    public void blockDates(LocalDate start, LocalDate end, String reason) {
        this.blockedRanges.add(new BlockedRange(start, end, reason));
    }

    /**
     * Activates this venue.
     */
    public void activate() {
        this.active = true;
    }

    /**
     * Deactivates this venue.
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Adds an add-on to this venue.
     *
     * @param addOn add-on to add
     */
    public void addAddOn(AddOn addOn) {
        if (addOn != null && !this.addOns.contains(addOn)) {
            this.addOns.add(addOn);
        }
    }

    /**
     * Removes an add-on from this venue.
     *
     * @param addOn add-on to remove
     */
    public void removeAddOn(AddOn addOn) {
        this.addOns.remove(addOn);
    }

    /**
     * Adds a pricing rule to this venue.
     *
     * @param rule pricing rule
     */
    public void addPricingRule(PricingRule rule) {
        if (rule != null) {
            this.pricingRules.add(rule);
        }
    }

    /**
     * Links a booking to this venue.
     *
     * @param booking booking to add
     */
    public void addBooking(Booking booking) {
        if (booking != null && !this.bookings.contains(booking)) {
            this.bookings.add(booking);
        }
    }

    /**
     * Links a staff member to this venue.
     *
     * @param staff staff member
     */
    public void addStaffMember(Staff staff) {
        if (staff != null && !this.staffMembers.contains(staff)) {
            this.staffMembers.add(staff);
        }
    }

    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = Validator.requireNonBlank(venueId, "Venue ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireNonBlank(name, "Venue name");
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = Validator.requireNonBlank(location, "Location");
    }

    public VenueCategory getCategory() {
        return category;
    }

    public void setCategory(VenueCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Venue category is required.");
        }
        this.category = category;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        Validator.requirePositiveInt(capacity, "Capacity");
        this.capacity = capacity;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(double pricePerDay) {
        Validator.requirePositive(pricePerDay, "Price per day");
        this.pricePerDay = pricePerDay;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getPhotos() {
        return Collections.unmodifiableList(photos);
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos == null ? new ArrayList<>() : new ArrayList<>(photos);
    }

    public List<AddOn> getAddOns() {
        return Collections.unmodifiableList(addOns);
    }

    public void setAddOns(List<AddOn> addOns) {
        this.addOns = addOns == null ? new ArrayList<>() : new ArrayList<>(addOns);
    }

    public Manager getManager() {
        return manager;
    }

    public void setManager(Manager manager) {
        this.manager = manager;
    }

    public List<Staff> getStaffMembers() {
        return Collections.unmodifiableList(staffMembers);
    }

    public void setStaffMembers(List<Staff> staffMembers) {
        this.staffMembers = staffMembers == null ? new ArrayList<>() : new ArrayList<>(staffMembers);
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings == null ? new ArrayList<>() : new ArrayList<>(bookings);
    }

    public List<BlockedRange> getBlockedRanges() {
        return Collections.unmodifiableList(blockedRanges);
    }

    public void setBlockedRanges(List<BlockedRange> blockedRanges) {
        this.blockedRanges = blockedRanges == null ? new ArrayList<>() : new ArrayList<>(blockedRanges);
    }

    public List<PricingRule> getPricingRules() {
        return Collections.unmodifiableList(pricingRules);
    }

    public void setPricingRules(List<PricingRule> pricingRules) {
        this.pricingRules = pricingRules == null ? new ArrayList<>() : new ArrayList<>(pricingRules);
    }

    public List<PriceHistory> getPriceHistory() {
        return Collections.unmodifiableList(priceHistory);
    }

    public void setPriceHistory(List<PriceHistory> priceHistory) {
        this.priceHistory = priceHistory == null ? new ArrayList<>() : new ArrayList<>(priceHistory);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Venue)) {
            return false;
        }
        Venue venue = (Venue) o;
        return Objects.equals(venueId, venue.venueId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(venueId);
    }

    @Override
    public String toString() {
        return "Venue{venueId='" + venueId + "', name='" + name + "', location='" + location
                + "', capacity=" + capacity + ", pricePerDay=" + pricePerDay + ", active=" + active + "}";
    }
}
