package evbms.repository;

import evbms.model.FailureRecord;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for FailureRecord entities.
 */
public class InMemoryFailureRecordRepository implements Repository<FailureRecord, String> {
    private final Map<String, FailureRecord> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryFailureRecordRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryFailureRecordRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public FailureRecord save(FailureRecord entity) {
        store.put(entity.getRecordId(), entity);
        return entity;
    }

    @Override
    public Optional<FailureRecord> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<FailureRecord> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("FAIL");
    }
}
