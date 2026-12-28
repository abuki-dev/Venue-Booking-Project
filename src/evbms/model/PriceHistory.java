package evbms.model;

import evbms.util.Validator;
import java.time.LocalDateTime;

/**
 * Audit record of a venue's base daily price change.
 */
public class PriceHistory {
    private double oldPrice;
    private double newPrice;
    private LocalDateTime changedAt;
    private String changedBy;

    /**
     * Default no-arg constructor.
     */
    public PriceHistory() {
    }

    /**
     * Full constructor.
     *
     * @param oldPrice  previous price
     * @param newPrice  new price
     * @param changedAt timestamp of change
     * @param changedBy actor name
     */
    public PriceHistory(double oldPrice, double newPrice, LocalDateTime changedAt, String changedBy) {
        Validator.requirePositive(oldPrice, "Old price");
        Validator.requirePositive(newPrice, "New price");
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.changedAt = changedAt == null ? LocalDateTime.now() : changedAt;
        this.changedBy = Validator.requireNonBlank(changedBy, "Changed by");
    }

    public double getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(double oldPrice) {
        Validator.requirePositive(oldPrice, "Old price");
        this.oldPrice = oldPrice;
    }

    public double getNewPrice() {
        return newPrice;
    }

    public void setNewPrice(double newPrice) {
        Validator.requirePositive(newPrice, "New price");
        this.newPrice = newPrice;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = Validator.requireNonBlank(changedBy, "Changed by");
    }

    @Override
    public String toString() {
        return "PriceHistory{oldPrice=" + oldPrice + ", newPrice=" + newPrice
                + ", changedAt=" + changedAt + ", changedBy='" + changedBy + "'}";
    }
}
