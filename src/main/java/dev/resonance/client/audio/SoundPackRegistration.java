package dev.resonance.client.audio;

import dev.resonance.ResonanceMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(modid = ResonanceMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SoundPackRegistration {
    private SoundPackRegistration() {
    }

    @SubscribeEvent
    public static void registerSoundPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        SoundPackManager.prepare();
        Pack pack = Pack.readMetaAndCreate(
                "resonance_sound_workshop",
                Component.literal("Resonance Sound Workshop"),
                true,
                new PathPackResources.PathResourcesSupplier(SoundPackManager.packRoot(), true),
                PackType.CLIENT_RESOURCES,
                Pack.Position.TOP,
                PackSource.BUILT_IN
        );
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }
}
