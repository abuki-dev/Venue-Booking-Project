package evbms.model;

import evbms.util.Validator;
import java.time.LocalDate;

/**
 * Represents a manually blocked date range on a venue (e.g., maintenance).
 */
public class BlockedRange {
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;

    /**
     * Default no-arg constructor.
     */
    public BlockedRange() {
    }

    /**
     * Full constructor.
     *
     * @param startDate start date
     * @param endDate   end date
     * @param reason    block reason
     */
    public BlockedRange(LocalDate startDate, LocalDate endDate, String reason) {
        Validator.requireValidDateRange(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = Validator.requireNonBlank(reason, "Block reason");
    }

    /**
     * Checks whether this blocked range overlaps with [start, end].
     *
     * @param start query start date
     * @param end   query end date
     * @return true if overlapping
     */
    public boolean overlaps(LocalDate start, LocalDate end) {
        return !end.isBefore(startDate) && !start.isAfter(endDate);
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = Validator.requireNonBlank(reason, "Block reason");
    }

    @Override
    public String toString() {
        return "BlockedRange{" + startDate + " to " + endDate + ", reason='" + reason + "'}";
    }
}
