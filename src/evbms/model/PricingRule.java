package evbms.model;

import evbms.util.Validator;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Dynamic pricing rule for weekends, holidays, or special date ranges.
 */
public class PricingRule {
    private String ruleId;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Set<DayOfWeek> daysOfWeek = EnumSet.noneOf(DayOfWeek.class);
    private double pricePerDay;

    /**
     * Default no-arg constructor.
     */
    public PricingRule() {
    }

    /**
     * Full constructor.
     *
     * @param ruleId      unique rule ID
     * @param name        rule name
     * @param startDate   optional start date
     * @param endDate     optional end date
     * @param daysOfWeek  optional set of days of week
     * @param pricePerDay override price per day
     */
    public PricingRule(String ruleId, String name, LocalDate startDate, LocalDate endDate,
            Set<DayOfWeek> daysOfWeek, double pricePerDay) {
        setRuleId(ruleId);
        setName(name);
        this.startDate = startDate;
        this.endDate = endDate;
        if (startDate != null && endDate != null) {
            Validator.requireValidDateRange(startDate, endDate);
        }
        setDaysOfWeek(daysOfWeek);
        setPricePerDay(pricePerDay);
    }

    /**
     * Checks whether this rule applies to the given date.
     *
     * @param date target date
     * @return true if the rule applies
     */
    public boolean appliesTo(LocalDate date) {
        if (date == null) {
            return false;
        }
        boolean dateMatch = true;
        if (startDate != null && date.isBefore(startDate)) {
            dateMatch = false;
        }
        if (endDate != null && date.isAfter(endDate)) {
            dateMatch = false;
        }
        if (!dateMatch) {
            return false;
        }
        if (daysOfWeek != null && !daysOfWeek.isEmpty()) {
            return daysOfWeek.contains(date.getDayOfWeek());
        }
        return startDate != null || endDate != null;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = Validator.requireNonBlank(ruleId, "Rule ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireNonBlank(name, "Rule name");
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

    public Set<DayOfWeek> getDaysOfWeek() {
        return Collections.unmodifiableSet(daysOfWeek);
    }

    public void setDaysOfWeek(Set<DayOfWeek> daysOfWeek) {
        if (daysOfWeek == null || daysOfWeek.isEmpty()) {
            this.daysOfWeek = EnumSet.noneOf(DayOfWeek.class);
        } else {
            this.daysOfWeek = EnumSet.copyOf(daysOfWeek);
        }
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(double pricePerDay) {
        Validator.requirePositive(pricePerDay, "Rule price per day");
        this.pricePerDay = pricePerDay;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PricingRule)) {
            return false;
        }
        PricingRule that = (PricingRule) o;
        return Objects.equals(ruleId, that.ruleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ruleId);
    }

    @Override
    public String toString() {
        return "PricingRule{ruleId='" + ruleId + "', name='" + name + "', pricePerDay=" + pricePerDay + "}";
    }
}
