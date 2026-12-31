package dev.resonance;

/**
 * Geometry helpers for trader visibility checks. Kept independent of
 * Minecraft classes so the boundary conditions can be unit-tested.
 */
public final class TraderEncounterMath {
    private TraderEncounterMath() {
    }

    public static boolean isWithinViewCone(
            double lookX, double lookY, double lookZ,
            double targetX, double targetY, double targetZ,
            double minimumDot
    ) {
        double lookLengthSquared = lookX * lookX + lookY * lookY + lookZ * lookZ;
        double targetLengthSquared = targetX * targetX + targetY * targetY + targetZ * targetZ;

        if (lookLengthSquared < 1.0E-12D || targetLengthSquared < 1.0E-12D) {
            return false;
        }

        double dot = lookX * targetX + lookY * targetY + lookZ * targetZ;
        double normalizedDot = dot / Math.sqrt(lookLengthSquared * targetLengthSquared);
        return normalizedDot >= minimumDot;
    }
}
