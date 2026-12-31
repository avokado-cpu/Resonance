package dev.resonance;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Server/common gameplay configuration.
 *
 * Values are deliberately conservative until the corresponding systems are
 * implemented and validated against Forge 47.4.28.
 */
public final class ResonanceConfig {
    public static final ForgeConfigSpec SERVER_SPEC;

    public static final ForgeConfigSpec.IntValue PLAYER_TO_PLAYER_KNOCKBACK;
    public static final ForgeConfigSpec.IntValue NON_PLAYER_ATTACK_KNOCKBACK;
    public static final ForgeConfigSpec.IntValue EXPLOSION_KNOCKBACK;
    public static final ForgeConfigSpec.BooleanValue OVERRIDE_KNOCKBACK_RESISTANCE;

    public static final ForgeConfigSpec.BooleanValue TRADER_JUMPSCARE_ENABLED;
    public static final ForgeConfigSpec.IntValue TRADER_JUMPSCARE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue TRADER_ENCOUNTER_RANGE;
    public static final ForgeConfigSpec.IntValue TRADER_SOUND_RADIUS;
    public static final ForgeConfigSpec.BooleanValue LEASH_DISTANCE_ALARM_ENABLED;

    public static final ForgeConfigSpec.BooleanValue SERVER_FORCED_AUDIO;
    public static final ForgeConfigSpec.IntValue MAX_AUDIO_TRANSFER_MB;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("knockback");
        PLAYER_TO_PLAYER_KNOCKBACK = builder
                .comment("Custom knockback strength for player-versus-player hits.")
                .defineInRange("playerToPlayer", 255, 0, 4096);
        NON_PLAYER_ATTACK_KNOCKBACK = builder
                .comment("Custom knockback strength when a non-player living attacker hits a target.")
                .defineInRange("nonPlayerAttacker", 510, 0, 4096);
        EXPLOSION_KNOCKBACK = builder
                .comment("Custom knockback strength for explosion impacts.")
                .defineInRange("explosion", 1020, 0, 8192);
        OVERRIDE_KNOCKBACK_RESISTANCE = builder
                .comment("If false, preserve vanilla knockback resistance. Disabled by default.")
                .define("overrideResistance", false);
        builder.pop();

        builder.push("events");
        TRADER_JUMPSCARE_ENABLED = builder
                .comment("Server-side master switch for the trader encounter scare.")
                .define("traderJumpscareEnabled", false);
        TRADER_JUMPSCARE_COOLDOWN_SECONDS = builder
                .comment("Minimum per-player cooldown in seconds. Cooldown expiry alone never triggers a scare.")
                .defineInRange("traderJumpscareCooldownSeconds", 600, 600, 86400);
        TRADER_ENCOUNTER_RANGE = builder
                .comment("Maximum distance in blocks at which a newly encountered wandering trader can trigger the scare.")
                .defineInRange("traderEncounterRange", 12, 4, 64);
        TRADER_SOUND_RADIUS = builder
                .comment("Nearby-player broadcast radius in blocks for the trader scare sound.")
                .defineInRange("traderSoundRadius", 24, 4, 128);
        LEASH_DISTANCE_ALARM_ENABLED = builder
                .comment("Play the leash alarm only for a verified distance-caused leash snap.")
                .define("leashDistanceAlarmEnabled", true);
        builder.pop();

        builder.push("multiplayerAudio");
        SERVER_FORCED_AUDIO = builder
                .comment("When enabled, server-selected audio settings are enforced for connected mod clients.")
                .define("serverForcedAudio", false);
        MAX_AUDIO_TRANSFER_MB = builder
                .comment("Maximum accepted audio transfer size in megabytes.")
                .defineInRange("maxAudioTransferMb", 16, 1, 128);
        builder.pop();

        SERVER_SPEC = builder.build();
    }

    private ResonanceConfig() {
    }
}
