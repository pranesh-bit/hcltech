package com.insurance.model;

import java.util.Objects;

/**
 * Policy beneficiary/nominee entity (JFS-22 Core DB Entity).
 */
public class Nominee extends BaseEntity {

    private final String policyNumber;
    private final String fullName;
    private final String relationship;
    private final double sharePercentage;
    private final String phone;

    public Nominee(
            String nomineeId,
            String policyNumber,
            String fullName,
            String relationship,
            double sharePercentage,
            String phone
    ) {
        super(Objects.requireNonNull(nomineeId, "Nominee ID cannot be null").trim());
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Nominee full name cannot be blank");
        }
        if (relationship == null || relationship.isBlank()) {
            throw new IllegalArgumentException("Relationship cannot be blank");
        }
        if (sharePercentage <= 0.0 || sharePercentage > 100.0) {
            throw new IllegalArgumentException("Share percentage must be between 0 and 100");
        }
        this.policyNumber = Objects.requireNonNull(policyNumber, "Policy number cannot be null").trim();
        this.fullName = fullName.trim();
        this.relationship = relationship.trim();
        this.sharePercentage = sharePercentage;
        this.phone = Objects.requireNonNull(phone, "Phone cannot be null").trim();
    }

    public String getPolicyNumber() { return policyNumber; }
    public String getFullName() { return fullName; }
    public String getRelationship() { return relationship; }
    public double getSharePercentage() { return sharePercentage; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return String.format("Nominee[%s (%s) - %.1f%% on %s]", fullName, relationship, sharePercentage, policyNumber);
    }
}
