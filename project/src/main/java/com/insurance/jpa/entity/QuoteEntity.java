package com.insurance.jpa.entity;

import com.insurance.model.QuoteStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotes")
public class QuoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "quote_id")
    private Long id;

    @Column(name = "quote_code", nullable = false, unique = true, length = 30)
    private String quoteCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(name = "sum_insured", nullable = false, precision = 15, scale = 2)
    private BigDecimal sumInsured;

    @Column(name = "quoted_premium", nullable = false, precision = 15, scale = 2)
    private BigDecimal quotedPremium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QuoteStatus status = QuoteStatus.GENERATED;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "valid_until", nullable = false)
    private LocalDateTime validUntil;

    protected QuoteEntity() {}

    public QuoteEntity(String quoteCode, CustomerEntity customer, ProductEntity product,
                       BigDecimal sumInsured, BigDecimal quotedPremium, LocalDateTime validUntil) {
        this.quoteCode = quoteCode;
        this.customer = customer;
        this.product = product;
        this.sumInsured = sumInsured;
        this.quotedPremium = quotedPremium;
        this.validUntil = validUntil;
    }

    public Long getId() { return id; }
    public String getQuoteCode() { return quoteCode; }
    public CustomerEntity getCustomer() { return customer; }
    public ProductEntity getProduct() { return product; }
    public BigDecimal getSumInsured() { return sumInsured; }
    public BigDecimal getQuotedPremium() { return quotedPremium; }
    public QuoteStatus getStatus() { return status; }
    public void setStatus(QuoteStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getValidUntil() { return validUntil; }
}
