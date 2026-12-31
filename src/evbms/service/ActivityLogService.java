package evbms.service;

import evbms.model.ActivityLog;
import evbms.model.User;
import evbms.repository.InMemoryActivityLogRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Append-only audit logging service (NFR-M6, ADM-19, ADM-NFR-05).
 */
public class ActivityLogService {
    private final InMemoryActivityLogRepository logRepository;
    private final Clock clock;

    /**
     * Creates an ActivityLogService.
     *
     * @param logRepository activity log repository
     * @param clock         system clock
     */
    public ActivityLogService(InMemoryActivityLogRepository logRepository, Clock clock) {
        this.logRepository = logRepository;
        this.clock = clock;
    }

    /**
     * Records an immutable activity log entry.
     *
     * @param actor  acting user (may be null for system)
     * @param action action description
     * @return saved ActivityLog
     */
    public ActivityLog log(User actor, String action) {
        ActivityLog entry = new ActivityLog(
                logRepository.nextId(),
                action,
                actor,
                LocalDateTime.now(clock));
        return logRepository.save(entry);
    }

    /**
     * Returns all activity log entries in chronological order.
     *
     * @return unmodifiable list of logs
     */
    public List<ActivityLog> getAllLogs() {
        return logRepository.findAll();
    }
}
