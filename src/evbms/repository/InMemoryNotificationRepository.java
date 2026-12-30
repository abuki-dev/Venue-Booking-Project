package evbms.repository;

import evbms.model.Notification;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for Notification entities.
 */
public class InMemoryNotificationRepository implements Repository<Notification, String> {
    private final Map<String, Notification> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryNotificationRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryNotificationRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Notification save(Notification entity) {
        store.put(entity.getNotificationId(), entity);
        return entity;
    }

    @Override
    public Optional<Notification> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Notification> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("NTF");
    }
}
