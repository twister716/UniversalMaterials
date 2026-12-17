package io.github.twister716.unimats.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.config.UniMatsWorldgenConfig;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.unification.OreVariants;
import io.github.twister716.unimats.worldgen.OreGenerationIndex;
import io.github.twister716.unimats.worldgen.ResourceNodes;
import net.minecraft.resources.ResourceLocation;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GeneratedWorldgen {
    //? if forge {
    /*private static final String BIOME_MODIFIER_DIR = "forge/biome_modifier";
    private static final String ADD_FEATURES = "forge:add_features";*/
    //?} else {
    private static final String BIOME_MODIFIER_DIR = "neoforge/biome_modifier";
    private static final String ADD_FEATURES = "neoforge:add_features";
    //?}

    private final Map<ResourceLocation, byte[]> files;
    private final Set<String> registered = new HashSet<>();
    private final List<String> overworld = new ArrayList<>();
    private final List<String> nether = new ArrayList<>();
    private final List<String> end = new ArrayList<>();

    private GeneratedWorldgen(Map<ResourceLocation, byte[]> files) {
        this.files = files;
    }

    public static void generate(Map<ResourceLocation, byte[]> files) {
        GeneratedWorldgen worldgen = new GeneratedWorldgen(files);
        UniMatsContent.forEachRegistered((material, prefix) -> worldgen.registered.add(UniMatsContent.id(material, prefix).toString()));
        for (Material material : Material.all()) {
            if (material.hasOre() && UniMatsWorldgenConfig.get().getMaterial(material) != null && shouldGenerate(material)) {
                worldgen.add(material);
            }
        }
        worldgen.biomeModifier("overworld_ores", "#minecraft:is_overworld", worldgen.overworld);
        worldgen.biomeModifier("nether_ores", "#minecraft:is_nether", worldgen.nether);
        worldgen.biomeModifier("end_ores", "#minecraft:is_end", worldgen.end);
        if (ResourceNodes.isEnabled()) {
            worldgen.biomeModifier("resource_nodes", "#minecraft:is_overworld",
                    ResourceNodes.generate(worldgen.registered, worldgen::write), "top_layer_modification");
        }
        UniMats.LOGGER.debug("Generated {} ore features", worldgen.overworld.size() + worldgen.nether.size() + worldgen.end.size());
    }

    private static boolean shouldGenerate(Material material) {
        UniMatsWorldgenConfig config = UniMatsWorldgenConfig.get();
        return switch (config.getMode()) {
            case UNIMATS -> true;
            case INHERIT, KEEP -> config.isFallbackGeneration() && !OreGenerationIndex.get().isGeneratedByMods(material);
        };
    }

    private void add(Material material) {
        UniMatsWorldgenConfig config = UniMatsWorldgenConfig.get();
        boolean sameRange = config.getMinY(material, OreVariants.STONE) == config.getMinY(material, OreVariants.DEEPSLATE)
                && config.getMaxY(material, OreVariants.STONE) == config.getMaxY(material, OreVariants.DEEPSLATE);
        JsonArray targets = new JsonArray();
        JsonArray deepslateTargets = sameRange ? targets : new JsonArray();
        addTarget(targets, material, TagPrefix.ORE, OreVariants.STONE, tagMatch("minecraft:stone_ore_replaceables"));
        addTarget(deepslateTargets, material, TagPrefix.DEEPSLATE_ORE, OreVariants.DEEPSLATE, tagMatch("minecraft:deepslate_ore_replaceables"));
        if (!targets.isEmpty()) {
            overworld.add(feature(material.getName() + "_ore", material, OreVariants.STONE, targets));
        }
        if (!sameRange && !deepslateTargets.isEmpty()) {
            overworld.add(feature("deepslate_" + material.getName() + "_ore", material, OreVariants.DEEPSLATE, deepslateTargets));
        }

        JsonArray netherTargets = new JsonArray();
        addTarget(netherTargets, material, TagPrefix.NETHERRACK_ORE, OreVariants.NETHERRACK, blockMatch("minecraft:netherrack"));
        if (!netherTargets.isEmpty()) {
            nether.add(feature("nether_" + material.getName() + "_ore", material, OreVariants.NETHERRACK, netherTargets));
        }

        JsonArray endTargets = new JsonArray();
        addTarget(endTargets, material, TagPrefix.END_STONE_ORE, OreVariants.END_STONE, blockMatch("minecraft:end_stone"));
        if (!endTargets.isEmpty()) {
            end.add(feature("end_" + material.getName() + "_ore", material, OreVariants.END_STONE, endTargets));
        }
    }

    private boolean isEnabled(Material material, TagPrefix prefix, String variant) {
        return registered.contains(UniMatsContent.id(material, prefix).toString())
                && UniMatsWorldgenConfig.get().isEnabled(material, variant);
    }

    private void addTarget(JsonArray targets, Material material, TagPrefix prefix, String variant, JsonObject predicate) {
        if (!isEnabled(material, prefix, variant)) {
            return;
        }
        JsonObject state = new JsonObject();
        state.addProperty("Name", UniMatsContent.id(material, prefix).toString());
        JsonObject target = new JsonObject();
        target.add("target", predicate);
        target.add("state", state);
        targets.add(target);
    }

    private String feature(String name, Material material, String variant, JsonArray targets) {
        UniMatsWorldgenConfig config = UniMatsWorldgenConfig.get();
        UniMatsWorldgenConfig.MaterialSettings settings = config.getMaterial(material);
        String id = UniMats.id(name).toString();

        JsonObject oreConfig = new JsonObject();
        oreConfig.addProperty("size", settings.getVeinSize());
        oreConfig.addProperty("discard_chance_on_air_exposure", 0.0F);
        oreConfig.add("targets", targets);
        JsonObject configured = new JsonObject();
        configured.addProperty("type", "minecraft:ore");
        configured.add("config", oreConfig);
        write("worldgen/configured_feature/" + name, configured);

        JsonObject count = new JsonObject();
        count.addProperty("type", "minecraft:count");
        count.addProperty("count", settings.getVeinsPerChunk());
        JsonObject square = new JsonObject();
        square.addProperty("type", "minecraft:in_square");
        JsonObject height = new JsonObject();
        height.addProperty("type", "minecraft:uniform");
        height.add("min_inclusive", absolute(config.getMinY(material, variant)));
        height.add("max_inclusive", absolute(config.getMaxY(material, variant)));
        JsonObject range = new JsonObject();
        range.addProperty("type", "minecraft:height_range");
        range.add("height", height);
        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        JsonArray placement = new JsonArray();
        placement.add(count);
        placement.add(square);
        placement.add(range);
        placement.add(biome);

        JsonObject placed = new JsonObject();
        placed.addProperty("feature", id);
        placed.add("placement", placement);
        write("worldgen/placed_feature/" + name, placed);
        return id;
    }

    private void biomeModifier(String name, String biomes, List<String> features) {
        biomeModifier(name, biomes, features, "underground_ores");
    }

    private void biomeModifier(String name, String biomes, List<String> features, String step) {
        if (features.isEmpty()) {
            return;
        }
        JsonArray array = new JsonArray();
        features.forEach(array::add);
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", ADD_FEATURES);
        modifier.addProperty("biomes", biomes);
        modifier.add("features", array);
        modifier.addProperty("step", step);
        write(BIOME_MODIFIER_DIR + "/" + name, modifier);
    }

    private static JsonObject tagMatch(String tag) {
        JsonObject predicate = new JsonObject();
        predicate.addProperty("predicate_type", "minecraft:tag_match");
        predicate.addProperty("tag", tag);
        return predicate;
    }

    private static JsonObject blockMatch(String block) {
        JsonObject predicate = new JsonObject();
        predicate.addProperty("predicate_type", "minecraft:block_match");
        predicate.addProperty("block", block);
        return predicate;
    }

    private static JsonObject absolute(int y) {
        JsonObject anchor = new JsonObject();
        anchor.addProperty("absolute", y);
        return anchor;
    }

    private void write(String path, JsonObject json) {
        files.put(UniMats.id(path + ".json"), json.toString().getBytes(StandardCharsets.UTF_8));
    }
}
