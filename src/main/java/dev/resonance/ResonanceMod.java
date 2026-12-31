package dev.resonance;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(ResonanceMod.MOD_ID)
public final class ResonanceMod {
    public static final String MOD_ID = "resonance";

    public ResonanceMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ResonanceConfig.COMMON_SPEC);
    }
}
