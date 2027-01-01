package evbms.model;

import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable audit log entry for system actions (ADM-NFR-05).
 */
public final class ActivityLog {
    private final String logId;
    private final String action;
    private final User actor;
    private final LocalDateTime createdAt;

    /**
     * Creates an immutable activity log entry.
     *
     * @param logId     unique log ID
     * @param action    action description
     * @param actor     acting user
     * @param createdAt timestamp
     */
    public ActivityLog(String logId, String action, User actor, LocalDateTime createdAt) {
        this.logId = Validator.requireNonBlank(logId, "Log ID");
        this.action = Validator.requireNonBlank(action, "Action");
        this.actor = actor;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public String getLogId() {
        return logId;
    }

    public String getAction() {
        return action;
    }

    public User getActor() {
        return actor;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ActivityLog)) {
            return false;
        }
        ActivityLog that = (ActivityLog) o;
        return Objects.equals(logId, that.logId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(logId);
    }

    @Override
    public String toString() {
        String actorName = actor != null ? actor.getEmail() : "SYSTEM";
        return "[" + createdAt + "] " + actorName + ": " + action;
    }
}
