package com.hcl.assignment8.service;

import org.springframework.stereotype.Component;

/**
 * Pure domain component that validates student marks and assigns grade bands.
 *
 * <p>Band boundaries:
 * <ul>
 *     <li>75 - 100 : DISTINCTION</li>
 *     <li>50 - 74  : PASS</li>
 *     <li>0 - 49   : FAIL</li>
 * </ul>
 */
@Component
public class GradeCalculator {

    public static final int MIN_MARKS = 0;
    public static final int MAX_MARKS = 100;
    public static final int PASS_THRESHOLD = 50;
    public static final int DISTINCTION_THRESHOLD = 75;

    /**
     * Calculates the grade label for numeric marks between 0 and 100 inclusive.
     *
     * @param marks numeric score in range [0, 100]
     * @return DISTINCTION, PASS, or FAIL
     * @throws IllegalArgumentException if marks fall outside [0, 100]
     */
    public String calculateGrade(int marks) {
        if (marks < MIN_MARKS || marks > MAX_MARKS) {
            throw new IllegalArgumentException(
                    "Marks must be between " + MIN_MARKS + " and " + MAX_MARKS + ", got: " + marks
            );
        }
        if (marks >= DISTINCTION_THRESHOLD) {
            return "DISTINCTION";
        }
        if (marks >= PASS_THRESHOLD) {
            return "PASS";
        }
        return "FAIL";
    }

    /**
     * Returns true when marks meet or exceed the pass threshold (50).
     */
    public boolean isPassing(int marks) {
        if (marks < MIN_MARKS || marks > MAX_MARKS) {
            throw new IllegalArgumentException(
                    "Marks must be between " + MIN_MARKS + " and " + MAX_MARKS + ", got: " + marks
            );
        }
        return marks >= PASS_THRESHOLD;
    }
}
