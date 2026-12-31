package evbms.service;

import evbms.model.AddOn;
import evbms.model.Admin;
import evbms.model.Client;
import evbms.model.Manager;
import evbms.model.Role;
import evbms.model.Staff;
import evbms.model.User;
import evbms.model.Venue;
import evbms.model.VenueCategory;
import evbms.util.PasswordHasher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Optionally imports users and venues from CSV files, skipping silently if missing and reporting bad lines.
 */
public final class DataImporter {
    private DataImporter() {
    }

    /**
     * Imports users from a CSV file if it exists.
     *
     * @param ctx     application context
     * @param csvPath path to users.csv
     * @return list of warning messages for bad lines
     */
    public static List<String> importUsers(AppContext ctx, Path csvPath) {
        List<String> warnings = new ArrayList<>();
        if (csvPath == null || !Files.exists(csvPath)) {
            return warnings;
        }
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] cols = line.split(",", -1);
                if (cols.length < 5) {
                    warnings.add("users.csv line " + (i + 1) + ": expected 5 columns");
                    continue;
                }
                try {
                    Role role = Role.valueOf(cols[0].trim().toUpperCase());
                    String name = cols[1].trim();
                    String email = cols[2].trim().toLowerCase();
                    String phone = cols[3].trim();
                    String password = cols[4].trim();
                    if (ctx.getUserRepository().findByEmail(email).isPresent()) {
                        continue;
                    }
                    String id = ctx.getUserRepository().nextId();
                    String hash = PasswordHasher.hash(password);
                    User user;
                    switch (role) {
                        case ADMIN:
                            user = new Admin(id, name, email, phone, hash, true);
                            break;
                        case MANAGER:
                            user = new Manager(id, name, email, phone, hash, true);
                            break;
                        case STAFF:
                            user = new Staff(id, name, email, phone, hash, true);
                            break;
                        default:
                            user = new Client(id, name, email, phone, hash, true);
                    }
                    ctx.getUserRepository().save(user);
                } catch (RuntimeException e) {
                    warnings.add("users.csv line " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            warnings.add("Failed to read users.csv: " + e.getMessage());
        }
        return warnings;
    }

    /**
     * Imports venues from a CSV file if it exists.
     *
     * @param ctx     application context
     * @param csvPath path to venues.csv
     * @return list of warning messages for bad lines
     */
    public static List<String> importVenues(AppContext ctx, Path csvPath) {
        List<String> warnings = new ArrayList<>();
        if (csvPath == null || !Files.exists(csvPath)) {
            return warnings;
        }
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] cols = line.split(",", -1);
                if (cols.length < 6) {
                    warnings.add("venues.csv line " + (i + 1) + ": expected at least 6 columns");
                    continue;
                }
                try {
                    String name = cols[0].trim();
                    boolean exists = ctx.getVenueRepository().findAll().stream()
                            .anyMatch(v -> v.getName().equalsIgnoreCase(name));
                    if (exists) {
                        continue;
                    }
                    String location = cols[1].trim();
                    String catName = cols[2].trim();
                    int capacity = Integer.parseInt(cols[3].trim());
                    double price = Double.parseDouble(cols[4].trim());
                    String mgrEmail = cols[5].trim();
                    User mgrUser = ctx.getUserRepository().findByEmail(mgrEmail).orElse(null);
                    if (!(mgrUser instanceof Manager)) {
                        warnings.add("venues.csv line " + (i + 1) + ": manager not found " + mgrEmail);
                        continue;
                    }
                    VenueCategory cat = ctx.getCategoryRepository().findAll().stream()
                            .filter(c -> c.getName().equalsIgnoreCase(catName))
                            .findFirst()
                            .orElseGet(() -> ctx.getCategoryRepository().save(
                                    new VenueCategory(ctx.getCategoryRepository().nextId(), catName)));
                    Venue venue = new Venue(ctx.getVenueRepository().nextId(), name, location, cat,
                            capacity, price, true, (Manager) mgrUser);
                    if (cols.length >= 7 && !cols[6].trim().isEmpty()) {
                        String[] addOnParts = cols[6].trim().split("\\|");
                        for (String part : addOnParts) {
                            String[] kv = part.split(":");
                            if (kv.length == 2) {
                                venue.addAddOn(new AddOn(ctx.getIdGenerator().nextId("ADD"),
                                        kv[0].trim(), Double.parseDouble(kv[1].trim())));
                            }
                        }
                    }
                    ((Manager) mgrUser).addVenue(venue);
                    ctx.getVenueRepository().save(venue);
                } catch (RuntimeException e) {
                    warnings.add("venues.csv line " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            warnings.add("Failed to read venues.csv: " + e.getMessage());
        }
        return warnings;
    }
}
