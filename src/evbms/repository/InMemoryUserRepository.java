package evbms.repository;

import evbms.model.User;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for User entities.
 */
public class InMemoryUserRepository implements Repository<User, String> {
    private final Map<String, User> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryUserRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryUserRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public User save(User entity) {
        store.put(entity.getUserId(), entity);
        return entity;
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Finds a user by email (case-insensitive).
     *
     * @param email email address
     * @return optional user
     */
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String normalized = email.trim().toLowerCase();
        for (User user : store.values()) {
            if (user.getEmail().equalsIgnoreCase(normalized)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("USR");
    }
}
