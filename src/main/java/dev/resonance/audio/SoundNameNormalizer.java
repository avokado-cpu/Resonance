package dev.resonance.audio;

import java.text.Normalizer;
import java.util.Locale;

/** Converts user-selected audio filenames into safe, stable resource-name fragments. */
public final class SoundNameNormalizer {
    private static final int MAX_LENGTH = 48;

    private SoundNameNormalizer() {
    }

    public static String normalize(String filename) {
        if (filename == null || filename.isBlank()) {
            return "custom_sound";
        }

        String basename = filename.replace('\\', '/');
        int slash = basename.lastIndexOf('/');
        if (slash >= 0) {
            basename = basename.substring(slash + 1);
        }
        int dot = basename.lastIndexOf('.');
        if (dot > 0) {
            basename = basename.substring(0, dot);
        }

        String prepared = basename
                .replace("ı", "i")
                .replace("İ", "I")
                .replace("ß", "ss");
        String decomposed = Normalizer.normalize(prepared, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);

        String safe = decomposed
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");

        if (safe.isEmpty()) {
            return "custom_sound";
        }
        return safe.length() > MAX_LENGTH ? safe.substring(0, MAX_LENGTH) : safe;
    }

    public static boolean hasOggExtension(String filename) {
        return filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".ogg");
    }
}
