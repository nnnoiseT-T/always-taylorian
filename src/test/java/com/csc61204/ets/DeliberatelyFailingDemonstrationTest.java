package com.csc61204.ets;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Assignment rubric item: one deliberately failing test kept in the suite but disabled.
 * Enable this test locally to observe the expected failure message in Surefire output.
 */
class DeliberatelyFailingDemonstrationTest {

    @Test
    @Disabled("""
            Deliberately failing demonstration for CSC61204 rubric.
            Expected behaviour: this assertion fails because 1 != 2.
            Leave disabled in CI; enable manually to capture failing-test evidence for the report.
            """)
    void deliberatelyFailingDemonstration_expectedFailureForRubricEvidence() {
        assertEquals(2, 1, "Deliberate failure: documents how the test runner reports assertion errors.");
    }
}
