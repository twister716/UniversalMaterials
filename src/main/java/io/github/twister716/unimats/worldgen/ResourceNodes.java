package io.github.twister716.unimats.worldgen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.oritech.OritechRecipes;
import io.github.twister716.unimats.config.UniMatsWorldgenConfig;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

public final class ResourceNodes {
    private static final String FEATURE_TYPE = OritechRecipes.MOD_ID + ":resource_node";
    private static final String OIL = OritechRecipes.MOD_ID + ":still_oil_block";
    private static final String FUEL = OritechRecipes.MOD_ID + ":still_fuel_block";
    private static final String DEEPSLATE = "minecraft:deepslate";
    private static final int MIN_NODES = 3;
    private static final int ORITECH_RARITY_MULTIPLIER = 2;
    private static final List<Group> GROUPS = List.of(
            new Group("resource_node_1", 1100, 0.4F, OIL, List.of("tin", "aluminum", "iron"), List.of("copper", "coal")),
            new Group("resource_node_2", 1200, 0.4F, OIL, List.of("lead", "zinc", "osmium", "boron"), List.of("copper", "coal", "iron")),
            new Group("resource_node_3", 1300, 0.3F, OIL, List.of("nickel", "magnesium", "silver"), List.of("gold", "redstone", "lapis")),
            new Group("resource_node_4", 1500, 0.3F, OIL, List.of("lithium", "niobium", "cobalt"), List.of("lapis", "redstone", "gold")),
            new Group("resource_node_5", 1800, 0.2F, FUEL, List.of("uranium", "titanium", "platinum", "tungsten", "iridium", "thorium"),
                    List.of("diamond", "emerald", "gold"))
    );

    private ResourceNodes() {
    }

    public static boolean isEnabled() {
        return Platform.INSTANCE.isModLoaded(OritechRecipes.MOD_ID) && UniMatsWorldgenConfig.get().isOritechResourceNodes();
    }

    /**
     * Writes the configured and placed features of the Universal Materials node groups and returns their placed feature ids.
     */
    public static List<String> generate(Set<String> registered, BiConsumer<String, JsonObject> writer) {
        List<String> features = new ArrayList<>();
        for (Group group : GROUPS) {
            List<String> nodes = new ArrayList<>();
            List<String> ores = new ArrayList<>();
            for (String name : group.materials()) {
                addEntry(name, registered, nodes, ores);
            }
            for (String name : group.fallbacks()) {
                if (nodes.size() >= MIN_NODES) {
                    break;
                }
                addEntry(name, registered, nodes, ores);
            }
            if (nodes.isEmpty()) {
                continue;
            }
            JsonArray boulder = new JsonArray();
            for (String ore : ores) {
                boulder.add(ore);
                boulder.add(ore);
            }
            for (int i = 0; i < ores.size() * 2; i++) {
                boulder.add(DEEPSLATE);
            }
            JsonArray nodeOres = new JsonArray();
            nodes.forEach(nodeOres::add);

            JsonObject config = new JsonObject();
            config.addProperty("nodeSize", 6);
            config.addProperty("nodeOreChance", group.nodeOreChance());
            config.addProperty("boulderRadius", 3);
            config.add("nodeOres", nodeOres);
            config.add("boulderOres", boulder);
            config.addProperty("overlayBlock", group.overlay());
            config.addProperty("overlayHeight", 5);
            JsonObject configured = new JsonObject();
            configured.addProperty("type", FEATURE_TYPE);
            configured.add("config", config);
            writer.accept("worldgen/configured_feature/" + group.name(), configured);

            JsonArray placement = new JsonArray();
            JsonObject rarity = new JsonObject();
            rarity.addProperty("type", "minecraft:rarity_filter");
            rarity.addProperty("chance", group.chance());
            placement.add(rarity);
            JsonObject square = new JsonObject();
            square.addProperty("type", "minecraft:in_square");
            placement.add(square);
            JsonObject heightmap = new JsonObject();
            heightmap.addProperty("type", "minecraft:heightmap");
            heightmap.addProperty("heightmap", "WORLD_SURFACE_WG");
            placement.add(heightmap);
            JsonObject placed = new JsonObject();
            placed.addProperty("feature", UniMats.MOD_ID + ":" + group.name());
            placed.add("placement", placement);
            writer.accept("worldgen/placed_feature/" + group.name(), placed);
            features.add(UniMats.MOD_ID + ":" + group.name());
        }
        return features;
    }

