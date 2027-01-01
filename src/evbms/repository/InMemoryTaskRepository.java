package evbms.repository;

import evbms.model.Task;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for Task entities.
 */
public class InMemoryTaskRepository implements Repository<Task, String> {
    private final Map<String, Task> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryTaskRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryTaskRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Task save(Task entity) {
        store.put(entity.getTaskId(), entity);
        return entity;
    }

    @Override
    public Optional<Task> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("TSK");
    }
}
