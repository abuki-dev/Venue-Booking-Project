package evbms.repository;

import evbms.model.Booking;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for Booking entities.
 */
public class InMemoryBookingRepository implements Repository<Booking, String> {
    private final Map<String, Booking> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryBookingRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryBookingRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Booking save(Booking entity) {
        store.put(entity.getBookingId(), entity);
        return entity;
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("BKG");
    }
}
