package dev.resonance;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * World-persistent trader encounter cooldowns.
 *
 * Timestamps use wall-clock milliseconds so cooldowns continue to elapse while
 * the world/server is offline. The data is stored in the Overworld so it is
 * shared by players moving between dimensions.
 */
public final class TraderCooldownData extends SavedData {
    private static final String DATA_NAME = ResonanceMod.MOD_ID + "_trader_cooldowns";
    private static final String ENCOUNTERS_KEY = "lastEncounters";

    private final Map<UUID, Long> lastEncounterMillis = new HashMap<>();

    public static TraderCooldownData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                TraderCooldownData::load,
                TraderCooldownData::new,
                DATA_NAME
        );
    }

    public static TraderCooldownData load(CompoundTag root) {
        TraderCooldownData data = new TraderCooldownData();
        CompoundTag encounters = root.getCompound(ENCOUNTERS_KEY);

        for (String rawUuid : encounters.getAllKeys()) {
            try {
                data.lastEncounterMillis.put(
                        UUID.fromString(rawUuid),
                        encounters.getLong(rawUuid)
                );
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed entries instead of preventing the world from loading.
            }
        }

        return data;
    }

    public boolean isOnCooldown(UUID playerId, long nowMillis, long cooldownMillis) {
        Long lastEncounter = lastEncounterMillis.get(playerId);
        if (lastEncounter == null) {
            return false;
        }

        // A backwards system-clock adjustment must not immediately bypass a cooldown.
        long elapsed = nowMillis - lastEncounter;
        return elapsed < cooldownMillis;
    }

    /**
     * Atomically checks and starts a player's cooldown on the server thread.
     *
     * @return true when a new encounter may proceed; false when the player is
     *         still on cooldown.
     */
    public boolean tryStartCooldown(UUID playerId, long nowMillis, long cooldownMillis) {
        if (isOnCooldown(playerId, nowMillis, cooldownMillis)) {
            return false;
        }

        recordEncounter(playerId, nowMillis);
        return true;
    }

    public void recordEncounter(UUID playerId, long nowMillis) {
        lastEncounterMillis.put(playerId, nowMillis);
        setDirty();
    }

    public boolean reset(UUID playerId) {
        boolean removed = lastEncounterMillis.remove(playerId) != null;
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public int resetAll() {
        int removed = lastEncounterMillis.size();
        if (removed > 0) {
            lastEncounterMillis.clear();
            setDirty();
        }
        return removed;
    }

    @Override
    public CompoundTag save(CompoundTag root) {
        CompoundTag encounters = new CompoundTag();
        lastEncounterMillis.forEach((uuid, timestamp) ->
                encounters.putLong(uuid.toString(), timestamp)
        );
        root.put(ENCOUNTERS_KEY, encounters);
        return root;
    }
}
