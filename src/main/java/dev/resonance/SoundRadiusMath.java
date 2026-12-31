package dev.resonance;

/** Pure distance check used by the server-side positional sound broadcaster. */
public final class SoundRadiusMath {
    private SoundRadiusMath() {
    }

    public static boolean isWithinRadius(double dx, double dy, double dz, double radius) {
        if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(dz)
                || !Double.isFinite(radius) || radius < 0.0D) {
            return false;
        }
        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }
}
