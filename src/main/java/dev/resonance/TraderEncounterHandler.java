package dev.resonance;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.LogicalSide;

/**
 * Detects a genuinely new, visible encounter with a vanilla wandering trader.
 *
 * Detection and cooldown are server-authoritative. No overlay, screen effect,
 * or extra animation is created: the trader itself is the scare.
 */
@Mod.EventBusSubscriber(modid = ResonanceMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TraderEncounterHandler {
    private static final double VIEW_CONE_DOT_THRESHOLD = 0.65D;
    private static final float SOUND_VOLUME = 1.0F;
    private static final float SOUND_PITCH = 1.0F;

    /**
     * Traders currently visible to each player. A trader must leave the
     * qualifying view/range/line-of-sight set before it can count as a new
     * encounter for that player again.
     */
    private static final Map<UUID, Set<UUID>> PREVIOUSLY_VISIBLE = new HashMap<>();

    private TraderEncounterHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel level = player.serverLevel();
        int encounterRange = ResonanceConfig.TRADER_ENCOUNTER_RANGE.get();
        double rangeSquared = (double) encounterRange * encounterRange;
        Vec3 eyePosition = player.getEyePosition();
        Vec3 lookDirection = player.getLookAngle();

        Set<UUID> currentlyVisible = new HashSet<>();
        AABB searchBounds = player.getBoundingBox().inflate(encounterRange);

        for (WanderingTrader trader : level.getEntitiesOfClass(
                WanderingTrader.class,
                searchBounds,
                candidate -> candidate.isAlive() && !candidate.isInvisible()
        )) {
            Vec3 toTrader = trader.getEyePosition().subtract(eyePosition);
            if (toTrader.lengthSqr() > rangeSquared || toTrader.lengthSqr() < 1.0E-8D) {
                continue;
            }

            if (!TraderEncounterMath.isWithinViewCone(
                    lookDirection.x, lookDirection.y, lookDirection.z,
                    toTrader.x, toTrader.y, toTrader.z,
                    VIEW_CONE_DOT_THRESHOLD
            )) {
                continue;
            }

            if (!player.hasLineOfSight(trader)) {
                continue;
            }

            UUID traderId = trader.getUUID();
            currentlyVisible.add(traderId);

            Set<UUID> previouslyVisible = PREVIOUSLY_VISIBLE.get(player.getUUID());
            boolean isNewEncounter = previouslyVisible == null || !previouslyVisible.contains(traderId);

            if (isNewEncounter && ResonanceConfig.TRADER_JUMPSCARE_ENABLED.get()) {
                long nowMillis = System.currentTimeMillis();
                long cooldownMillis = ResonanceConfig.TRADER_JUMPSCARE_COOLDOWN_SECONDS.get() * 1000L;

                if (TraderCooldownData.get(player.getServer()).tryStartCooldown(
                        player.getUUID(), nowMillis, cooldownMillis
                )) {
                    broadcastTraderSound(level, trader);
                }
            }
        }

        PREVIOUSLY_VISIBLE.put(player.getUUID(), currentlyVisible);
    }

    /**
     * Sends one positional sound packet to each player inside the configured
     * radius. Sound loudness stays at 1.0 rather than being coupled to range.
     */
    private static void broadcastTraderSound(ServerLevel level, WanderingTrader trader) {
        double radius = ResonanceConfig.TRADER_SOUND_RADIUS.get();
        ClientboundSoundPacket packet = new ClientboundSoundPacket(
                ResonanceSounds.TRADER_JUMPSCARE.getHolder().orElseThrow(),
                SoundSource.HOSTILE,
                trader.getX(),
                trader.getY(),
                trader.getZ(),
                SOUND_VOLUME,
                SOUND_PITCH,
                level.random.nextLong()
        );

        for (ServerPlayer nearbyPlayer : level.players()) {
            if (SoundRadiusMath.isWithinRadius(
                    nearbyPlayer.getX() - trader.getX(),
                    nearbyPlayer.getY() - trader.getY(),
                    nearbyPlayer.getZ() - trader.getZ(),
                    radius
            )) {
                nearbyPlayer.connection.send(packet);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PREVIOUSLY_VISIBLE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PREVIOUSLY_VISIBLE.clear();
    }
}
