package com.hcl.day33.repository;

import com.hcl.day33.entity.BookItemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookItemRepository extends JpaRepository<BookItemEntity, Long> {

    @Query(
            value = "SELECT b FROM BookItemEntity b JOIN FETCH b.author",
            countQuery = "SELECT COUNT(b) FROM BookItemEntity b"
    )
    Page<BookItemEntity> findAllWithAuthor(Pageable pageable);
}
