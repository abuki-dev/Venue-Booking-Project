package evbms.repository;

import evbms.model.VenueCategory;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for VenueCategory entities.
 */
public class InMemoryVenueCategoryRepository implements Repository<VenueCategory, String> {
    private final Map<String, VenueCategory> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryVenueCategoryRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryVenueCategoryRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public VenueCategory save(VenueCategory entity) {
        store.put(entity.getCategoryId(), entity);
        return entity;
    }

    @Override
    public Optional<VenueCategory> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<VenueCategory> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("CAT");
    }
}