    private static void addEntry(String name, Set<String> registered, List<String> nodes, List<String> ores) {
        Optional<Material> material = Material.get(UniMats.id(name));
        Optional<String> node = material.map(found -> UniMatsContent.id(found, TagPrefix.RESOURCE_NODE).toString())
                .filter(registered::contains)
                .or(() -> blockIfPresent(OritechRecipes.MOD_ID + ":resource_node_" + name));
        Optional<String> ore = material.flatMap(found -> found.getExistingItem(TagPrefix.DEEPSLATE_ORE)).map(ResourceLocation::toString)
                .or(() -> material.map(found -> UniMatsContent.id(found, TagPrefix.DEEPSLATE_ORE).toString()).filter(registered::contains))
                .or(() -> blockIfPresent("minecraft:deepslate_" + name + "_ore"));
        if (node.isEmpty() || nodes.contains(node.get())) {
            return;
        }
        nodes.add(node.get());
        ore.ifPresent(ores::add);
    }

    private static Optional<String> blockIfPresent(String id) {
        return Optional.ofNullable(ResourceLocation.tryParse(id)).filter(BuiltInRegistries.BLOCK::containsKey).map(ResourceLocation::toString);
    }

    /**
     * Replaces Oritech's own nodes and ores in its node features with the unified blocks.
     */
    public static boolean rewriteConfigured(JsonElement json) {
        if (!isEnabled() || !(json instanceof JsonObject feature) || !(feature.get("type") instanceof JsonPrimitive type)
                || !type.getAsString().equals(FEATURE_TYPE) || !(feature.get("config") instanceof JsonObject config)) {
            return false;
        }
        Map<String, String> nodes = nodeReplacements();
        boolean changed = false;
        for (String key : List.of("nodeOres", "boulderOres")) {
            if (!(config.get(key) instanceof JsonArray blocks)) {
                continue;
            }
            for (int i = 0; i < blocks.size(); i++) {
                if (!(blocks.get(i) instanceof JsonPrimitive primitive) || !primitive.isString()) {
                    continue;
                }
                String id = primitive.getAsString();
                Optional<String> target = Optional.ofNullable(nodes.get(id)).or(() -> Optional.ofNullable(ResourceLocation.tryParse(id))
                        .flatMap(OreGenerationIndex.get()::getReplacement).map(ResourceLocation::toString));
                if (target.isPresent()) {
                    blocks.set(i, new JsonPrimitive(target.get()));
                    changed = true;
                }
            }
        }
        return changed;
    }

    /**
     * Makes Oritech's node features rarer, so the Universal Materials groups keep the total amount about the same.
     */
    public static boolean rewritePlaced(ResourceLocation id, JsonElement json) {
        if (!isEnabled() || !id.getNamespace().equals(OritechRecipes.MOD_ID) || !(json instanceof JsonObject placed)
                || !(placed.get("feature") instanceof JsonPrimitive feature) || !feature.getAsString().startsWith(OritechRecipes.MOD_ID + ":resource_node")
                || !(placed.get("placement") instanceof JsonArray placement)) {
            return false;
        }
        for (JsonElement modifier : placement) {
            if (modifier instanceof JsonObject object && object.get("type") instanceof JsonPrimitive type
                    && type.getAsString().equals("minecraft:rarity_filter") && object.get("chance") instanceof JsonPrimitive chance) {
                object.addProperty("chance", chance.getAsInt() * ORITECH_RARITY_MULTIPLIER);
                return true;
            }
        }
        return false;
    }

    private static Map<String, String> nodeReplacements() {
        Map<String, String> replacements = new HashMap<>();
        for (Material material : Material.all()) {
            ResourceLocation node = UniMatsContent.id(material, TagPrefix.RESOURCE_NODE);
            if (!BuiltInRegistries.BLOCK.containsKey(node)) {
                continue;
            }
            material.getAliases(TagPrefix.RESOURCE_NODE).forEach(alias -> replacements.put(alias.toString(), node.toString()));
        }
        return replacements;
    }

    private record Group(String name, int chance, float nodeOreChance, String overlay, List<String> materials, List<String> fallbacks) {
    }
}
