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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UniMatsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = UniMats.MOD_ID;

    private static final Map<String, String> COMMENTS = Map.ofEntries(
            Map.entry("prefixRegistration", "Which parts are registered.\nDETECTED: only parts that installed mods use. ALL: every part of every installed material."),
            Map.entry("debugRegisterAll", "Registers every material and part even when their mods are missing. For testing only."),
            Map.entry("generateRecipes", "Adds crafting and machine recipes for materials and parts."),
            Map.entry("removeDuplicateRecipes", "Removes recipes that became identical after unification."),
            Map.entry("unification", "Merges the same material from different mods into one item."),
            Map.entry("unification.enabled", "Turns all of the unification below on or off."),
            Map.entry("unification.recipeOutputs", "Recipes give the unified item."),
            Map.entry("unification.recipeInputs", "Recipes that ask for another mod's copy accept the unified item too."),
            Map.entry("unification.recipeInputsAsUnifiedItem", "true: such inputs become the unified item. false: they become the material tag."),
            Map.entry("unification.loot", "Loot tables drop the unified item."),
            Map.entry("unification.hideInRecipeViewers", "Hides the replaced copies in JEI and other recipe viewers."),
            Map.entry("unification.oreVariantOverrides", "Sets the ground of an ore the detection gets wrong, e.g. \"mod:example_ore\": \"deepslate\".\nGrounds: stone, deepslate, netherrack, end_stone."),
            Map.entry("avaritiaSingularities", "Avaritia singularities for materials.\nNORMAL: Vanilla, General and Integration groups. HARD: every group. OFF: Avaritia's defaults."),
            Map.entry("singularityBlackList", "Materials whose singularity is removed, e.g. [\"diamond\", \"iron\"].")
    );

    private static UniMatsConfig instance = new UniMatsConfig();

    private PrefixRegistrationMode prefixRegistration = PrefixRegistrationMode.DETECTED;
    private boolean debugRegisterAll = false;
    private boolean generateRecipes = true;
    private boolean removeDuplicateRecipes = true;
    private Unification unification = new Unification();
    private SingularityMode avaritiaSingularities = SingularityMode.NORMAL;
    private List<String> singularityBlackList = new ArrayList<>();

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

    public SingularityMode getAvaritiaSingularities() {
        return avaritiaSingularities;
    }

    public boolean isSingularityEnabled(String material) {
        return singularityBlackList == null || singularityBlackList.stream().noneMatch(name -> name.equalsIgnoreCase(material));
    }

    public static void load() {
        Path path = CommentedJson.path(Platform.INSTANCE.getConfigDir(), FILE_NAME);

        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                UniMatsConfig loaded = CommentedJson.read(GSON, reader, UniMatsConfig.class);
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
        if (instance.avaritiaSingularities == null) {
            instance.avaritiaSingularities = SingularityMode.NORMAL;
        }
        if (instance.singularityBlackList == null) {
            instance.singularityBlackList = new ArrayList<>();
        }

        save(path);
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

    /**
     * Which materials get Avaritia singularities: NORMAL for Vanilla and General, HARD for every material, OFF for none.
     */
    public enum SingularityMode {
        NORMAL,
        HARD,
        OFF
    }

    public enum PrefixRegistrationMode {
        DETECTED,
        ALL
    }
}
