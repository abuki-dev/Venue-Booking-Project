package evbms.repository;

import evbms.model.VenueIssue;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for VenueIssue entities.
 */
public class InMemoryVenueIssueRepository implements Repository<VenueIssue, String> {
    private final Map<String, VenueIssue> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryVenueIssueRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryVenueIssueRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public VenueIssue save(VenueIssue entity) {
        store.put(entity.getIssueId(), entity);
        return entity;
    }

    @Override
    public Optional<VenueIssue> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<VenueIssue> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("ISS");
    }
}
