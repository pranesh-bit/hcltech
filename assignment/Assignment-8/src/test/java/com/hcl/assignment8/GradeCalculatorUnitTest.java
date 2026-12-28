package com.hcl.assignment8;

import com.hcl.assignment8.service.GradeCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GradeCalculator Unit & Boundary Parameterized Tests")
class GradeCalculatorUnitTest {

    private GradeCalculator gradeCalculator;

    @BeforeEach
    void setUp() {
        gradeCalculator = new GradeCalculator();
    }

    @ParameterizedTest(name = "marks={0} -> grade={1}, passing={2}")
    @CsvSource({
            "0,   FAIL,        false",
            "49,  FAIL,        false",
            "50,  PASS,        true",
            "74,  PASS,        true",
            "75,  DISTINCTION, true",
            "100, DISTINCTION, true"
    })
    @DisplayName("Should classify exact boundary marks 0, 49, 50, 74, 75, and 100 accurately")
    void shouldClassifyBoundaryMarks(int marks, String expectedGrade, boolean expectedPassing) {
        assertAll(
                () -> assertEquals(expectedGrade, gradeCalculator.calculateGrade(marks)),
                () -> assertEquals(expectedPassing, gradeCalculator.isPassing(marks))
        );
    }

    @ParameterizedTest(name = "outOfRangeMarks={0}")
    @ValueSource(ints = {-1, -50, 101, 200})
    @DisplayName("Should reject out-of-range marks below 0 or above 100")
    void shouldRejectInvalidMarks(int invalidMarks) {
        IllegalArgumentException gradeException = assertThrows(
                IllegalArgumentException.class,
                () -> gradeCalculator.calculateGrade(invalidMarks)
        );
        IllegalArgumentException passingException = assertThrows(
                IllegalArgumentException.class,
                () -> gradeCalculator.isPassing(invalidMarks)
        );

        assertTrue(gradeException.getMessage().contains("between 0 and 100"));
        assertTrue(passingException.getMessage().contains("between 0 and 100"));
    }

    @Test
    @DisplayName("Should return expected pass and distinction band thresholds")
    void shouldMatchDocumentedBandThresholds() {
        assertEquals(50, GradeCalculator.PASS_THRESHOLD);
        assertEquals(75, GradeCalculator.DISTINCTION_THRESHOLD);
    }
}
