package dev.resonance;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SoundRadiusMathTest {
    @Test
    void includesPlayersExactlyOnRadiusBoundary() {
        assertTrue(SoundRadiusMath.isWithinRadius(24.0D, 0.0D, 0.0D, 24.0D));
    }

    @Test
    void excludesPlayersBeyondRadius() {
        assertFalse(SoundRadiusMath.isWithinRadius(24.001D, 0.0D, 0.0D, 24.0D));
    }

    @Test
    void measuresThreeDimensionalDistance() {
        assertTrue(SoundRadiusMath.isWithinRadius(0.0D, 0.0D, 24.0D, 24.0D));
        assertFalse(SoundRadiusMath.isWithinRadius(0.0D, 24.0D, 1.0D, 24.0D));
    }

    @Test
    void rejectsInvalidRadiusAndCoordinates() {
        assertFalse(SoundRadiusMath.isWithinRadius(0.0D, 0.0D, 0.0D, -1.0D));
        assertFalse(SoundRadiusMath.isWithinRadius(Double.NaN, 0.0D, 0.0D, 24.0D));
    }
}
