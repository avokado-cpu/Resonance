package dev.resonance.audio;

import net.minecraft.resources.ResourceLocation;

/** Sound Workshop's broad navigation categories. */
public enum SoundCategory {
    PLAYER,
    MOBS,
    BLOCKS,
    ITEMS,
    EXPLOSIONS,
    MUSIC,
    EVENTS,
    ALL;

    public static SoundCategory classify(ResourceLocation id) {
        String path = id.getPath().toLowerCase(java.util.Locale.ROOT);

        if (path.contains("explode") || path.contains("explosion")) {
            return EXPLOSIONS;
        }
        if (path.startsWith("music.") || path.startsWith("music_") || path.contains("music_disc")) {
            return MUSIC;
        }
        if (path.startsWith("entity.player.") || path.startsWith("player.")) {
            return PLAYER;
        }
        if (path.startsWith("entity.")) {
            return MOBS;
        }
        if (path.startsWith("block.")) {
            return BLOCKS;
        }
        if (path.startsWith("item.")) {
            return ITEMS;
        }
        return EVENTS;
    }

    public boolean includes(SoundCategory candidate) {
        return this == ALL || this == candidate;
    }
}
