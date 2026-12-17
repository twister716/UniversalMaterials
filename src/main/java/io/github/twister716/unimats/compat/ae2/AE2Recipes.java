package io.github.twister716.unimats.compat.ae2;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class AE2Recipes {
    public static final String MOD_ID = "ae2";
    private static final String INSCRIBER = MOD_ID + ":inscriber";

    private final Map<ResourceLocation, JsonElement> recipes;
    private final UnificationMap map;
    private final Set<String> existing = new HashSet<>();
    private int count;

    private AE2Recipes(Map<ResourceLocation, JsonElement> recipes, UnificationMap map) {
        this.recipes = recipes;
        this.map = map;
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        AE2Recipes generator = new AE2Recipes(recipes, map);
        recipes.values().forEach(generator::collectExisting);
        targets.forEach(generator::addMaterial);
        UniMats.LOGGER.debug("AE2: generated {} inscriber recipes", generator.count);
    }

    private void addMaterial(Material material, Map<TagPrefix, Item> items) {
        Item dust = items.get(TagPrefix.DUST);
        if (dust == null) {
            return;
        }
        for (TagPrefix solid : new TagPrefix[]{TagPrefix.INGOT, TagPrefix.GEM}) {
            if (items.containsKey(solid)) {
                inscribe(material, solid, dust, 1);
            }
        }
        if (material.hasOre()) {
            inscribe(material, TagPrefix.ORE, dust, 2);
            if (items.containsKey(TagPrefix.RAW)) {
                inscribe(material, TagPrefix.RAW, dust, 1);
            }
        }
    }

    private void inscribe(Material material, TagPrefix input, Item output, int amount) {
        String tag = input.tagId(material).toString();
        if (!existing.add(tag)) {
            return;
        }
        JsonObject ingredients = new JsonObject();
        ingredients.add("middle", RecipeJson.tag(tag));
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", INSCRIBER);
        recipe.add("ingredients", ingredients);
        recipe.addProperty("mode", "inscribe");
        recipe.add("result", RecipeJson.stack(output, amount));
        recipes.put(RecipeJson.recipeId(INSCRIBER, material.getName(), "from_" + input.getId().getPath()), recipe);
        count++;
    }

    private void collectExisting(JsonElement element) {
        if (!(element instanceof JsonObject recipe) || !(recipe.get("type") instanceof JsonPrimitive type)
                || !type.getAsString().equals(INSCRIBER) || !(recipe.get("ingredients") instanceof JsonObject ingredients)
                || ingredients.has("top") || ingredients.has("bottom")) {
            return;
        }
        RecipeJson.inputTag(ingredients.get("middle"), map).ifPresent(existing::add);
    }
}
