package evbms.repository;

import evbms.model.Venue;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for Venue entities.
 */
public class InMemoryVenueRepository implements Repository<Venue, String> {
    private final Map<String, Venue> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryVenueRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryVenueRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Venue save(Venue entity) {
        store.put(entity.getVenueId(), entity);
        return entity;
    }

    @Override
    public Optional<Venue> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Venue> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("VEN");
    }
}
