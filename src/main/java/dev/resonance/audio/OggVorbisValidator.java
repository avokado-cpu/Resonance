package dev.resonance.audio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Small, dependency-free structural validator for single-stream Ogg Vorbis files.
 * This deliberately does not attempt to decode audio or replace a full codec decoder.
 */
public final class OggVorbisValidator {
    private static final byte[] VORBIS_ID = "vorbis".getBytes(StandardCharsets.US_ASCII);
    private static final int MINIMUM_FILE_SIZE = 58;

    private OggVorbisValidator() {
    }

    public record Inspection(boolean valid, String error, int channels, int sampleRate, double durationSeconds) {
        static Inspection invalid(String message) {
            return new Inspection(false, message, 0, 0, 0.0);
        }
    }

    public static Inspection inspect(Path path, long maximumBytes) {
        if (path == null) {
            return Inspection.invalid("No file was selected.");
        }
        try {
            long size = Files.size(path);
            if (size > maximumBytes) {
                return Inspection.invalid("File exceeds the configured size limit.");
            }
            if (size < MINIMUM_FILE_SIZE) {
                return Inspection.invalid("File is too small to be a valid Ogg Vorbis file.");
            }
            return inspect(Files.readAllBytes(path), maximumBytes);
        } catch (IOException exception) {
            return Inspection.invalid("The file could not be read.");
        }
    }

    public static Inspection inspect(byte[] bytes, long maximumBytes) {
        if (bytes == null) {
            return Inspection.invalid("No file data was supplied.");
        }
        if (maximumBytes <= 0 || bytes.length > maximumBytes) {
            return Inspection.invalid("File exceeds the configured size limit.");
        }
        if (bytes.length < MINIMUM_FILE_SIZE) {
            return Inspection.invalid("File is too small to be a valid Ogg Vorbis file.");
        }

        int offset = 0;
        long streamSerial = -1L;
        long expectedSequence = -1L;
        long finalGranule = -1L;
        ByteArrayOutputStream firstPacket = new ByteArrayOutputStream(64);
        boolean firstPacketComplete = false;
        int channels = 0;
        int sampleRate = 0;
        int pageCount = 0;

        while (offset < bytes.length) {
            if (bytes.length - offset < 27 || !matchesCapturePattern(bytes, offset)) {
                return Inspection.invalid("Invalid or truncated Ogg page header.");
            }
            if (unsigned(bytes[offset + 4]) != 0) {
                return Inspection.invalid("Unsupported Ogg bitstream version.");
            }

            int headerType = unsigned(bytes[offset + 5]);
            long granule = readLongLittleEndian(bytes, offset + 6);
            long serial = readUnsignedIntLittleEndian(bytes, offset + 14);
            long sequence = readUnsignedIntLittleEndian(bytes, offset + 18);
            int segmentCount = unsigned(bytes[offset + 26]);
            int lacingOffset = offset + 27;
            if (bytes.length - lacingOffset < segmentCount) {
                return Inspection.invalid("Truncated Ogg segment table.");
            }

            if (pageCount == 0) {
                if ((headerType & 0x02) == 0) {
                    return Inspection.invalid("The first Ogg page is missing the beginning-of-stream flag.");
                }
                streamSerial = serial;
                expectedSequence = sequence;
            } else {
                if (serial != streamSerial) {
                    return Inspection.invalid("Multiple logical streams are not supported.");
                }
                expectedSequence = (expectedSequence + 1L) & 0xFFFFFFFFL;
                if (sequence != expectedSequence) {
                    return Inspection.invalid("Ogg page sequence is discontinuous.");
                }
            }

            int bodyLength = 0;
            for (int i = 0; i < segmentCount; i++) {
                bodyLength += unsigned(bytes[lacingOffset + i]);
            }
            int bodyOffset = lacingOffset + segmentCount;
            if (bytes.length - bodyOffset < bodyLength) {
                return Inspection.invalid("Truncated Ogg page body.");
            }

            int segmentBodyOffset = bodyOffset;
            for (int i = 0; i < segmentCount; i++) {
                int segmentLength = unsigned(bytes[lacingOffset + i]);
                if (!firstPacketComplete) {
                    firstPacket.write(bytes, segmentBodyOffset, segmentLength);
                    if (segmentLength < 255) {
                        firstPacketComplete = true;
                        byte[] packet = firstPacket.toByteArray();
                        Inspection header = inspectVorbisHeader(packet);
                        if (!header.valid()) {
                            return header;
                        }
                        channels = header.channels();
                        sampleRate = header.sampleRate();
                    }
                }
                segmentBodyOffset += segmentLength;
            }

            if (granule >= 0) {
                finalGranule = granule;
            }
            offset = bodyOffset + bodyLength;
            pageCount++;
        }

        if (pageCount == 0 || !firstPacketComplete) {
            return Inspection.invalid("The Vorbis identification packet is incomplete.");
        }
        if (finalGranule <= 0 || sampleRate <= 0) {
            return Inspection.invalid("The Ogg stream has no usable duration information.");
        }

        return new Inspection(true, "", channels, sampleRate, (double) finalGranule / sampleRate);
    }

    private static Inspection inspectVorbisHeader(byte[] packet) {
        if (packet.length < 30 || unsigned(packet[0]) != 1) {
            return Inspection.invalid("The first Ogg packet is not a Vorbis identification header.");
        }
        for (int i = 0; i < VORBIS_ID.length; i++) {
            if (packet[i + 1] != VORBIS_ID[i]) {
                return Inspection.invalid("The first Ogg packet is not a Vorbis identification header.");
            }
        }

        long version = readUnsignedIntLittleEndian(packet, 7);
        int channels = unsigned(packet[11]);
        long sampleRate = readUnsignedIntLittleEndian(packet, 12);
        int blockSizes = unsigned(packet[28]);
        int smallBlockExponent = blockSizes & 0x0F;
        int largeBlockExponent = (blockSizes >>> 4) & 0x0F;

        if (version != 0 || channels < 1 || channels > 8
                || sampleRate < 8000 || sampleRate > 192000
                || smallBlockExponent < 6 || largeBlockExponent > 13
                || smallBlockExponent > largeBlockExponent
                || (unsigned(packet[29]) & 1) != 1) {
            return Inspection.invalid("The Vorbis identification header contains invalid audio parameters.");
        }
        return new Inspection(true, "", channels, (int) sampleRate, 0.0);
    }

    private static boolean matchesCapturePattern(byte[] bytes, int offset) {
        return bytes[offset] == 'O' && bytes[offset + 1] == 'g'
                && bytes[offset + 2] == 'g' && bytes[offset + 3] == 'S';
    }

    private static int unsigned(byte value) {
        return value & 0xFF;
    }

    private static long readUnsignedIntLittleEndian(byte[] bytes, int offset) {
        return ((long) unsigned(bytes[offset]))
                | ((long) unsigned(bytes[offset + 1]) << 8)
                | ((long) unsigned(bytes[offset + 2]) << 16)
                | ((long) unsigned(bytes[offset + 3]) << 24);
    }

    private static long readLongLittleEndian(byte[] bytes, int offset) {
        long value = 0L;
        for (int i = 0; i < 8; i++) {
            value |= (long) unsigned(bytes[offset + i]) << (8 * i);
        }
        return value;
    }
}
