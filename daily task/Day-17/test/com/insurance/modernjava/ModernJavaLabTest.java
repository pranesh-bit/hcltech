package com.insurance.modernjava;

import com.insurance.modernjava.insurance.ClaimWorkflowState;
import com.insurance.modernjava.insurance.InsuranceModernApiService;
import com.insurance.modernjava.insurance.PolicySummaryRecord;
import com.insurance.modernjava.shape.Circle;
import com.insurance.modernjava.shape.Rectangle;
import com.insurance.modernjava.shape.ShapeAndInvoiceLab;
import com.insurance.modernjava.shape.Triangle;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ModernJavaLabTest {

    @Test
    void calculatesAreasUsingExhaustivePatternMatchingSwitch() {
        assertEquals(Math.PI * 4.0, ShapeAndInvoiceLab.calculateArea(new Circle(2.0)), 0.0001);
        assertEquals(24.0, ShapeAndInvoiceLab.calculateArea(new Rectangle(4.0, 6.0)), 0.0001);
        assertEquals(12.0, ShapeAndInvoiceLab.calculateArea(new Triangle(3.0, 8.0)), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> new Circle(-1.0));
    }

    @Test
    void enforcesImmutabilityOnFactoryCollections() {
        List<String> list = List.of("HEALTH", "MOTOR");
        Set<String> set = Set.of("ACTIVE", "EXPIRED");
        Map<String, Integer> map = Map.of("HEALTH", 1);

        assertThrows(UnsupportedOperationException.class, () -> list.add("LIFE"));
        assertThrows(UnsupportedOperationException.class, () -> set.remove("ACTIVE"));
        assertThrows(UnsupportedOperationException.class, () -> map.put("MOTOR", 2));
    }

    @Test
    void cleansInputWithStripIsBlankAndLines() {
        String messy = "  \n  Pranesh \n\t\n  Raj  ";
        List<String> cleaned = messy.lines().map(String::strip).filter(s -> !s.isBlank()).toList();
        assertEquals(List.of("Pranesh", "Raj"), cleaned);
        assertTrue(" \t\n ".isBlank());
    }

    @Test
    void validatesInsuranceDtoRecordAndSealedClaimStatus() {
        var policy = new PolicySummaryRecord(
                " POL-HLT-1001 ", " Pranesh Raj ", "health",
                new BigDecimal("500000"), new BigDecimal("12500"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1)
        );
        assertEquals("POL-HLT-1001", policy.policyNumber());
        assertEquals("HEALTH", policy.productCategory());

        var approved = new ClaimWorkflowState.Approved("CLM-1", new BigDecimal("50000"), "Priya");
        var rejected = new ClaimWorkflowState.Rejected("CLM-2", "Pre-existing exclusion");

        assertTrue(InsuranceModernApiService.canProceedToSettlement(approved));
        assertFalse(InsuranceModernApiService.canProceedToSettlement(rejected));

        String email = InsuranceModernApiService.buildClaimNotificationEmail(policy, approved);
        assertTrue(email.contains("POL-HLT-1001"));
        assertTrue(email.contains("APPROVED"));
    }
}
