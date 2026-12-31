package dev.resonance;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(ResonanceMod.MOD_ID)
public final class ResonanceMod {
    public static final String MOD_ID = "resonance";

    public ResonanceMod() {
        ResonanceSounds.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ResonanceConfig.SERVER_SPEC);
    }
}
