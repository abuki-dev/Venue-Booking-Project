package evbms.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Deterministic ID generator using an AtomicInteger per entity prefix.
 */
public final class IdGenerator {
    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    /**
     * Generates the next ID for the given prefix (e.g., "USR-1", "VEN-2").
     *
     * @param prefix entity prefix
     * @return generated ID
     */
    public String nextId(String prefix) {
        AtomicInteger counter = counters.computeIfAbsent(prefix, k -> new AtomicInteger(0));
        return prefix + "-" + counter.incrementAndGet();
    }

    /**
     * Resets all counters (useful for deterministic test runs).
     */
    public void reset() {
        counters.clear();
    }
}
