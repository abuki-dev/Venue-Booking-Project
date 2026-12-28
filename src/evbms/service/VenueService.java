package evbms.service;

import evbms.exception.NotFoundException;
import evbms.model.AddOn;
import evbms.model.PricingRule;
import evbms.model.User;
import evbms.model.Venue;
import evbms.model.VenueCategory;
import evbms.repository.InMemoryVenueRepository;
import evbms.util.AccessGuard;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides venue browsing, filtering, availability calendar, and manager pricing/blocking operations.
 */
public class VenueService {
    private final InMemoryVenueRepository venueRepository;
    private final ActivityLogService activityLogService;
    private final Clock clock;

    /**
     * Creates a VenueService.
     *
     * @param venueRepository    venue repository
     * @param activityLogService activity log service
     * @param clock              system clock
     */
    public VenueService(InMemoryVenueRepository venueRepository, ActivityLogService activityLogService, Clock clock) {
        this.venueRepository = venueRepository;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Browses and filters active venues without requiring login (CLI-05/06).
     *
     * @param category    optional category filter
     * @param minCapacity optional minimum capacity
     * @param location    optional location substring
     * @param maxPrice    optional maximum daily price
     * @return matching active venues
     */
    public List<Venue> browseVenues(VenueCategory category, Integer minCapacity, String location, Double maxPrice) {
        List<Venue> result = new ArrayList<>();
        for (Venue v : venueRepository.findAll()) {
            if (!v.isActive()) {
                continue;
            }
            if (category != null && (v.getCategory() == null
                    || !category.getCategoryId().equals(v.getCategory().getCategoryId()))) {
                continue;
            }
            if (minCapacity != null && v.getCapacity() < minCapacity) {
                continue;
            }
            if (location != null && !location.trim().isEmpty()
                    && !v.getLocation().toLowerCase().contains(location.trim().toLowerCase())) {
                continue;
            }
            if (maxPrice != null && v.getPricePerDay() > maxPrice) {
                continue;
            }
            result.add(v);
        }
        return result;
    }

    /**
     * Returns venue details by ID (CLI-07).
     *
     * @param venueId venue ID
     * @return Venue
     */
    public Venue getVenueDetails(String venueId) {
        return venueRepository.findById(venueId)
                .orElseThrow(() -> new NotFoundException("Venue not found: " + venueId));
    }

    /**
     * Returns a monthly availability calendar mapping each date to "AVAILABLE" or "BOOKED" (CLI-08).
     *
     * @param venueId venue ID
     * @param month   target YearMonth
     * @return ordered map of date to status string
     */
    public Map<LocalDate, String> getAvailabilityCalendar(String venueId, YearMonth month) {
        Venue venue = getVenueDetails(venueId);
        LocalDateTime now = LocalDateTime.now(clock);
        Map<LocalDate, String> calendar = new LinkedHashMap<>();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            boolean available = venue.checkAvailability(date, date, now);
            calendar.put(date, available ? "AVAILABLE" : "BOOKED");
        }
        return calendar;
    }

    /**
     * Updates a venue's base daily price (MGR-15/16).
     *
     * @param actor    acting manager
     * @param venueId  venue ID
     * @param newPrice new daily price
     */
    public void setPrice(User actor, String venueId, double newPrice) {
        Venue venue = getVenueDetails(venueId);
        AccessGuard.requireVenueManager(actor, venue);
        double oldPrice = venue.getPricePerDay();
        venue.setPricePerDay(newPrice, actor.getName());
        venueRepository.save(venue);
        activityLogService.log(actor, "Updated price for " + venue.getName() + " from " + oldPrice + " to " + newPrice);
    }

    /**
     * Adds a pricing rule to a venue (MGR-17).
     *
     * @param actor       acting manager
     * @param venueId     venue ID
     * @param ruleId      rule ID
     * @param name        rule name
     * @param start       optional start date
     * @param end         optional end date
     * @param days        optional days of week
     * @param pricePerDay rule price
     * @return created PricingRule
     */
    public PricingRule addPricingRule(User actor, String venueId, String ruleId, String name,
            LocalDate start, LocalDate end, Set<DayOfWeek> days, double pricePerDay) {
        Venue venue = getVenueDetails(venueId);
        AccessGuard.requireVenueManager(actor, venue);
        PricingRule rule = new PricingRule(ruleId, name, start, end, days, pricePerDay);
        venue.addPricingRule(rule);
        venueRepository.save(venue);
        activityLogService.log(actor, "Added pricing rule '" + name + "' to " + venue.getName());
        return rule;
    }

    /**
     * Blocks a date range on a venue (MGR-18/19).
     *
     * @param actor   acting manager
     * @param venueId venue ID
     * @param start   start date
     * @param end     end date
     * @param reason  block reason
     */
    public void blockDates(User actor, String venueId, LocalDate start, LocalDate end, String reason) {
        Venue venue = getVenueDetails(venueId);
        AccessGuard.requireVenueManager(actor, venue);
        venue.blockDates(start, end, reason);
        venueRepository.save(venue);
        activityLogService.log(actor, "Blocked dates " + start + " to " + end + " on " + venue.getName());
    }

    /**
     * Adds an add-on to a venue.
     *
     * @param actor   acting manager
     * @param venueId venue ID
     * @param addOn   add-on
     */
    public void addAddOn(User actor, String venueId, AddOn addOn) {
        Venue venue = getVenueDetails(venueId);
        AccessGuard.requireVenueManager(actor, venue);
        venue.addAddOn(addOn);
        venueRepository.save(venue);
    }
}
