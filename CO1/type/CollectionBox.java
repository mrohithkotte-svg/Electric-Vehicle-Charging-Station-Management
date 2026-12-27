package CO1.type;

import CO1.conditions.Invariants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generic bounded container demonstrating type bounds, defensive copying,
 * and erasure-safe runtime usage without leaking mutable backing collections.
 *
 * CO1 Notes on Generics and Erasure:
 *   - Type parameter T is erased to Comparable at runtime, so we never rely on
 *     new T[n] or instanceof List<Money> checks.
 *   - Workload choice: ArrayList wrapped by List.copyOf favors fast indexed reads
 *     and safe immutable sharing across threads.
 *   - PECS (Producer Extends, Consumer Super): typed producer helpers copy items
 *     out without mutating caller lists; consumer helpers accept target sinks.
 */
public final class CollectionBox<T extends Comparable<T>> {

    private final List<T> items;

    public CollectionBox(List<T> source) {
        Invariants.requireNonNull(source, "source list");
        List<T> copy = new ArrayList<>();
        for (T element : source) {
            copy.add(Invariants.requireNonNull(element, "collection element"));
        }
        this.items = Collections.unmodifiableList(copy);
    }

    public List<T> items() {
        return items;
    }

    public int size() {
        return items.size();
    }

    public T maxOrNull() {
        if (items.isEmpty()) {
            return null;
        }
        T best = items.get(0);
        for (int i = 1; i < items.size(); i++) {
            T candidate = items.get(i);
            if (candidate.compareTo(best) > 0) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Copies elements from source into destination (safe invariant generic copy).
     */
    public static <E> void copyAll(List<E> source, List<E> destination) {
        Invariants.requireNonNull(source, "source");
        Invariants.requireNonNull(destination, "destination");
        for (E item : source) {
            destination.add(item);
        }
    }
}
