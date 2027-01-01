package evbms.repository;

import evbms.model.Payment;
import evbms.util.IdGenerator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for Payment entities.
 */
public class InMemoryPaymentRepository implements Repository<Payment, String> {
    private final Map<String, Payment> store = new LinkedHashMap<>();
    private final IdGenerator idGenerator;

    /**
     * Creates a new InMemoryPaymentRepository.
     *
     * @param idGenerator ID generator
     */
    public InMemoryPaymentRepository(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Payment save(Payment entity) {
        store.put(entity.getPaymentId(), entity);
        return entity;
    }

    @Override
    public Optional<Payment> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Finds a payment by its external transaction ID.
     *
     * @param transactionId transaction ID
     * @return optional payment
     */
    public Optional<Payment> findByTransactionId(String transactionId) {
        if (transactionId == null) {
            return Optional.empty();
        }
        String normalized = transactionId.trim();
        for (Payment p : store.values()) {
            if (p.getTransactionId().equalsIgnoreCase(normalized)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Payment> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public String nextId() {
        return idGenerator.nextId("PAY");
    }
}
