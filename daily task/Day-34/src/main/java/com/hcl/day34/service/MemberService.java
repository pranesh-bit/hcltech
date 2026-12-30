package com.hcl.day34.service;

import com.hcl.day34.dto.MemberDtos.CreateMemberRequest;
import com.hcl.day34.dto.MemberDtos.MemberResponse;
import com.hcl.day34.entity.MemberEntity;
import com.hcl.day34.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public MemberResponse registerMember(CreateMemberRequest request) {
        String normalizedEmail = request.email().strip().toLowerCase();
        if (memberRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email: " + normalizedEmail);
        }
        MemberEntity saved = memberRepository.save(new MemberEntity(
                request.fullName().strip(),
                normalizedEmail,
                request.membershipTier().strip()
        ));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<MemberResponse> listMembers(Pageable pageable) {
        return memberRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public void deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found: " + id);
        }
        memberRepository.deleteById(id);
    }

    private MemberResponse toResponse(MemberEntity entity) {
        return new MemberResponse(entity.getId(), entity.getFullName(),
                entity.getEmail(), entity.getMembershipTier());
    }
}
