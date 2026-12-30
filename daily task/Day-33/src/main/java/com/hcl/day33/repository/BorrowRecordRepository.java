package com.hcl.day33.repository;

import com.hcl.day33.entity.BorrowRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecordEntity, Long> {
}
