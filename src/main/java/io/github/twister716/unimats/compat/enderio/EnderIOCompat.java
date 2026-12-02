package io.github.twister716.unimats.compat.enderio;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.GrindingBall;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialGroups;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.Alloys;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class EnderIOCompat {
    public static final String MOD_ID = "enderio";
    private static final int BALLS_PER_CRAFT = 24;
    private static final String SAG_MILLING = MOD_ID + ":sag_milling";
    private static final String ALLOY_SMELTING = MOD_ID + ":alloy_smelting";
    private static final int SAG_ENERGY = 2400;
    private static final int ALLOY_ENERGY = 3200;
    private static final ResourceLocation COBBLESTONE = UniMats.id("minecraft", "cobblestone");
    private static final ResourceLocation PEARL_MILLING = UniMats.id(MOD_ID, "sag_milling/ender_pearl");
    private static final ResourceLocation PEARL_SMELTING = UniMats.id(MOD_ID, "alloy_smelting/ender_pearl");

    private EnderIOCompat() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static JsonObject grindingBallValues(GrindingBall ball) {
        JsonObject values = new JsonObject();
        values.addProperty("BonusMultiplier", ball.bonusMultiplier());
        values.addProperty("Durability", ball.durability());
        values.addProperty("OutputMultiplier", ball.outputMultiplier());
        values.addProperty("PowerUse", ball.powerUse());
        return values;
    }

    private static void pearlDust(Map<ResourceLocation, JsonElement> recipes) {
        if (recipes.get(PEARL_MILLING) instanceof JsonObject milling && milling.get("outputs") instanceof JsonArray outputs) {
            outputs.forEach(output -> {
                if (output instanceof JsonObject object && object.get("item") instanceof JsonObject item) {
                    item.addProperty("count", 1);
                }
            });
        }
        if (recipes.get(PEARL_SMELTING) instanceof JsonObject smelting && smelting.get("inputs") instanceof JsonArray inputs) {
            inputs.forEach(input -> {
                if (input instanceof JsonObject object) {
                    object.addProperty("count", 1);
                }
            });
        }
    }

    public static void generateRecipes(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                       UnificationMap map) {
        pearlDust(recipes);
        sagMilling(recipes, targets, map);
        alloySmelting(recipes, targets, map);
        int count = 0;
        Set<String> crafted = craftingResults(recipes);
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Item ball = entry.getValue().get(TagPrefix.GRINDING_BALL);
            if (ball == null || !entry.getValue().containsKey(TagPrefix.INGOT)
                    || !BuiltInRegistries.ITEM.getKey(ball).getNamespace().equals(UniMats.MOD_ID)) {
                continue;
            }
            if (crafted.contains(BuiltInRegistries.ITEM.getKey(ball).toString())
                    || material.getAliases(TagPrefix.GRINDING_BALL).stream().anyMatch(alias -> crafted.contains(alias.toString()))) {
                continue;
            }
            JsonObject key = new JsonObject();
            key.add("I", RecipeJson.tag(TagPrefix.INGOT.tagId(material).toString()));
            JsonArray pattern = new JsonArray();
            pattern.add(" I ");
            pattern.add("III");
            pattern.add(" I ");
            JsonObject result = RecipeJson.stack(ball, material.getGroup() == MaterialGroups.AVARITIA ? 1 : BALLS_PER_CRAFT);
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            recipe.addProperty("category", "misc");
            recipe.add("key", key);
            recipe.add("pattern", pattern);
            recipe.add("result", result);
            recipes.put(UniMats.id("enderio/" + material.getName() + "_grinding_ball"), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Generated {} Ender IO grinding ball recipes", count);
    }

    private static Set<String> craftingResults(Map<ResourceLocation, JsonElement> recipes) {
        Set<String> results = new HashSet<>();
        for (JsonElement element : recipes.values()) {
            if (element instanceof JsonObject recipe && recipe.get("type") instanceof JsonPrimitive type
                    && type.getAsString().startsWith("minecraft:crafting")
                    && recipe.get("result") instanceof JsonObject result && result.get("id") instanceof JsonPrimitive id) {
                results.add(id.getAsString());
            }
        }
        return results;
    }

    private static void sagMilling(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = RecipeJson.inputTags(recipes, SAG_MILLING, "input", map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            if (dust == null) {
                continue;
            }
            TagPrefix solid = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
            if (solid != null && existing.add(solid.tagId(material).toString())) {
                JsonObject recipe = sag(solid.tagId(material).toString(), output(dust, 1.0F));
                recipe.addProperty("bonus", "none");
                recipes.put(UniMats.id("enderio/sag_milling/" + material.getName() + "_from_" + solid.getId().getPath()), recipe);
                count++;
            }
            Item raw = items.get(TagPrefix.RAW);
            if (!material.hasOre() || raw == null) {
                continue;
            }
            if (existing.add(TagPrefix.ORE.tagId(material).toString())) {
                recipes.put(UniMats.id("enderio/sag_milling/" + material.getName() + "_from_ore"), sag(TagPrefix.ORE.tagId(material).toString(),
                        output(raw, 1.0F), output(raw, 0.33F), output(BuiltInRegistries.ITEM.get(COBBLESTONE), 0.15F)));
                count++;
            }
            if (existing.add(TagPrefix.RAW.tagId(material).toString())) {
                List<JsonObject> outputs = new ArrayList<>(List.of(output(dust, 1.0F), output(dust, 0.8F)));
                material.getByproducts().stream().findFirst()
                        .map(other -> targets.getOrDefault(other, Map.of()).get(TagPrefix.DUST))
                        .ifPresent(byproduct -> outputs.add(output(byproduct, 0.2F)));
                recipes.put(UniMats.id("enderio/sag_milling/" + material.getName() + "_from_raw"),
                        sag(TagPrefix.RAW.tagId(material).toString(), outputs.toArray(JsonObject[]::new)));
                count++;
            }
        }
        UniMats.LOGGER.debug("Generated {} Ender IO SAG milling recipes", count);
    }

    private static void alloySmelting(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<Item> existing = new HashSet<>();
        recipes.values().forEach(element -> {
            if (element instanceof JsonObject recipe && recipe.get("type") instanceof JsonPrimitive type
                    && type.getAsString().equals(ALLOY_SMELTING) && recipe.get("output") instanceof JsonObject output
                    && output.get("id") instanceof JsonPrimitive id) {
                Optional.ofNullable(ResourceLocation.tryParse(id.getAsString())).flatMap(BuiltInRegistries.ITEM::getOptional)
                        .ifPresent(item -> existing.add(map.getTarget(item).orElse(item)));
            }
        });
        int count = 0;
        for (Alloys.Alloy alloy : Alloys.all(recipes, targets, map)) {
            Optional<Material> material = Material.get(UniMats.id(alloy.output()));
            Item ingot = material.map(found -> targets.getOrDefault(found, Map.of()).get(TagPrefix.INGOT)).orElse(null);
            if (ingot == null || existing.contains(ingot)) {
                continue;
            }
            for (int variant = 0; variant < alloy.variants().size(); variant++) {
                JsonArray inputs = new JsonArray();
                alloy.variants().get(variant).forEach((key, amount) -> inputs.add(Alloys.ingredient(key, amount)));
                JsonObject output = RecipeJson.stack(ingot, alloy.count());
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", ALLOY_SMELTING);
                recipe.addProperty("energy", ALLOY_ENERGY);
                recipe.addProperty("experience", 0.3F);
                recipe.add("inputs", inputs);
                recipe.add("output", output);
                recipes.put(UniMats.id("enderio/alloy_smelting/" + alloy.output() + (variant == 0 ? "" : "_" + variant)), recipe);
                count++;
            }
        }
        UniMats.LOGGER.debug("Generated {} Ender IO alloy smelting recipes", count);
    }

    private static JsonObject sag(String input, JsonObject... outputs) {
        JsonObject ingredient = RecipeJson.tag(input);
        JsonArray array = new JsonArray();
        for (JsonObject output : outputs) {
            array.add(output);
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", SAG_MILLING);
        recipe.addProperty("energy", SAG_ENERGY);
        recipe.add("input", ingredient);
        recipe.add("outputs", array);
        return recipe;
    }

    private static JsonObject output(Item item, float chance) {
        JsonObject stack = RecipeJson.stack(item, 1);
        JsonObject output = new JsonObject();
        if (chance < 1.0F) {
            output.addProperty("chance", chance);
        }
        output.add("item", stack);
        return output;
    }
}
