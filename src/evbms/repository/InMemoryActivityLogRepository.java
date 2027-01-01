package evbms.repository;

import evbms.model.ActivityLog;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Append-only in-memory repository for ActivityLog entries (ADM-NFR-05).
 */
public class InMemoryActivityLogRepository implements Repository<ActivityLog, String> {
    private final List<ActivityLog> logs = new ArrayList<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryActivityLogRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryActivityLogRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public ActivityLog save(ActivityLog entity) {
        for (ActivityLog existing : logs) {
            if (existing.getLogId().equals(entity.getLogId())) {
                throw new UnsupportedOperationException("ActivityLog entries are immutable and cannot be updated.");
            }
        }
        logs.add(entity);
        return entity;
    }

    @Override
    public Optional<ActivityLog> findById(String id) {
        for (ActivityLog log : logs) {
            if (log.getLogId().equals(id)) {
                return Optional.of(log);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<ActivityLog> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(logs));
    }

    @Override
    public void delete(String id) {
        throw new UnsupportedOperationException("ActivityLog entries cannot be deleted.");
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("LOG");
    }
}
