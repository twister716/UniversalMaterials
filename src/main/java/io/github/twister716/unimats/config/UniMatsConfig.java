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
import java.util.LinkedHashMap;
import java.util.Map;

public final class UniMatsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = UniMats.MOD_ID + ".json";

    private static UniMatsConfig instance = new UniMatsConfig();

    private PrefixRegistrationMode prefixRegistration = PrefixRegistrationMode.DETECTED;
    private boolean debugRegisterAll = false;
    private boolean generateRecipes = true;
    private boolean removeDuplicateRecipes = true;
    private Unification unification = new Unification();

    public static UniMatsConfig get() {
        return instance;
    }

    public PrefixRegistrationMode getPrefixRegistration() {
        return prefixRegistration;
    }

    public boolean isDebugRegisterAll() {
        return debugRegisterAll;
    }

    public boolean isGenerateRecipes() {
        return generateRecipes;
    }

    public boolean isRemoveDuplicateRecipes() {
        return removeDuplicateRecipes;
    }

    public Unification getUnification() {
        return unification;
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
        if (instance.unification == null) {
            instance.unification = new Unification();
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

    public static final class Unification {
        private boolean enabled = true;
        private boolean recipeOutputs = true;
        private boolean recipeInputs = true;
        private boolean recipeInputsAsUnifiedItem = true;
        private boolean loot = true;
        private boolean hideInRecipeViewers = true;
        private Map<String, String> oreVariantOverrides = new LinkedHashMap<>();

        public boolean recipeOutputs() {
            return enabled && recipeOutputs;
        }

        public boolean recipeInputs() {
            return enabled && recipeInputs;
        }

        public boolean recipeInputsAsUnifiedItem() {
            return recipeInputs() && recipeInputsAsUnifiedItem;
        }

        public boolean loot() {
            return enabled && loot;
        }

        public boolean hideInRecipeViewers() {
            return enabled && hideInRecipeViewers;
        }

        public Map<String, String> getOreVariantOverrides() {
            return oreVariantOverrides == null ? Map.of() : oreVariantOverrides;
        }
    }

    public enum PrefixRegistrationMode {
        DETECTED,
        ALL
    }
}
