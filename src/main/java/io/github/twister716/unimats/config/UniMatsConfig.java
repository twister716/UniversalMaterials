package io.github.twister716.unimats.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.platform.Platform;

import java.io.IOException;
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
            Map.entry("unification.recipeInputs", "Recipe inputs that name another mod's copy are switched to the unified item or the material tag."),
            Map.entry("unification.recipeInputsAsUnifiedItem", "true: such inputs become the unified item. false: they become the material tag."),
            Map.entry("unification.loot", "Loot tables drop the unified item."),
            Map.entry("unification.hideInRecipeViewers", "Hides the replaced copies in JEI."),
            Map.entry("unification.oreVariantOverrides", "Sets the ground of an ore the detection gets wrong, e.g. \"mod:example_ore\": \"deepslate\".\nGrounds: stone, deepslate, netherrack, end_stone."),
            Map.entry("avaritiaSingularities", "Avaritia singularities for materials.\nNORMAL: Vanilla, General and Integration groups. HARD: every group. OFF: Avaritia's defaults."),
            Map.entry("singularityBlackList", "Materials whose singularity is removed, e.g. [\"diamond\", \"iron\"]."),
            Map.entry("thaumaturgeAspects", "Gives Thaumaturge aspects to materials and parts. Aspects Thaumaturge already sets are kept.")
    );

    private static UniMatsConfig instance = new UniMatsConfig();

    private PrefixRegistrationMode prefixRegistration = PrefixRegistrationMode.DETECTED;
    private boolean debugRegisterAll = false;
    private boolean generateRecipes = true;
    private boolean removeDuplicateRecipes = true;
    private Unification unification = new Unification();
    private SingularityMode avaritiaSingularities = SingularityMode.NORMAL;
    private List<String> singularityBlackList = new ArrayList<>();
    private boolean thaumaturgeAspects = true;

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

    public boolean isThaumaturgeAspects() {
        return thaumaturgeAspects;
    }

    public static void load() {
        Path path = CommentedJson.path(Platform.INSTANCE.getConfigDir(), FILE_NAME);

        try {
            CommentedJson.load(GSON, path, UniMatsConfig.class).ifPresent(loaded -> instance = loaded);
        } catch (IOException | JsonParseException e) {
            UniMats.LOGGER.error("Failed to read {}, using default values", path, e);
            return;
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

        CommentedJson.save(GSON, path, instance, COMMENTS);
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
     * Which groups get Avaritia singularities: NORMAL for the Vanilla, General and Integration groups,
     * HARD for every group, OFF for none (Avaritia's own singularities stay).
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
