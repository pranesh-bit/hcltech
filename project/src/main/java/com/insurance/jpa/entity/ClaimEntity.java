package com.insurance.jpa.entity;

import com.insurance.model.ClaimPriority;
import com.insurance.model.ClaimStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "claims")
public class ClaimEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long id;

    @Column(name = "claim_number", nullable = false, unique = true, length = 50)
    private String claimNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private PolicyEntity policy;

    @Column(name = "claim_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal claimAmount;

    @Column(name = "approved_amount", precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimPriority priority = ClaimPriority.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ClaimStatus status = ClaimStatus.SUBMITTED;

    @Column(name = "decision_reason", length = 500)
    private String decisionReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "claim", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ClaimDocumentEntity> documents = new ArrayList<>();

    @OneToOne(mappedBy = "claim", fetch = FetchType.LAZY)
    private SettlementEntity settlement;

    protected ClaimEntity() {}

    public ClaimEntity(String claimNumber, PolicyEntity policy, BigDecimal claimAmount,
                       String description, LocalDate incidentDate, ClaimPriority priority) {
        this.claimNumber = claimNumber;
        this.policy = policy;
        this.claimAmount = claimAmount;
        this.description = description;
        this.incidentDate = incidentDate;
        this.priority = priority;
    }

    public Long getId() { return id; }
    public String getClaimNumber() { return claimNumber; }
    public PolicyEntity getPolicy() { return policy; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(BigDecimal approvedAmount) { this.approvedAmount = approvedAmount; }
    public String getDescription() { return description; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public ClaimPriority getPriority() { return priority; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<ClaimDocumentEntity> getDocuments() { return documents; }
    public SettlementEntity getSettlement() { return settlement; }
}
