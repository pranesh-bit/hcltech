package com.insurance.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a scheduled premium installment for an issued policy (FR4).
 */
public class PremiumInstallment extends BaseEntity {

    private final String policyNumber;
    private final int installmentNumber;
    private final LocalDate dueDate;
    private final double amount;
    private InstallmentStatus status;
    private String paymentReference;
    private LocalDateTime paidAt;

    public PremiumInstallment(
            String id,
            String policyNumber,
            int installmentNumber,
            LocalDate dueDate,
            double amount
    ) {
        super(Objects.requireNonNull(id, "Installment ID cannot be null").trim());
        if (installmentNumber <= 0) {
            throw new IllegalArgumentException("Installment number must be positive");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Installment amount must be positive");
        }
        this.policyNumber = Objects.requireNonNull(policyNumber, "Policy number cannot be null").trim();
        this.installmentNumber = installmentNumber;
        this.dueDate = Objects.requireNonNull(dueDate, "Due date cannot be null");
        this.amount = amount;
        this.status = InstallmentStatus.PENDING;
    }

    public String getPolicyNumber() { return policyNumber; }
    public int getInstallmentNumber() { return installmentNumber; }
    public LocalDate getDueDate() { return dueDate; }
    public double getAmount() { return amount; }
    public InstallmentStatus getStatus() { return status; }
    public String getPaymentReference() { return paymentReference; }
    public LocalDateTime getPaidAt() { return paidAt; }

    public void markPaid(String paymentReference) {
        if (this.status == InstallmentStatus.PAID) {
            throw new IllegalStateException("Installment #" + installmentNumber + " is already paid");
        }
        if (paymentReference == null || paymentReference.isBlank()) {
            throw new IllegalArgumentException("Payment reference cannot be blank");
        }
        this.paymentReference = paymentReference.trim();
        this.status = InstallmentStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public void markOverdueIfPastDue(LocalDate asOfDate) {
        if (this.status == InstallmentStatus.PENDING && asOfDate.isAfter(dueDate)) {
            this.status = InstallmentStatus.OVERDUE;
        }
    }

    @Override
    public String toString() {
        return String.format("Installment #%d [%s | Due=%s | INR %.2f | Status=%s]",
                installmentNumber, policyNumber, dueDate, amount, status);
    }
}
