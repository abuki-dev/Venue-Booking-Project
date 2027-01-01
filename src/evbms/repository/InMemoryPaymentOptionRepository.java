package evbms.repository;

import evbms.model.PaymentMethod;
import evbms.model.PaymentOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for PaymentOption configuration.
 */
public class InMemoryPaymentOptionRepository implements Repository<PaymentOption, PaymentMethod> {
    private final Map<PaymentMethod, PaymentOption> store = new EnumMap<>(PaymentMethod.class);

    @Override
    public PaymentOption save(PaymentOption entity) {
        store.put(entity.getMethod(), entity);
        return entity;
    }

    @Override
    public Optional<PaymentOption> findById(PaymentMethod id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<PaymentOption> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(PaymentMethod id) {
        store.remove(id);
    }

    @Override
    public PaymentMethod nextId() {
        return PaymentMethod.TELEBIRR;
    }
}
