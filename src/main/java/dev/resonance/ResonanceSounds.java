package dev.resonance;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Sound event identifiers are registered by the mod, but their audio files are
 * intentionally not bundled. Sound Workshop will let each client provide them.
 */
public final class ResonanceSounds {
    /**
     * Fixed range lets clients attenuate the trader sound correctly beyond
     * vanilla's default 16-block variable range. Server packet delivery is
     * independently limited to the configured radius (maximum 128 blocks).
     */
    private static final float TRADER_SOUND_MAX_RANGE = 128.0F;

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ResonanceMod.MOD_ID);

    public static final RegistryObject<SoundEvent> TRADER_JUMPSCARE =
            SOUND_EVENTS.register("compramos", () -> SoundEvent.createFixedRangeEvent(
                    new ResourceLocation(ResonanceMod.MOD_ID, "compramos"),
                    TRADER_SOUND_MAX_RANGE
            ));
    public static final RegistryObject<SoundEvent> LEASH_DISTANCE_ALARM =
            registerVariableRange("ben_gelemem");

    private ResonanceSounds() {
    }

    private static RegistryObject<SoundEvent> registerVariableRange(String path) {
        ResourceLocation id = new ResourceLocation(ResonanceMod.MOD_ID, path);
        return SOUND_EVENTS.register(path, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
