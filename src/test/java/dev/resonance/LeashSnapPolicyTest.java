package dev.resonance;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LeashSnapPolicyTest {
    @Test
    void requiresFeatureEnabledAndPlayerAsHolder() {
        assertTrue(LeashSnapPolicy.shouldPlayAlarm(true, true, 10.01F));
        assertFalse(LeashSnapPolicy.shouldPlayAlarm(false, true, 12.0F));
        assertFalse(LeashSnapPolicy.shouldPlayAlarm(true, false, 12.0F));
    }

    @Test
    void matchesVanillaStrictlyGreaterThanTenBlockThreshold() {
        assertFalse(LeashSnapPolicy.shouldPlayAlarm(true, true, 10.0F));
        assertFalse(LeashSnapPolicy.shouldPlayAlarm(true, true, 9.99F));
        assertTrue(LeashSnapPolicy.shouldPlayAlarm(true, true, 10.01F));
    }

    @Test
    void rejectsInvalidDistances() {
        assertFalse(LeashSnapPolicy.shouldPlayAlarm(true, true, Float.NaN));
        assertFalse(LeashSnapPolicy.shouldPlayAlarm(true, true, Float.POSITIVE_INFINITY));
    }
}
