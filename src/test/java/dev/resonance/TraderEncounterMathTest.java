package dev.resonance;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TraderEncounterMathTest {
    private static final double CONE_THRESHOLD = 0.65D;

    @Test
    void directlyAheadIsInsideViewCone() {
        assertTrue(TraderEncounterMath.isWithinViewCone(0, 0, 1, 0, 0, 5, CONE_THRESHOLD));
    }

    @Test
    void behindPlayerIsOutsideViewCone() {
        assertFalse(TraderEncounterMath.isWithinViewCone(0, 0, 1, 0, 0, -5, CONE_THRESHOLD));
    }

    @Test
    void targetOutsideConeIsRejected() {
        assertFalse(TraderEncounterMath.isWithinViewCone(0, 0, 1, 1, 0, 0, CONE_THRESHOLD));
    }

    @Test
    void zeroLengthVectorsAreRejected() {
        assertFalse(TraderEncounterMath.isWithinViewCone(0, 0, 0, 0, 0, 5, CONE_THRESHOLD));
        assertFalse(TraderEncounterMath.isWithinViewCone(0, 0, 1, 0, 0, 0, CONE_THRESHOLD));
    }
}
