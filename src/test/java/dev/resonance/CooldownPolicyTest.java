package dev.resonance;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CooldownPolicyTest {
    @Test
    void noPreviousEncounterIsNotOnCooldown() {
        assertFalse(CooldownPolicy.isOnCooldown(null, 10_000L, 600_000L));
    }

    @Test
    void encounterInsideWindowIsOnCooldown() {
        assertTrue(CooldownPolicy.isOnCooldown(1_000L, 300_000L, 600_000L));
    }

    @Test
    void exactExpiryIsNoLongerOnCooldown() {
        assertFalse(CooldownPolicy.isOnCooldown(1_000L, 601_000L, 600_000L));
    }

    @Test
    void backwardsClockDoesNotBypassCooldown() {
        assertTrue(CooldownPolicy.isOnCooldown(50_000L, 40_000L, 600_000L));
    }

    @Test
    void zeroCooldownExpiresImmediately() {
        assertFalse(CooldownPolicy.isOnCooldown(1_000L, 1_000L, 0L));
    }
}
