package io.github.twister716.unimats.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.platform.Platform;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class UniMatsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = UniMats.MOD_ID + ".json";

    private static UniMatsConfig instance = new UniMatsConfig();

    private PrefixRegistrationMode prefixRegistration = PrefixRegistrationMode.DETECTED;

    public static UniMatsConfig get() {
        return instance;
    }

    public PrefixRegistrationMode getPrefixRegistration() {
        return prefixRegistration;
    }

    public static void load() {
        Path path = Platform.INSTANCE.getConfigDir().resolve(FILE_NAME);

        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                UniMatsConfig loaded = GSON.fromJson(reader, UniMatsConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (IOException | JsonParseException e) {
                UniMats.LOGGER.error("Failed to read {}, using default values", path, e);
                return;
            }
        }

        if (instance.prefixRegistration == null) {
            instance.prefixRegistration = PrefixRegistrationMode.DETECTED;
        }

        save(path);
    }

    private static void save(Path path) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write {}", path, e);
        }
    }

    public enum PrefixRegistrationMode {
        DETECTED,
        ALL
    }
}
