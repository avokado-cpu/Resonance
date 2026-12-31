package dev.resonance;

/**
 * Pure policy for the player-held leash distance alarm.
 *
 * The mixin invokes this immediately before vanilla's distance-based
 * dropLeash call sites; it never infers the cause from a generic leash state
 * transition.
 */
public final class LeashSnapPolicy {
    private static final float VANILLA_DISTANCE_BREAK = 10.0F;

    private LeashSnapPolicy() {
    }

    public static boolean shouldPlayAlarm(boolean enabled, boolean playerIsHolder, float distance) {
        return enabled && playerIsHolder && Float.isFinite(distance)
                && distance > VANILLA_DISTANCE_BREAK;
    }
}
