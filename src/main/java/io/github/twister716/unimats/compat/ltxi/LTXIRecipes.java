package io.github.twister716.unimats.compat.ltxi;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.Alloys;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class LTXIRecipes {
    public static final String MOD_ID = "ltxi";
    private static final String GRINDING = MOD_ID + ":grinding";
    private static final String MATERIAL_FUSING = MOD_ID + ":material_fusing";
    private static final int PEBBLES_PER_ORE = 3;
    private static final int PEBBLES_PER_RAW = 2;

    private LTXIRecipes() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                UnificationMap map) {
        Set<String> grinding = inputTags(recipes, GRINDING, map);
        Set<String> smelting = RecipeJson.inputTags(recipes, "minecraft:smelting", "ingredient", map);
        Set<String> blasting = RecipeJson.inputTags(recipes, "minecraft:blasting", "ingredient", map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            String path = "ltxi/" + material.getName() + "/";

            Item pebbles = items.get(TagPrefix.ORE_PEBBLES);
            Item ingot = items.get(TagPrefix.INGOT);
            if (pebbles != null && ingot != null) {
                String pebbleTag = TagPrefix.ORE_PEBBLES.tagId(material).toString();
                count += grind(recipes, grinding, path + "ore_pebbles/from_ore", TagPrefix.ORE.tagId(material).toString(), pebbles, PEBBLES_PER_ORE);
                count += grind(recipes, grinding, path + "ore_pebbles/from_raw", TagPrefix.RAW.tagId(material).toString(), pebbles, PEBBLES_PER_RAW);
                if (!smelting.contains(pebbleTag)) {
                    recipes.put(UniMats.id(path + "ingot/smelting_ore_pebbles"), cooking("minecraft:smelting", pebbleTag, ingot, 200));
                    count++;
                }
                if (!blasting.contains(pebbleTag)) {
                    recipes.put(UniMats.id(path + "ingot/blasting_ore_pebbles"), cooking("minecraft:blasting", pebbleTag, ingot, 100));
                    count++;
                }
            }

            Item dust = items.get(TagPrefix.DUST);
            TagPrefix source = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
            if (dust != null && source != null) {
                count += grind(recipes, grinding, path + "dust/from_" + source.getId().getPath(), source.tagId(material).toString(), dust, 1);
            }
        }
        count += fuseAlloys(recipes, targets, map);
        UniMats.LOGGER.debug("Generated {} LTX Industries recipes", count);
    }

    private static int grind(Map<ResourceLocation, JsonElement> recipes, Set<String> existing, String id, String inputTag, Item output, int amount) {
        if (!existing.add(inputTag)) {
            return 0;
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", GRINDING);
        recipe.add("ingredients", single(RecipeJson.tag(inputTag, 1)));
        recipe.add("item_results", single(RecipeJson.stack(output, amount)));
        recipes.put(UniMats.id(id), recipe);
        return 1;
    }

    private static int fuseAlloys(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<Item> existing = new HashSet<>();
        recipes.values().forEach(recipe -> {
            if (RecipeJson.isType(recipe, MATERIAL_FUSING) && recipe.getAsJsonObject().get("item_results") instanceof JsonArray results) {
                results.forEach(result -> {
                    if (result instanceof JsonObject stack && stack.get("id") instanceof JsonPrimitive id) {
                        Optional.ofNullable(ResourceLocation.tryParse(id.getAsString())).flatMap(BuiltInRegistries.ITEM::getOptional)
                                .ifPresent(item -> existing.add(map.getTarget(item).orElse(item)));
                    }
                });
            }
        });
        int count = 0;
        for (Alloys.Alloy alloy : Alloys.ALL) {
            Item ingot = Material.get(UniMats.id(alloy.output()))
                    .map(material -> targets.getOrDefault(material, Map.of()).get(TagPrefix.INGOT))
                    .orElse(null);
            if (ingot == null || RecipeJson.isForeign(ingot) || existing.contains(ingot)) {
                continue;
            }
            for (int variant = 0; variant < alloy.variants().size(); variant++) {
                JsonArray ingredients = new JsonArray();
                alloy.variants().get(variant).forEach((tag, amount) -> ingredients.add(RecipeJson.tag(tag, amount)));
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", MATERIAL_FUSING);
                recipe.add("ingredients", ingredients);
                recipe.add("item_results", single(RecipeJson.stack(ingot, alloy.count())));
                recipes.put(UniMats.id("ltxi/" + alloy.output() + "/ingot/material_fusing" + (variant == 0 ? "" : "_" + variant)), recipe);
                count++;
            }
        }
        return count;
    }

    private static JsonObject cooking(String type, String inputTag, Item output, int time) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", type);
        recipe.addProperty("category", "misc");
        recipe.addProperty("cookingtime", time);
        recipe.addProperty("experience", 0.5F);
        recipe.add("ingredient", RecipeJson.tag(inputTag));
        recipe.add("result", RecipeJson.stack(output, 1));
        return recipe;
    }

    private static JsonArray single(JsonObject element) {
        JsonArray array = new JsonArray();
        array.add(element);
        return array;
    }

    private static Set<String> inputTags(Map<ResourceLocation, JsonElement> recipes, String type, UnificationMap map) {
        Set<String> tags = new HashSet<>();
        for (JsonElement recipe : recipes.values()) {
            if (RecipeJson.isType(recipe, type) && recipe.getAsJsonObject().get("ingredients") instanceof JsonArray ingredients
                    && ingredients.size() == 1) {
                RecipeJson.inputTag(ingredients.get(0), map).ifPresent(tags::add);
            }
        }
        return tags;
    }
}
