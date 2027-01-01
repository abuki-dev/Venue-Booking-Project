package evbms.repository;

import evbms.model.Refund;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for Refund entities.
 */
public class InMemoryRefundRepository implements Repository<Refund, String> {
    private final Map<String, Refund> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryRefundRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryRefundRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Refund save(Refund entity) {
        store.put(entity.getRefundId(), entity);
        return entity;
    }

    @Override
    public Optional<Refund> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Refund> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("RFD");
    }
}
