package com.insurance.claims.repository;

import com.insurance.claims.model.BaseEntity;

import java.util.*;
import java.util.function.Predicate;

/**
 * In-memory HashMap-backed repository providing O(1) average lookup by ID
 * and unmodifiable defensive snapshots for collection queries.
 */
public class InMemoryRepository<T extends BaseEntity<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> store = new LinkedHashMap<>();

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null");
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void saveAll(Collection<? extends T> entities) {
        Objects.requireNonNull(entities, "Entities collection cannot be null");
        for (T entity : entities) {
            save(entity);
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    @Override
    public List<T> findMatching(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        List<T> results = new ArrayList<>();
        for (T entity : store.values()) {
            if (predicate.test(entity)) {
                results.add(entity);
            }
        }
        return Collections.unmodifiableList(results);
    }

    @Override
    public boolean existsById(ID id) {
        return id != null && store.containsKey(id);
    }
}
