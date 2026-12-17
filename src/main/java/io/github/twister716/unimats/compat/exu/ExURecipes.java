package io.github.twister716.unimats.compat.exu;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

public final class ExURecipes {
    public static final String MOD_ID = "excessive_utilities";
    private static final String CRUSHER = MOD_ID + ":crusher";
    private static final float BYPRODUCT_CHANCE = 0.1F;
    private static final float EXTRA_DUST_CHANCE = 0.33F;

    private ExURecipes() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = RecipeJson.inputTags(recipes, CRUSHER, "ingredient", map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            Item raw = items.get(TagPrefix.RAW);
            if (material.hasOre() && raw != null && existing.add(TagPrefix.ORE.tagId(material).toString())) {
                Item byproduct = RecipeJson.byproduct(material, targets).orElse(null);
                count += put(recipes, material, "ore", crush(TagPrefix.ORE, material, raw, 2, byproduct, BYPRODUCT_CHANCE));
            }
            if (dust == null) {
                continue;
            }
            if (raw != null && existing.add(TagPrefix.RAW.tagId(material).toString())) {
                count += put(recipes, material, "raw", crush(TagPrefix.RAW, material, dust, 1, dust, EXTRA_DUST_CHANCE));
            }
            TagPrefix solid = RecipeJson.solidForm(items);
            if (solid != null && existing.add(solid.tagId(material).toString())) {
                count += put(recipes, material, solid.getId().getPath(), crush(solid, material, dust, 1, null, 0.0F));
            }
        }
        UniMats.LOGGER.debug("Excessive Utilities: generated {} crusher recipes", count);
    }

    private static JsonObject crush(TagPrefix input, Material material, Item output, int count, @Nullable Item secondary, float chance) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", CRUSHER);
        recipe.add("ingredient", RecipeJson.tag(input.tagId(material).toString()));
        recipe.add("primary_output", RecipeJson.stack(output, count));
        if (secondary != null) {
            recipe.add("secondary_output", RecipeJson.stack(secondary, 1));
            recipe.addProperty("secondary_chance", chance);
        }
        return recipe;
    }

    private static int put(Map<ResourceLocation, JsonElement> recipes, Material material, String source, JsonObject recipe) {
        recipes.put(RecipeJson.recipeId(CRUSHER, material.getName(), "from_" + source), recipe);
        return 1;
    }
}
