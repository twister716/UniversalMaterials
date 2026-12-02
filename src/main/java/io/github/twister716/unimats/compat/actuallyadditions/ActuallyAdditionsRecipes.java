package io.github.twister716.unimats.compat.actuallyadditions;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.OreGeneration;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ActuallyAdditionsRecipes {
    public static final String MOD_ID = "actuallyadditions";
    private static final String CRUSHING = MOD_ID + ":crushing";
    private static final String MINING_LENS = MOD_ID + ":mining_lens";
    private static final String EMPOWERING = MOD_ID + ":empowering";
    private static final float BYPRODUCT_CHANCE = 0.2F;
    private static final float EXTRA_DUST_CHANCE = 0.5F;
    private static final int WEIGHT_PER_BLOCK = 40;
    private static final int MAX_WEIGHT = 5000;
    private static final Map<TagPrefix, String> GROUNDS = new LinkedHashMap<>();
    private static final List<TagPrefix> EMPOWERED_PREFIXES = List.of(
            TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE);

    static {
        GROUNDS.put(TagPrefix.ORE, MOD_ID + ":stone_ore_replaceables");
        GROUNDS.put(TagPrefix.DEEPSLATE_ORE, MOD_ID + ":deepslate_ore_replaceables");
        GROUNDS.put(TagPrefix.NETHERRACK_ORE, "c:ore_bearing_ground/netherrack");
        GROUNDS.put(TagPrefix.END_STONE_ORE, "c:end_stones");
    }

    private ActuallyAdditionsRecipes() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        int crushing = crushing(recipes, targets, map);
        int lenses = miningLens(recipes, targets, map);
        int empowering = empowering(recipes, targets);
        UniMats.LOGGER.debug("Actually Additions: generated {} crushing, {} mining lens and {} empowering recipes",
                crushing, lenses, empowering);
    }

    private static int crushing(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = RecipeJson.inputTags(recipes, CRUSHING, "ingredient", map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            Item raw = items.get(TagPrefix.RAW);
            if (material.hasOre() && raw != null && existing.add(TagPrefix.ORE.tagId(material).toString())) {
                List<JsonObject> outputs = new ArrayList<>(List.of(output(raw, 2, 1.0F)));
                byproduct(material, targets).ifPresent(item -> outputs.add(output(item, 1, BYPRODUCT_CHANCE)));
                count += put(recipes, material, "ore", crush(TagPrefix.ORE.tagId(material).toString(), outputs));
            }
            if (dust == null) {
                continue;
            }
            if (raw != null && existing.add(TagPrefix.RAW.tagId(material).toString())) {
                count += put(recipes, material, "raw", crush(TagPrefix.RAW.tagId(material).toString(),
                        List.of(output(dust, 1, 1.0F), output(dust, 1, EXTRA_DUST_CHANCE))));
            }
            TagPrefix solid = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
            if (solid != null && existing.add(solid.tagId(material).toString())) {
                count += put(recipes, material, solid.getId().getPath(), crush(solid.tagId(material).toString(), List.of(output(dust, 1, 1.0F))));
            }
        }
        return count;
    }

    private static Optional<Item> byproduct(Material material, Map<Material, Map<TagPrefix, Item>> targets) {
        return material.getByproducts().stream().findFirst()
                .map(other -> targets.getOrDefault(other, Map.of()))
                .flatMap(items -> Optional.ofNullable(items.getOrDefault(TagPrefix.RAW, items.get(TagPrefix.DUST))));
    }

    private static int put(Map<ResourceLocation, JsonElement> recipes, Material material, String source, JsonObject recipe) {
        recipes.put(UniMats.id(MOD_ID + "/crushing/" + material.getName() + "_from_" + source), recipe);
        return 1;
    }

    private static JsonObject crush(String tag, List<JsonObject> outputs) {
        JsonArray result = new JsonArray();
        outputs.forEach(result::add);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", CRUSHING);
        recipe.add("ingredient", RecipeJson.tag(tag));
        recipe.add("result", result);
        return recipe;
    }

    private static JsonObject output(Item item, int count, float chance) {
        JsonObject output = new JsonObject();
        if (chance < 1.0F) {
            output.addProperty("chance", chance);
        }
        output.add("result", RecipeJson.stack(item, count));
        return output;
    }

    private static int miningLens(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<Item> existing = new HashSet<>();
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, MINING_LENS) && element.getAsJsonObject().get("result") instanceof JsonObject result) {
                resultItem(result).ifPresent(item -> {
                    existing.add(item);
                    map.getTarget(item).ifPresent(existing::add);
                });
            }
        }
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            OreGeneration generation = material.getOreGeneration();
            int weight = Math.max(1, Math.min(MAX_WEIGHT, generation.veinSize() * generation.veinsPerChunk() * WEIGHT_PER_BLOCK));
            for (Map.Entry<TagPrefix, String> ground : GROUNDS.entrySet()) {
                Item ore = entry.getValue().get(ground.getKey());
                if (ore == null || !existing.add(ore)) {
                    continue;
                }
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", MINING_LENS);
                recipe.add("ingredient", RecipeJson.tag(ground.getValue()));
                recipe.add("result", RecipeJson.stack(ore, 1));
                recipe.addProperty("weight", weight);
                recipes.put(UniMats.id(MOD_ID + "/mining_lens/" + ground.getKey().getId().getPath() + "/" + material.getName()), recipe);
                count++;
            }
        }
        return count;
    }

    private static int empowering(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets) {
        Map<Item, Material> gems = new HashMap<>();
        targets.forEach((material, items) -> {
            Item gem = items.get(TagPrefix.GEM);
            if (gem != null) {
                gems.put(gem, material);
            }
        });
        Set<Item> produced = new HashSet<>();
        List<JsonObject> sources = new ArrayList<>();
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, EMPOWERING) && element.getAsJsonObject().get("result") instanceof JsonObject result) {
                resultItem(result).ifPresent(produced::add);
                sources.add(element.getAsJsonObject());
            }
        }
        int count = 0;
        for (JsonObject source : sources) {
            Material base = baseItem(source.get("base")).map(gems::get).orElse(null);
            Material empowered = source.get("result") instanceof JsonObject result ? resultItem(result).map(gems::get).orElse(null) : null;
            if (base == null || empowered == null) {
                continue;
            }
            Map<TagPrefix, Item> from = targets.get(base);
            Map<TagPrefix, Item> to = targets.get(empowered);
            for (TagPrefix prefix : EMPOWERED_PREFIXES) {
                Item part = to.get(prefix);
                if (!from.containsKey(prefix) || part == null || !produced.add(part)) {
                    continue;
                }
                JsonObject recipe = source.deepCopy();
                recipe.remove("neoforge:conditions");
                recipe.add("base", RecipeJson.tag(prefix.tagId(base).toString()));
                recipe.add("result", RecipeJson.stack(part, 1));
                recipes.put(UniMats.id(MOD_ID + "/empowering/" + empowered.getName() + "_" + prefix.getId().getPath()), recipe);
                count++;
            }
        }
        return count;
    }

    private static Optional<Item> baseItem(@Nullable JsonElement ingredient) {
        if (ingredient instanceof JsonObject object && object.get("item") instanceof JsonPrimitive id) {
            return item(id.getAsString());
        }
        return Optional.empty();
    }

    private static Optional<Item> resultItem(JsonObject result) {
        JsonElement id = result.has("id") ? result.get("id") : result.get("item");
        return id instanceof JsonPrimitive primitive ? item(primitive.getAsString()) : Optional.empty();
    }

    private static Optional<Item> item(String id) {
        return Optional.ofNullable(ResourceLocation.tryParse(id)).flatMap(BuiltInRegistries.ITEM::getOptional);
    }
}
