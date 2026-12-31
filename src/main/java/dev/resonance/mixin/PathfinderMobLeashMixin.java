package dev.resonance.mixin;

import dev.resonance.LeashSnapPolicy;
import dev.resonance.ResonanceConfig;
import dev.resonance.ResonanceSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks only the two vanilla distance-break call sites in PathfinderMob's
 * leash tick. Manual detach, death, logout and chunk unload do not pass here.
 */
@Mixin(PathfinderMob.class)
public abstract class PathfinderMobLeashMixin {
    @Inject(
            method = "tickLeash",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Mob;dropLeash(ZZ)V",
                    ordinal = 0
            )
    )
    private void resonance$beforeSittingDistanceSnap(CallbackInfo callbackInfo) {
        resonance$playDistanceSnapAlarm();
    }

    @Inject(
            method = "tickLeash",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Mob;dropLeash(ZZ)V",
                    ordinal = 1
            )
    )
    private void resonance$beforeWalkingDistanceSnap(CallbackInfo callbackInfo) {
        resonance$playDistanceSnapAlarm();
    }

    private void resonance$playDistanceSnapAlarm() {
        if (!ResonanceConfig.LEASH_DISTANCE_ALARM_ENABLED.get()) {
            return;
        }

        PathfinderMob mob = (PathfinderMob) (Object) this;
        if (!mob.isLeashed()) {
            return;
        }

        Entity holder = mob.getLeashHolder();
        if (!(holder instanceof ServerPlayer player)) {
            return;
        }

        float leashDistance = mob.distanceTo(holder);
        if (!LeashSnapPolicy.shouldPlayAlarm(true, true, leashDistance)) {
            return;
        }

        player.serverLevel().playSound(
                null,
                player,
                ResonanceSounds.LEASH_DISTANCE_ALARM.get(),
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
    }
}
