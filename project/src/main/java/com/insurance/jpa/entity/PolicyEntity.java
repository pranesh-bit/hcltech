package com.insurance.jpa.entity;

import com.insurance.model.PolicyStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "policies")
public class PolicyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long id;

    @Column(name = "policy_number", nullable = false, unique = true, length = 50)
    private String policyNumber;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quote_id", nullable = false, unique = true)
    private QuoteEntity quote;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(name = "sum_insured", nullable = false, precision = 15, scale = 2)
    private BigDecimal sumInsured;

    @Column(name = "remaining_coverage", nullable = false, precision = 15, scale = 2)
    private BigDecimal remainingCoverage;

    @Column(name = "premium_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal premiumAmount;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PolicyStatus status = PolicyStatus.ACTIVE;

    @Version
    private Long version;

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PremiumInstallmentEntity> installments = new ArrayList<>();

    @OneToMany(mappedBy = "policy", fetch = FetchType.LAZY)
    private List<ClaimEntity> claims = new ArrayList<>();

    protected PolicyEntity() {}

    public PolicyEntity(String policyNumber, QuoteEntity quote, CustomerEntity customer, ProductEntity product,
                        BigDecimal sumInsured, BigDecimal premiumAmount, LocalDate startDate, LocalDate endDate) {
        this.policyNumber = policyNumber;
        this.quote = quote;
        this.customer = customer;
        this.product = product;
        this.sumInsured = sumInsured;
        this.remainingCoverage = sumInsured;
        this.premiumAmount = premiumAmount;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public boolean isActiveOn(LocalDate incidentDate) {
        return status == PolicyStatus.ACTIVE
                && incidentDate != null
                && !incidentDate.isBefore(startDate)
                && !incidentDate.isAfter(endDate);
    }

    public Long getId() { return id; }
    public String getPolicyNumber() { return policyNumber; }
    public QuoteEntity getQuote() { return quote; }
    public CustomerEntity getCustomer() { return customer; }
    public ProductEntity getProduct() { return product; }
    public BigDecimal getSumInsured() { return sumInsured; }
    public BigDecimal getRemainingCoverage() { return remainingCoverage; }
    public void setRemainingCoverage(BigDecimal remainingCoverage) { this.remainingCoverage = remainingCoverage; }
    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public PolicyStatus getStatus() { return status; }
    public void setStatus(PolicyStatus status) { this.status = status; }
    public Long getVersion() { return version; }
    public List<PremiumInstallmentEntity> getInstallments() { return installments; }
    public List<ClaimEntity> getClaims() { return claims; }
}
