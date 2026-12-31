package dev.resonance.client.audio;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.resonance.audio.OggVorbisValidator;
import dev.resonance.audio.SoundNameNormalizer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Owns the client-only generated resource pack used to replace registered sounds.
 * Only file names are persisted; arbitrary source paths are never written to disk.
 */
public final class SoundPackManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final long MAX_FILE_BYTES = 16L * 1024L * 1024L;
    private static final Path ROOT = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get()
            .resolve("resonance").resolve("sound_workshop");
    private static final Path PACK_ROOT = ROOT.resolve("active_pack");
    private static final Path OVERRIDES_FILE = ROOT.resolve("overrides.json");
    private static final Map<String, String> OVERRIDES = new LinkedHashMap<>();
    private static boolean loaded;

    private SoundPackManager() {
    }

    public static synchronized Path packRoot() {
        return PACK_ROOT;
    }

    public static synchronized void prepare() {
        try {
            Files.createDirectories(PACK_ROOT);
            Files.writeString(PACK_ROOT.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":15,\"description\":\"Resonance Sound Workshop\"}}");
            boolean firstLoad = !loaded;
            loadOverrides();
            if (firstLoad) {
                rebuildSoundDefinitions();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not prepare the Resonance sound pack.", exception);
        }
    }

    public static synchronized String addOverride(ResourceLocation soundId, Path sourceFile) throws IOException {
        if (soundId == null || sourceFile == null || sourceFile.getFileName() == null
                || !SoundNameNormalizer.hasOggExtension(sourceFile.getFileName().toString())) {
            throw new IOException("Choose an OGG file for a registered sound.");
        }

        OggVorbisValidator.Inspection inspection = OggVorbisValidator.inspect(sourceFile, MAX_FILE_BYTES);
        if (!inspection.valid()) {
            throw new IOException(inspection.error());
        }

        prepare();
        String fileName = uniqueFileName(soundId, sourceFile.getFileName().toString());
        Path destination = PACK_ROOT.resolve("assets").resolve("resonance")
                .resolve("sounds").resolve("custom").resolve(fileName);
        Files.createDirectories(destination.getParent());
        Files.copy(sourceFile, destination, StandardCopyOption.REPLACE_EXISTING);

        OVERRIDES.put(soundId.toString(), fileName);
        saveOverrides();
        rebuildSoundDefinitions();
        return fileName;
    }

    public static synchronized void removeOverride(ResourceLocation soundId) throws IOException {
        if (soundId == null) {
            return;
        }
        prepare();
        if (OVERRIDES.remove(soundId.toString()) != null) {
            saveOverrides();
            rebuildSoundDefinitions();
        }
    }

    public static synchronized boolean hasOverride(ResourceLocation soundId) {
        if (soundId == null) {
            return false;
        }
        prepare();
        return OVERRIDES.containsKey(soundId.toString());
    }

    public static void reloadClientResources() {
        Minecraft.getInstance().reloadResourcePacks();
    }

    private static String uniqueFileName(ResourceLocation soundId, String originalName) {
        String base = SoundNameNormalizer.normalize(originalName);
        if (base.length() > 36) {
            base = base.substring(0, 36);
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(soundId.toString().getBytes(StandardCharsets.UTF_8));
            String suffix = HexFormat.of().formatHex(digest).substring(0, 10);
            return base + "_" + suffix + ".ogg";
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private static void loadOverrides() throws IOException {
        if (loaded) {
            return;
        }
        OVERRIDES.clear();
        if (Files.isRegularFile(OVERRIDES_FILE)) {
            JsonObject root = GSON.fromJson(Files.readString(OVERRIDES_FILE), JsonObject.class);
            if (root != null) {
                for (Map.Entry<String, com.google.gson.JsonElement> entry : root.entrySet()) {
                    if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString()) {
                        ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
                        String fileName = entry.getValue().getAsString();
                        if (id != null && fileName.matches("[a-z0-9_]{1,48}\\.ogg")) {
                            Path audio = PACK_ROOT.resolve("assets").resolve("resonance")
                                    .resolve("sounds").resolve("custom").resolve(fileName);
                            if (Files.isRegularFile(audio)) {
                                OVERRIDES.put(id.toString(), fileName);
                            }
                        }
                    }
                }
            }
        }
        loaded = true;
    }

    private static void saveOverrides() throws IOException {
        JsonObject root = new JsonObject();
        OVERRIDES.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> root.addProperty(entry.getKey(), entry.getValue()));
        Files.createDirectories(ROOT);
        Files.writeString(OVERRIDES_FILE, GSON.toJson(root));
    }

    private static void rebuildSoundDefinitions() throws IOException {
        Map<String, JsonObject> namespaces = new TreeMap<>();
        for (Map.Entry<String, String> entry : OVERRIDES.entrySet()) {
            ResourceLocation soundId = ResourceLocation.tryParse(entry.getKey());
            if (soundId == null) {
                continue;
            }

            JsonObject definition = new JsonObject();
            definition.addProperty("replace", true);
            JsonArray sounds = new JsonArray();
            JsonObject sound = new JsonObject();
            sound.addProperty("name", "resonance:custom/" + entry.getValue().replaceFirst("\\.ogg$", ""));
            sounds.add(sound);
            definition.add("sounds", sounds);

            namespaces.computeIfAbsent(soundId.getNamespace(), ignored -> new JsonObject())
                    .add(soundId.getPath(), definition);
        }

        Path assetsRoot = PACK_ROOT.resolve("assets");
        Files.createDirectories(assetsRoot);
        try (Stream<Path> paths = Files.walk(assetsRoot)) {
            paths.filter(path -> Files.isRegularFile(path)
                            && "sounds.json".equals(path.getFileName().toString()))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException exception) {
                            throw new java.io.UncheckedIOException(exception);
                        }
                    });
        } catch (java.io.UncheckedIOException exception) {
            throw exception.getCause();
        }

        for (Map.Entry<String, JsonObject> entry : namespaces.entrySet()) {
            Path soundsFile = assetsRoot.resolve(entry.getKey()).resolve("sounds.json");
            Files.createDirectories(soundsFile.getParent());
            Files.writeString(soundsFile, GSON.toJson(entry.getValue()));
        }
    }
}
