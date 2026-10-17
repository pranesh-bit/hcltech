package com.insurance.claims.repository;

import com.insurance.claims.model.BaseEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic repository contract demonstrating bounded type parameters and PECS wildcards.
 *
 * @param <T>  entity subtype extending {@link BaseEntity}
 * @param <ID> identifier type
 */
public interface Repository<T extends BaseEntity<ID>, ID> {

    T save(T entity);

    void saveAll(Collection<? extends T> entities);

    Optional<T> findById(ID id);

    List<T> findAll();

    List<T> findMatching(Predicate<? super T> predicate);

    boolean existsById(ID id);
}
