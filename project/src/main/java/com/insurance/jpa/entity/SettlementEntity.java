package com.insurance.jpa.entity;

import com.insurance.model.SettlementStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlements")
public class SettlementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false, unique = true)
    private ClaimEntity claim;

    @Column(name = "amount_paid", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPaid;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate = LocalDateTime.now();

    @Column(name = "payment_reference", nullable = false, unique = true, length = 100)
    private String paymentReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SettlementStatus status = SettlementStatus.COMPLETED;

    protected SettlementEntity() {}

    public SettlementEntity(ClaimEntity claim, BigDecimal amountPaid, String paymentReference) {
        this.claim = claim;
        this.amountPaid = amountPaid;
        this.paymentReference = paymentReference;
    }

    public Long getId() { return id; }
    public ClaimEntity getClaim() { return claim; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public String getPaymentReference() { return paymentReference; }
    public SettlementStatus getStatus() { return status; }
}
