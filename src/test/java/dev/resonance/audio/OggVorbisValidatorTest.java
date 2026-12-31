package dev.resonance.audio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OggVorbisValidatorTest {
    @Test
    void acceptsAWellFormedVorbisIdentificationPage() {
        OggVorbisValidator.Inspection result = OggVorbisValidator.inspect(validOgg(44_100), 1024);

        assertTrue(result.valid(), result.error());
        assertEquals(2, result.channels());
        assertEquals(44_100, result.sampleRate());
        assertEquals(1.0, result.durationSeconds(), 0.0001);
    }

    @Test
    void rejectsFilesAboveConfiguredLimit() {
        assertFalse(OggVorbisValidator.inspect(validOgg(44_100), 32).valid());
    }

    @Test
    void rejectsNonOggData() {
        byte[] data = validOgg(44_100);
        data[0] = 'N';
        assertFalse(OggVorbisValidator.inspect(data, 1024).valid());
    }

    @Test
    void rejectsNonVorbisOggPackets() {
        byte[] data = validOgg(44_100);
        data[28] = 0;
        data[29] = 0;
        assertFalse(OggVorbisValidator.inspect(data, 1024).valid());
    }

    @Test
    void rejectsTruncatedPageBodies() {
        byte[] data = validOgg(44_100);
        byte[] truncated = new byte[data.length - 1];
        System.arraycopy(data, 0, truncated, 0, truncated.length);
        assertFalse(OggVorbisValidator.inspect(truncated, 1024).valid());
    }

    private static byte[] validOgg(long granulePosition) {
        byte[] data = new byte[58];
        data[0] = 'O';
        data[1] = 'g';
        data[2] = 'g';
        data[3] = 'S';
        data[4] = 0;
        data[5] = 0x02;
        putLittleEndian(data, 6, granulePosition, 8);
        putLittleEndian(data, 14, 7, 4);
        putLittleEndian(data, 18, 0, 4);
        data[26] = 1;
        data[27] = 30;

        data[28] = 1;
        byte[] vorbis = "vorbis".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        System.arraycopy(vorbis, 0, data, 29, vorbis.length);
        putLittleEndian(data, 35, 0, 4);
        data[39] = 2;
        putLittleEndian(data, 40, 44_100, 4);
        data[56] = (byte) 0x86;
        data[57] = 1;
        return data;
    }

    private static void putLittleEndian(byte[] target, int offset, long value, int byteCount) {
        for (int i = 0; i < byteCount; i++) {
            target[offset + i] = (byte) (value >>> (8 * i));
        }
    }
}
