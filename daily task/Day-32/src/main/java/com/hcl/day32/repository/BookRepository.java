package com.hcl.day32.repository;

import com.hcl.day32.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    List<BookEntity> findByAuthorContainingIgnoreCase(String author);

    boolean existsByIsbn(String isbn);

    @Query("""
            SELECT b FROM BookEntity b
            WHERE b.available = true AND b.price <= :maxPrice
            ORDER BY b.price ASC
            """)
    List<BookEntity> findAffordableAvailableBooks(@Param("maxPrice") BigDecimal maxPrice);
}
