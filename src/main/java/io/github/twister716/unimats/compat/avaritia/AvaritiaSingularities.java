package io.github.twister716.unimats.compat.avaritia;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialGroup;
import io.github.twister716.unimats.api.material.MaterialGroups;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.config.UniMatsConfig;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class AvaritiaSingularities {
    public static final String MOD_ID = "avaritia";
    private static final ResourceLocation MEKANISM_COMPRESSOR = UniMats.id("avaritia_integration", "compressor");
    private static final int TIME_COST = 240;
    private static final int TABLE_SLOTS = 81;
    private static final ResourceLocation ETERNAL_SINGULARITY = UniMats.id(MOD_ID, "eternal_singularity");
    private static final ResourceLocation INFINITY_CATALYST = UniMats.id(MOD_ID, "infinity_catalyst");
    private static final List<TagPrefix> SOURCES = List.of(TagPrefix.INGOT, TagPrefix.GEM, TagPrefix.DUST, TagPrefix.BLOCK);
    private static final Map<String, String> BUILT_IN = Map.ofEntries(
            Map.entry("aluminum", "c:ingots/aluminum"), Map.entry("bronze", "c:ingots/bronze"),
            Map.entry("electrum", "c:ingots/electrum"), Map.entry("invar", "c:ingots/invar"),
            Map.entry("lead", "c:ingots/lead"), Map.entry("nickel", "c:ingots/nickel"),
            Map.entry("osmium", "c:ingots/osmium"), Map.entry("platinum", "c:ingots/platinum"),
            Map.entry("refined_obsidian", "c:ingots/refined_obsidian"), Map.entry("silver", "c:ingots/silver"),
            Map.entry("steel", "c:ingots/steel"), Map.entry("tin", "c:ingots/tin"), Map.entry("uranium", "c:ingots/uranium"),
            Map.entry("amethyst_shard", "minecraft:amethyst_shard"), Map.entry("blue_ice", "minecraft:blue_ice"),
            Map.entry("coal", "minecraft:coal"), Map.entry("copper", "minecraft:copper_ingot"),
            Map.entry("diamond", "minecraft:diamond"), Map.entry("emerald", "minecraft:emerald"),
            Map.entry("glowstone", "minecraft:glowstone_dust"), Map.entry("gold", "minecraft:gold_ingot"),
            Map.entry("iron", "minecraft:iron_ingot"), Map.entry("lapis_lazuli", "minecraft:lapis_lazuli"),
            Map.entry("netherite", "minecraft:netherite_ingot"), Map.entry("obsidian", "minecraft:obsidian"),
            Map.entry("quartz", "minecraft:quartz"), Map.entry("redstone", "minecraft:redstone")
    );

    private AvaritiaSingularities() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static boolean includes(MaterialGroup group) {
        if (group == MaterialGroups.AVARITIA) {
            return false;
        }
        return switch (UniMatsConfig.get().getAvaritiaSingularities()) {
            case OFF -> false;
            case NORMAL -> !group.isModGroup();
            case HARD -> true;
        };
    }

    /**
     * Whether the material goes into its group singularity, through Avaritia's own singularity or a Universal Materials one.
     */
    public static boolean isMember(Material material) {
        return isLoaded() && includes(material.getGroup()) && isEnabled(material)
                && UniMatsContent.isAvailable(material) && getSource(material).isPresent();
    }

    public static boolean isEnabled(Material material) {
        return material.canHaveSingularity() && material.getGroup() != MaterialGroups.AVARITIA
                && UniMatsConfig.get().isSingularityEnabled(material.getName());
    }

    /**
     * Whether Universal Materials adds a singularity item, which happens only when Avaritia has none for the material.
     */
    public static boolean hasSingularity(Material material) {
        return isMember(material) && getBuiltIn(material).isEmpty();
    }

    /**
     * The form compressed into a material singularity: an item from Minecraft or another mod first, then a Universal Materials item.
     */
    public static Optional<TagPrefix> getSource(Material material) {
        for (TagPrefix prefix : SOURCES) {
            Optional<ResourceLocation> existing = material.getExistingItem(prefix);
            if (existing.isPresent() && isAvailable(existing.get())) {
                return Optional.of(prefix);
            }
        }
        for (TagPrefix prefix : SOURCES) {
            if (material.getPrefixes().contains(prefix) && material.getExistingItem(prefix).isEmpty()
                    && UniMatsContent.shouldRegister(material, prefix)) {
                return Optional.of(prefix);
            }
        }
        return Optional.empty();
    }

    /**
     * The Avaritia singularity made from the same item as this material, if Avaritia has one.
     */
    public static Optional<ResourceLocation> getBuiltIn(Material material) {
        Optional<TagPrefix> source = getSource(material);
        if (source.isEmpty()) {
            return Optional.empty();
        }
        String tag = source.get().tagId(material).toString();
        String item = material.getExistingItem(source.get()).map(ResourceLocation::toString).orElse("");
        return BUILT_IN.entrySet().stream()
                .filter(entry -> entry.getValue().equals(tag) || entry.getValue().equals(item))
                .map(entry -> UniMats.id(MOD_ID, entry.getKey()))
                .findFirst();
    }

    private static boolean isAvailable(ResourceLocation item) {
        return item.getNamespace().equals("minecraft") || Platform.INSTANCE.isModLoaded(item.getNamespace());
    }

    public static final ResourceLocation SINGULARITY_TAB = UniMats.id(MOD_ID, "avaritia_singularity_group");

    /**
     * The item compressed into a material singularity, shown while Shift is held.
     */
    public static Optional<ResourceLocation> getSourceItem(Material material) {
        return getSource(material).flatMap(prefix -> material.getExistingItem(prefix)
                .or(() -> UniMatsContent.getItem(material, prefix).map(BuiltInRegistries.ITEM::getKey)));
    }

    public static ResourceLocation groupSingularityId(MaterialGroup group) {
        return UniMats.id(group.getId().getPath() + "_singularity");
    }

    public static void generateRecipes(Map<ResourceLocation, JsonElement> recipes, ResourceManager resourceManager, UnificationMap map) {
        if (UniMatsConfig.get().getAvaritiaSingularities() == UniMatsConfig.SingularityMode.OFF) {
            return;
        }
        Map<Material, Map<TagPrefix, Item>> targets = new LinkedHashMap<>();
        UniMatsContent.forEachUnificationTarget((material, prefix, item) ->
                targets.computeIfAbsent(material, key -> new LinkedHashMap<>()).put(prefix, item));

        Map<MaterialGroup, JsonArray> byGroup = new LinkedHashMap<>();
        Set<String> assigned = new HashSet<>();
        int count = 0;
        for (Material material : Material.all()) {
            if (!isMember(material)) {
                continue;
            }
            Optional<ResourceLocation> builtIn = getBuiltIn(material);
            if (builtIn.isPresent()) {
                assigned.add(builtIn.get().toString());
                byGroup.computeIfAbsent(material.getGroup(), key -> new JsonArray()).add(avaritiaSingularity(builtIn.get().toString()));
                continue;
            }
            Map<TagPrefix, Item> items = targets.getOrDefault(material, Map.of());
            Item singularity = items.get(TagPrefix.SINGULARITY);
            TagPrefix source = getSource(material).orElseThrow();
            if (singularity == null || !items.containsKey(source)) {
                continue;
            }
            JsonObject ingredient = new JsonObject();
            if (source == TagPrefix.BLOCK) {
                ingredient.addProperty("item", BuiltInRegistries.ITEM.getKey(items.get(source)).toString());
            } else {
                ingredient.addProperty("tag", source.tagId(material).toString());
            }
            recipes.put(UniMats.id("avaritia/singularity/" + material.getName()), compressor(ingredient, singularity, material.getSingularityCost()));
            if (BuiltInRegistries.RECIPE_SERIALIZER.containsKey(MEKANISM_COMPRESSOR)) {
                JsonObject input = ingredient.deepCopy();
                input.addProperty("count", material.getSingularityCost());
                JsonObject mekanism = new JsonObject();
                mekanism.addProperty("type", MEKANISM_COMPRESSOR.toString());
                mekanism.add("input", input);
                mekanism.add("output", stack(singularity));
                recipes.put(UniMats.id("avaritia/singularity_compressor/" + material.getName()), mekanism);
            }
            byGroup.computeIfAbsent(material.getGroup(), key -> new JsonArray()).add(item(singularity));
            count++;
        }

        JsonArray eternal = new JsonArray();
        for (Map.Entry<MaterialGroup, JsonArray> entry : byGroup.entrySet()) {
            Optional<Item> result = UniMatsContent.getGroupSingularity(entry.getKey());
            if (result.isEmpty()) {
                continue;
            }
            JsonArray ingredients = entry.getValue();
            if (ingredients.size() > TABLE_SLOTS) {
                UniMats.LOGGER.warn("{} has {} singularities, only the first {} fit in the Extreme Crafting Table",
                        entry.getKey(), ingredients.size(), TABLE_SLOTS);
                JsonArray trimmed = new JsonArray();
                for (int i = 0; i < TABLE_SLOTS; i++) {
                    trimmed.add(ingredients.get(i));
                }
                ingredients = trimmed;
            }
            recipes.put(UniMats.id("avaritia/group_singularity/" + entry.getKey().getId().getPath()), table(ingredients, stack(result.get())));
            eternal.add(item(result.get()));
            count++;
        }

        for (String singularity : enabledSingularities(resourceManager, map)) {
            if (!assigned.contains(singularity)) {
                eternal.add(avaritiaSingularity(singularity));
            }
        }
        if (eternal.size() <= TABLE_SLOTS) {
            JsonObject result = new JsonObject();
            result.addProperty("count", 1);
            result.addProperty("id", ETERNAL_SINGULARITY.toString());
            recipes.put(ETERNAL_SINGULARITY, table(eternal, result));
        } else {
            UniMats.LOGGER.warn("Eternal Singularity would need {} items, keeping Avaritia's recipe", eternal.size());
        }
        recipes.remove(INFINITY_CATALYST);
        UniMats.LOGGER.debug("Generated {} Avaritia singularity recipes", count);
    }

    /**
     * Reads every singularity Avaritia will load, skipping those whose "tag is not empty" conditions fail.
     */
    private static List<String> enabledSingularities(ResourceManager resourceManager, UnificationMap map) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> entry
                : resourceManager.listResources("singularities", location -> location.getPath().endsWith(".json")).entrySet()) {
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                if (!(json instanceof JsonObject object) || !conditionsMet(object, map)) {
                    continue;
                }
                String path = entry.getKey().getPath();
                String name = path.substring("singularities/".length(), path.length() - ".json".length());
                result.add(object.get("name") instanceof JsonPrimitive id ? id.getAsString() : entry.getKey().getNamespace() + ":" + name);
            } catch (IOException | RuntimeException e) {
                UniMats.LOGGER.warn("Failed to read singularity {}", entry.getKey(), e);
            }
        }
        return result;
    }

    private static boolean conditionsMet(JsonObject json, UnificationMap map) {
        if (!(json.get("neoforge:conditions") instanceof JsonArray conditions)) {
            return true;
        }
        for (JsonElement element : conditions) {
            if (!(element instanceof JsonObject condition) || !(condition.get("type") instanceof JsonPrimitive type)) {
                continue;
            }
            if (type.getAsString().equals("neoforge:false")) {
                return false;
            }
            if (type.getAsString().equals("neoforge:not") && condition.get("value") instanceof JsonObject value
                    && value.get("tag") instanceof JsonPrimitive tag && map.getTargetForTag(UniMats.parse(tag.getAsString())).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static JsonObject compressor(JsonObject ingredient, Item result, int count) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", MOD_ID + ":compressor");
        recipe.add("ingredient", ingredient);
        recipe.addProperty("inputCount", count);
        recipe.add("result", stack(result));
        recipe.addProperty("timeCost", TIME_COST);
        return recipe;
    }

    private static JsonObject table(JsonArray ingredients, JsonObject result) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", MOD_ID + ":shapeless_table");
        recipe.add("ingredients", ingredients);
        recipe.add("result", result);
        recipe.addProperty("tier", 4);
        return recipe;
    }

    private static JsonObject avaritiaSingularity(String id) {
        JsonObject components = new JsonObject();
        components.addProperty(MOD_ID + ":singularity_id", id);
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("type", "neoforge:components");
        ingredient.addProperty("items", MOD_ID + ":singularity");
        ingredient.add("components", components);
        return ingredient;
    }

    private static JsonObject item(Item item) {
        JsonObject json = new JsonObject();
        json.addProperty("item", BuiltInRegistries.ITEM.getKey(item).toString());
        return json;
    }

    private static JsonObject stack(Item item) {
        JsonObject json = new JsonObject();
        json.addProperty("count", 1);
        json.addProperty("id", BuiltInRegistries.ITEM.getKey(item).toString());
        return json;
    }
}
