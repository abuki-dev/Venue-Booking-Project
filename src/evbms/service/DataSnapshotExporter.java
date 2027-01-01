package evbms.service;

import evbms.model.Booking;
import evbms.model.Payment;
import evbms.model.Refund;
import evbms.model.User;
import evbms.model.Venue;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * Exports a plain-text snapshot of all system data (ADM-NFR-09 daily-backup substitute).
 */
public final class DataSnapshotExporter {
    private DataSnapshotExporter() {
    }

    /**
     * Writes a snapshot of users, venues, bookings, payments, and refunds to the target file.
     *
     * @param ctx        application context
     * @param outputFile target file path
     * @throws IOException if writing fails
     */
    public static void exportSnapshot(AppContext ctx, Path outputFile) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("EVBMS DATA SNAPSHOT - ").append(LocalDateTime.now(ctx.getClock())).append("\n\n");
        sb.append("=== USERS ===\n");
        for (User u : ctx.getUserRepository().findAll()) {
            sb.append(u).append("\n");
        }
        sb.append("\n=== VENUES ===\n");
        for (Venue v : ctx.getVenueRepository().findAll()) {
            sb.append(v).append("\n");
        }
        sb.append("\n=== BOOKINGS ===\n");
        for (Booking b : ctx.getBookingRepository().findAll()) {
            sb.append(b).append("\n");
        }
        sb.append("\n=== PAYMENTS ===\n");
        for (Payment p : ctx.getPaymentRepository().findAll()) {
            sb.append(p).append("\n");
        }
        sb.append("\n=== REFUNDS ===\n");
        for (Refund r : ctx.getRefundRepository().findAll()) {
            sb.append(r).append("\n");
        }
        Files.write(outputFile, sb.toString().getBytes(StandardCharsets.UTF_8));
    }
}
