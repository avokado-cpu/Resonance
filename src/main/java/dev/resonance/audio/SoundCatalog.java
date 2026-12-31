package dev.resonance.audio;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Reads the live Forge sound-event registry so modded sounds are included
 * without maintaining a hardcoded list.
 */
public final class SoundCatalog {
    private SoundCatalog() {
    }

    public record Entry(ResourceLocation id, String displayName, SoundCategory category) {
        public String technicalId() {
            return id.toString();
        }

        public boolean matches(String query) {
            if (query == null || query.isBlank()) {
                return true;
            }
            String normalized = query.toLowerCase(Locale.ROOT);
            return technicalId().toLowerCase(Locale.ROOT).contains(normalized)
                    || displayName.toLowerCase(Locale.ROOT).contains(normalized);
        }
    }

    public static List<Entry> scan() {
        List<Entry> entries = new ArrayList<>();
        for (ResourceLocation id : ForgeRegistries.SOUND_EVENTS.getKeys()) {
            if (id == null || ForgeRegistries.SOUND_EVENTS.getValue(id) == null) {
                continue;
            }
            entries.add(new Entry(id, toDisplayName(id), SoundCategory.classify(id)));
        }
        entries.sort(Comparator.comparing(Entry::technicalId));
        return List.copyOf(entries);
    }

    private static String toDisplayName(ResourceLocation id) {
        String path = id.getPath()
                .replace('.', ' ')
                .replace('_', ' ')
                .replace('/', ' ')
                .trim();
        String namespace = id.getNamespace();
        String readable = titleCase(path);
        return "minecraft".equals(namespace) ? readable : titleCase(namespace) + " · " + readable;
    }

    private static String titleCase(String value) {
        if (value.isBlank()) {
            return value;
        }
        StringBuilder result = new StringBuilder(value.length());
        boolean capitalizeNext = true;
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (Character.isWhitespace(current)) {
                capitalizeNext = true;
                result.append(current);
            } else {
                result.append(capitalizeNext ? Character.toUpperCase(current) : current);
                capitalizeNext = false;
            }
        }
        return result.toString();
    }
}
