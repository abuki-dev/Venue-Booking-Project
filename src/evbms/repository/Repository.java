package evbms.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface for EVBMS aggregates.
 *
 * @param <T>  entity type
 * @param <ID> identifier type
 */
public interface Repository<T, ID> {
    /**
     * Saves or updates an entity.
     *
     * @param entity entity to save
     * @return saved entity
     */
    T save(T entity);

    /**
     * Finds an entity by its ID.
     *
     * @param id entity ID
     * @return optional entity
     */
    Optional<T> findById(ID id);

    /**
     * Returns all stored entities.
     *
     * @return list of entities
     */
    List<T> findAll();

    /**
     * Deletes an entity by its ID.
     *
     * @param id entity ID
     */
    void delete(ID id);

    /**
     * Generates the next unique ID for this aggregate.
     *
     * @return next ID
     */
    ID nextId();
}
