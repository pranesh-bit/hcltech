package com.hcl.day34.repository;

import com.hcl.day34.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<MemberEntity, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
