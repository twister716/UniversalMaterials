package io.github.twister716.unimats.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.OreGeneration;
import io.github.twister716.unimats.platform.Platform;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class UniMatsWorldgenConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = UniMats.MOD_ID + "-worldgen";

    public static final String STONE = "stone";
    public static final String DEEPSLATE = "deepslate";
    public static final String NETHERRACK = "netherrack";
    public static final String END_STONE = "end_stone";

    private static final Map<String, String> COMMENTS = Map.of(
            "mode", "How ores from other mods are handled.\nINHERIT: other mods' ore features place the unified ores. UNIMATS: those features are removed and Universal Materials generates every ore.\nKEEP: other mods' features are left as they are.",
            "fallbackGeneration", "With INHERIT or KEEP, Universal Materials generates ores that no installed mod generates.",
            "oritechResourceNodes", "With Oritech, adds five groups of resource nodes for Universal Materials ores and makes Oritech's own node groups half as common.",
            "variants", "Grounds that ores generate in unless a material says otherwise.",
            "materials", "Per material: enabled, veinSize (blocks per vein), veinsPerChunk, and minY / maxY in the overworld.\n\"variants\" can change enabled, minY and maxY for one ground, e.g. \"netherrack\": {\"enabled\": true}."
    );

    private static UniMatsWorldgenConfig instance = new UniMatsWorldgenConfig();

    private OreGenerationMode mode = OreGenerationMode.INHERIT;
    private boolean fallbackGeneration = false;
    private Boolean oritechResourceNodes = true;
    private Map<String, Boolean> variants = defaultVariants();
    private Map<String, MaterialSettings> materials = new LinkedHashMap<>();

    public static UniMatsWorldgenConfig get() {
        return instance;
    }

    public OreGenerationMode getMode() {
        return mode == null ? OreGenerationMode.INHERIT : mode;
    }

    public boolean isFallbackGeneration() {
        return fallbackGeneration;
    }

    public boolean isOritechResourceNodes() {
        return oritechResourceNodes == null || oritechResourceNodes;
    }

    public MaterialSettings getMaterial(Material material) {
        return materials.get(material.getName());
    }

    public boolean isEnabled(Material material, String variant) {
        MaterialSettings settings = getMaterial(material);
        if (settings == null || !Boolean.TRUE.equals(settings.enabled)) {
            return false;
        }
        VariantSettings override = settings.variants.get(variant);
        if (override != null && override.enabled != null) {
            return override.enabled;
        }
        return variants.getOrDefault(variant, false);
    }

    public int getMinY(Material material, String variant) {
        MaterialSettings settings = getMaterial(material);
        VariantSettings override = settings.variants.get(variant);
        if (override != null && override.minY != null) {
            return override.minY;
        }
        return switch (variant) {
            case NETHERRACK -> 10;
            case END_STONE -> 0;
            default -> settings.minY;
        };
    }

    public int getMaxY(Material material, String variant) {
        MaterialSettings settings = getMaterial(material);
        VariantSettings override = settings.variants.get(variant);
        if (override != null && override.maxY != null) {
            return override.maxY;
        }
        return switch (variant) {
            case NETHERRACK -> 118;
            case END_STONE -> 80;
            default -> settings.maxY;
        };
    }

    public static void load() {
        Path path = CommentedJson.path(Platform.INSTANCE.getConfigDir(), FILE_NAME);

        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                UniMatsWorldgenConfig loaded = CommentedJson.read(GSON, reader, UniMatsWorldgenConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (IOException | JsonParseException e) {
                UniMats.LOGGER.error("Failed to read {}, using default values", path, e);
                fillDefaults();
                return;
            }
        }

        fillDefaults();
        save(path);
    }

    private static void fillDefaults() {
        if (instance.mode == null) {
            instance.mode = OreGenerationMode.INHERIT;
        }
        if (instance.variants == null) {
            instance.variants = defaultVariants();
        }
        defaultVariants().forEach(instance.variants::putIfAbsent);
        if (instance.materials == null) {
            instance.materials = new LinkedHashMap<>();
        }
        for (Material material : Material.all()) {
            if (!material.hasOre()) {
                continue;
            }
            MaterialSettings settings = instance.materials.computeIfAbsent(material.getName(), name -> new MaterialSettings());
            settings.fillDefaults(material.getOreGeneration());
        }
    }

    private static Map<String, Boolean> defaultVariants() {
        Map<String, Boolean> variants = new LinkedHashMap<>();
        variants.put(STONE, true);
        variants.put(DEEPSLATE, true);
        variants.put(NETHERRACK, false);
        variants.put(END_STONE, false);
        return variants;
    }

    private static void save(Path path) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                CommentedJson.write(GSON, instance, COMMENTS, writer);
            }
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write {}", path, e);
        }
    }

    public enum OreGenerationMode {
        INHERIT,
        UNIMATS,
        KEEP
    }

    public static final class MaterialSettings {
        private Boolean enabled;
        private Integer veinSize;
        private Integer veinsPerChunk;
        private Integer minY;
        private Integer maxY;
        private Map<String, VariantSettings> variants;

        private void fillDefaults(OreGeneration generation) {
            if (enabled == null) {
                enabled = true;
            }
            if (veinSize == null) {
                veinSize = generation.veinSize();
            }
            if (veinsPerChunk == null) {
                veinsPerChunk = generation.veinsPerChunk();
            }
            if (minY == null) {
                minY = generation.minY();
            }
            if (maxY == null) {
                maxY = generation.maxY();
            }
            if (variants == null) {
                variants = new LinkedHashMap<>();
            }
        }

        public int getVeinSize() {
            return veinSize;
        }

        public int getVeinsPerChunk() {
            return veinsPerChunk;
        }
    }

    public static final class VariantSettings {
        @Nullable
        private Boolean enabled;
        @Nullable
        private Integer minY;
        @Nullable
        private Integer maxY;
    }
}
