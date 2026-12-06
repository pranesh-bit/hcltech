package com.insurance.repository;

import com.insurance.model.BaseEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic repository contract demonstrating bounded type parameters and PECS wildcards (Day 09 & Day 12).
 *
 * @param <T> entity subtype extending {@link BaseEntity}
 */
public interface Repository<T extends BaseEntity> {

    T save(T entity);

    void saveAll(Collection<? extends T> entities);

    Optional<T> findById(String id);

    List<T> findAll();

    List<T> findMatching(Predicate<? super T> predicate);

    boolean existsById(String id);
}
