package dev.resonance.audio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SoundNameNormalizerTest {
    @Test
    void transliteratesTurkishCharactersAndSpaces() {
        assertEquals("cagri_sesleri", SoundNameNormalizer.normalize("Çağrı Sesleri.OGG"));
    }

    @Test
    void stripsDirectoriesAndExtension() {
        assertEquals("alarm_sesi", SoundNameNormalizer.normalize("C:\\sounds\\Alarm Sesi.ogg"));
    }

    @Test
    void replacesUnsafeCharactersAndLimitsLength() {
        assertEquals("custom_sound", SoundNameNormalizer.normalize("..."));
        assertEquals(48, SoundNameNormalizer.normalize("a".repeat(80)).length());
    }

    @Test
    void recognizesOggExtensionWithoutCaseSensitivity() {
        assertTrue(SoundNameNormalizer.hasOggExtension("CUSTOM.OGG"));
        assertFalse(SoundNameNormalizer.hasOggExtension("CUSTOM.mp3"));
    }
}
