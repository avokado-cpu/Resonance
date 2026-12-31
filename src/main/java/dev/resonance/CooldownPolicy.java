package dev.resonance;

/**
 * Pure cooldown timing rules, separated from Minecraft persistence for testing.
 */
public final class CooldownPolicy {
    private CooldownPolicy() {
    }

    /**
     * Returns whether the saved encounter is still inside the cooldown window.
     * If the system clock moved backwards, the cooldown remains active rather
     * than being bypassed.
     */
    public static boolean isOnCooldown(Long lastEncounterMillis, long nowMillis, long cooldownMillis) {
        if (lastEncounterMillis == null) {
            return false;
        }
        if (nowMillis < lastEncounterMillis) {
            return true;
        }
        return nowMillis - lastEncounterMillis < Math.max(0L, cooldownMillis);
    }
}
