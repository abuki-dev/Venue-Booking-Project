package evbms.model;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Generates booking, income, and staff performance reports.
 * Income calculations count CONFIRMED bookings only.
 */
public class Report {
    /**
     * Calculates total income from CONFIRMED bookings.
     *
     * @param bookings list of bookings
     * @return total income
     */
    public double totalIncome(List<Booking> bookings) {
        double sum = 0.0;
        if (bookings == null) {
            return sum;
        }
        for (Booking b : bookings) {
            if (b != null && b.getStatus() == BookingStatus.CONFIRMED) {
                sum += b.getTotalAmount();
            }
        }
        return sum;
    }

    /**
     * Counts bookings within an optional [from, to] date range.
     *
     * @param bookings list of bookings
     * @param from     optional start date
     * @param to       optional end date
     * @return booking count
     */
    public long totalBookings(List<Booking> bookings, LocalDate from, LocalDate to) {
        if (bookings == null) {
            return 0;
        }
        long count = 0;
        for (Booking b : bookings) {
            if (b != null && inDateRange(b, from, to)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts bookings grouped by BookingStatus within an optional [from, to] date range.
     *
     * @param bookings list of bookings
     * @param from     optional start date
     * @param to       optional end date
     * @return map of status to count
     */
    public Map<BookingStatus, Long> bookingsByStatus(List<Booking> bookings, LocalDate from, LocalDate to) {
        Map<BookingStatus, Long> map = new EnumMap<>(BookingStatus.class);
        if (bookings == null) {
            return map;
        }
        for (Booking b : bookings) {
            if (b != null && inDateRange(b, from, to)) {
                map.merge(b.getStatus(), 1L, Long::sum);
            }
        }
        return map;
    }

    /**
     * Groups CONFIRMED booking income by DAILY, WEEKLY, or MONTHLY period.
     *
     * @param bookings list of bookings
     * @param period   grouping period
     * @return map of period label to income
     */
    public Map<String, Double> incomeByPeriod(List<Booking> bookings, ReportPeriod period) {
        Map<String, Double> map = new LinkedHashMap<>();
        if (bookings == null || period == null) {
            return map;
        }
        for (Booking b : bookings) {
            if (b == null || b.getStatus() != BookingStatus.CONFIRMED || b.getStartDate() == null) {
                continue;
            }
            LocalDate d = b.getStartDate();
            String key;
            switch (period) {
                case DAILY:
                    key = d.toString();
                    break;
                case WEEKLY:
                    int week = d.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
                    key = d.getYear() + "-W" + String.format("%02d", week);
                    break;
                case MONTHLY:
                    key = d.getYear() + "-" + String.format("%02d", d.getMonthValue());
                    break;
                default:
                    key = d.toString();
            }
            map.merge(key, b.getTotalAmount(), Double::sum);
        }
        return map;
    }

    /**
     * Calculates CONFIRMED booking income per venue name.
     *
     * @param bookings list of bookings
     * @return map of venue name to income
     */
    public Map<String, Double> incomePerVenue(List<Booking> bookings) {
        Map<String, Double> map = new LinkedHashMap<>();
        if (bookings == null) {
            return map;
        }
        for (Booking b : bookings) {
            if (b != null && b.getStatus() == BookingStatus.CONFIRMED && b.getVenue() != null) {
                map.merge(b.getVenue().getName(), b.getTotalAmount(), Double::sum);
            }
        }
        return map;
    }

    /**
     * Summarizes completed, overdue, and pending task counts for a staff member.
     *
     * @param staff staff member
     * @param tasks list of tasks
     * @return map with keys "completed", "overdue", "pending"
     */
    public Map<String, Long> staffTaskPerformance(Staff staff, List<Task> tasks) {
        Map<String, Long> result = new LinkedHashMap<>();
        long completed = 0;
        long overdue = 0;
        long pending = 0;
        LocalDate today = LocalDate.now();
        if (tasks != null && staff != null) {
            for (Task t : tasks) {
                if (t != null && t.getAssignedStaff() != null
                        && staff.getUserId().equals(t.getAssignedStaff().getUserId())) {
                    if (t.getStatus() == TaskStatus.COMPLETED) {
                        completed++;
                    } else {
                        pending++;
                        if (t.isOverdue(today)) {
                            overdue++;
                        }
                    }
                }
            }
        }
        result.put("completed", completed);
        result.put("overdue", overdue);
        result.put("pending", pending);
        return result;
    }

    private boolean inDateRange(Booking b, LocalDate from, LocalDate to) {
        if (b.getStartDate() == null) {
            return false;
        }
        if (from != null && b.getStartDate().isBefore(from)) {
            return false;
        }
        if (to != null && b.getStartDate().isAfter(to)) {
            return false;
        }
        return true;
    }
}
