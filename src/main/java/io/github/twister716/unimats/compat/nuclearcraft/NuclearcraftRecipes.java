package io.github.twister716.unimats.compat.nuclearcraft;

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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class NuclearcraftRecipes {
    public static final String MOD_ID = "nuclearcraftneohaul";
    public static final String QMD_ID = "qmd";
    private static final String MANUFACTORY = MOD_ID + ":manufactory_recipe";
    private static final String PRESSURIZER = MOD_ID + ":pressurizer_recipe";
    private static final String ORE_LEACHER = QMD_ID + ":ore_leacher";
    private static final String MELTER = MOD_ID + ":melter_recipe";
    private static final String ALLOY_FURNACE = MOD_ID + ":alloy_furnace_recipe";
    private static final int ALLOY_INPUTS = 2;
    private static final int INGOT_FLUID = 144;
    private static final int ORE_DUSTS = 3;
    private static final int RAW_EXTRA_CHANCE = 33;
    private static final int[] BYPRODUCT_CHANCES = {60, 5};
    private static final int LEACHER_PRODUCTS = 3;
    private static final int ACID_AMOUNT = 16;
    private static final List<String> ACIDS = List.of("c:nitric_acid", "c:hydrochloric_acid", "c:sulfuric_acid");

    private NuclearcraftRecipes() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        int manufactory = manufactory(recipes, targets, map);
        int pressurizer = pressurizer(recipes, targets, map);
        int leacher = Platform.INSTANCE.isModLoaded(QMD_ID) ? oreLeacher(recipes, targets, map) : 0;
        int melter = melter(recipes, targets, map);
        int alloys = alloyFurnace(recipes, targets, map);
        UniMats.LOGGER.debug("Nuclearcraft: generated {} manufactory, {} pressurizer, {} ore leacher, {} melter and {} alloy furnace recipes",
                manufactory, pressurizer, leacher, melter, alloys);
    }

    private static int alloyFurnace(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        List<Alloys.Alloy> alloys = Alloys.all(recipes, targets, map);
        Set<Item> existing = new HashSet<>();
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, ALLOY_FURNACE) && element.getAsJsonObject().get("itemProducts") instanceof JsonArray products
                    && !products.isEmpty() && products.get(0) instanceof JsonObject product) {
                productItem(product.get("ingredient"), map).ifPresent(existing::add);
            }
        }
        int count = 0;
        for (Alloys.Alloy alloy : alloys) {
            Item ingot = Material.get(UniMats.id(alloy.output()))
                    .map(material -> targets.getOrDefault(material, Map.of()).get(TagPrefix.INGOT))
                    .orElse(null);
            if (ingot == null || !existing.add(ingot)) {
                continue;
            }
            Optional<Map<String, Integer>> twoInputs = alloy.variants().stream().filter(variant -> variant.size() == ALLOY_INPUTS).findFirst();
            if (twoInputs.isEmpty()) {
                continue;
            }
            JsonArray ingredients = new JsonArray();
            twoInputs.get().forEach((key, amount) -> {
                JsonObject ingredient = Alloys.ingredient(key, amount);
                ingredient.remove("count");
                JsonObject input = new JsonObject();
                input.addProperty("count", amount);
                input.add("ingredient", ingredient);
                ingredients.add(input);
            });
            JsonArray products = new JsonArray();
            products.add(product(ingot, alloy.count()));
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", ALLOY_FURNACE);
            recipe.add("itemIngredients", ingredients);
            recipe.add("itemProducts", products);
            recipe.addProperty("powerModifier", 1.0);
            recipe.addProperty("radiation", 0.0);
            recipe.addProperty("timeModifier", 1.0);
            recipes.put(UniMats.id(MOD_ID + "/alloy_furnace/" + alloy.output()), recipe);
            count++;
        }
        return count;
    }

    private static Optional<Item> productItem(@Nullable JsonElement ingredient, UnificationMap map) {
        if (!(ingredient instanceof JsonObject object)) {
            return Optional.empty();
        }
        if (object.get("tag") instanceof JsonPrimitive tag) {
            return Optional.ofNullable(ResourceLocation.tryParse(tag.getAsString())).flatMap(map::getTargetForTag);
        }
        if (object.get("item") instanceof JsonPrimitive id) {
            return Optional.ofNullable(ResourceLocation.tryParse(id.getAsString()))
                    .flatMap(BuiltInRegistries.ITEM::getOptional)
                    .map(item -> map.getTarget(item).orElse(item));
        }
        return Optional.empty();
    }

    private static int manufactory(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = inputTags(recipes, MANUFACTORY, map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            if (dust == null) {
                continue;
            }
            if (material.hasOre() && existing.add(TagPrefix.ORE.tagId(material).toString())) {
                count += put(recipes, "manufactory", material, "ore",
                        recipe(MANUFACTORY, TagPrefix.ORE.tagId(material).toString(), 1, List.of(product(dust, ORE_DUSTS))));
            }
            if (items.containsKey(TagPrefix.RAW) && existing.add(TagPrefix.RAW.tagId(material).toString())) {
                JsonObject product = product(dust, 2);
                product.addProperty("chancePercent", RAW_EXTRA_CHANCE);
                product.addProperty("minStackSize", 1);
                count += put(recipes, "manufactory", material, "raw",
                        recipe(MANUFACTORY, TagPrefix.RAW.tagId(material).toString(), 1, List.of(product)));
            }
            TagPrefix solid = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
            if (solid != null && existing.add(solid.tagId(material).toString())) {
                count += put(recipes, "manufactory", material, solid.getId().getPath(),
                        recipe(MANUFACTORY, solid.tagId(material).toString(), 1, List.of(product(dust, 1))));
            }
        }
        return count;
    }

    private static int pressurizer(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = inputTags(recipes, PRESSURIZER, map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item plate = items.get(TagPrefix.PLATE);
            if (plate != null && items.containsKey(TagPrefix.INGOT) && existing.add(TagPrefix.INGOT.tagId(material).toString())) {
                count += put(recipes, "pressurizer", material, "ingot",
                        recipe(PRESSURIZER, TagPrefix.INGOT.tagId(material).toString(), 1, List.of(product(plate, 1))));
            }
            Item gem = items.get(TagPrefix.GEM);
            if (gem != null && items.containsKey(TagPrefix.DUST) && existing.add(TagPrefix.DUST.tagId(material).toString())) {
                count += put(recipes, "pressurizer", material, "dust",
                        recipe(PRESSURIZER, TagPrefix.DUST.tagId(material).toString(), 1, List.of(product(gem, 1))));
            }
        }
        return count;
    }

    private static int oreLeacher(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = inputTags(recipes, ORE_LEACHER, map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Item dust = entry.getValue().get(TagPrefix.DUST);
            if (!material.hasOre() || dust == null || !existing.add(TagPrefix.ORE.tagId(material).toString())) {
                continue;
            }
            List<JsonObject> products = new ArrayList<>(List.of(product(dust, ORE_DUSTS)));
            List<Material> byproducts = material.getByproducts();
            for (int i = 0; i < Math.min(byproducts.size(), BYPRODUCT_CHANCES.length); i++) {
                byproductDust(byproducts.get(i), targets).ifPresent(item -> {
                    JsonObject product = product(item, 1);
                    product.addProperty("chancePercent", BYPRODUCT_CHANCES[products.size() - 1]);
                    products.add(product);
                });
            }
            while (products.size() < LEACHER_PRODUCTS) {
                products.add(empty());
            }
            JsonObject recipe = recipe(ORE_LEACHER, TagPrefix.ORE.tagId(material).toString(), 1, products);
            recipe.remove("powerModifier");
            recipe.remove("radiation");
            recipe.remove("timeModifier");
            JsonArray fluids = new JsonArray();
            for (String acid : ACIDS) {
                JsonObject fluid = new JsonObject();
                fluid.addProperty("amount", ACID_AMOUNT);
                fluid.add("ingredient", RecipeJson.tag(acid));
                fluids.add(fluid);
            }
            recipe.add("fluidIngredients", fluids);
            count += put(recipes, "ore_leacher", material, "ore", recipe);
        }
        return count;
    }

    private static int melter(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = inputTags(recipes, MELTER, map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            ResourceLocation fluid = UniMats.id(MOD_ID, material.getName());
            if (!items.containsKey(TagPrefix.INGOT) || !BuiltInRegistries.FLUID.containsKey(fluid)
                    || existing.contains(TagPrefix.INGOT.tagId(material).toString())) {
                continue;
            }
            count += melt(recipes, material, items, TagPrefix.INGOT, fluid, INGOT_FLUID, 1.0, 1.0);
            count += melt(recipes, material, items, TagPrefix.DUST, fluid, INGOT_FLUID, 1.0, 1.0);
            count += melt(recipes, material, items, TagPrefix.NUGGET, fluid, INGOT_FLUID / 9, 0.25, 1.0 / 9.0);
            count += melt(recipes, material, items, TagPrefix.BLOCK, fluid, INGOT_FLUID * 9, 1.0, 9.0);
        }
        return count;
    }

    private static int melt(Map<ResourceLocation, JsonElement> recipes, Material material, Map<TagPrefix, Item> items,
                            TagPrefix prefix, ResourceLocation fluid, int amount, double power, double time) {
        if (!items.containsKey(prefix)) {
            return 0;
        }
        JsonObject recipe = recipe(MELTER, prefix.tagId(material).toString(), 1, null);
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("fluid", fluid.toString());
        JsonObject product = new JsonObject();
        product.addProperty("amount", amount);
        product.add("ingredient", ingredient);
        JsonArray products = new JsonArray();
        products.add(product);
        recipe.add("fluidProducts", products);
        recipe.addProperty("powerModifier", power);
        recipe.addProperty("timeModifier", time);
        return put(recipes, "melter", material, prefix.getId().getPath(), recipe);
    }

    private static Optional<Item> byproductDust(Material material, Map<Material, Map<TagPrefix, Item>> targets) {
        return Optional.ofNullable(targets.getOrDefault(material, Map.of()).get(TagPrefix.DUST));
    }

    private static Set<String> inputTags(Map<ResourceLocation, JsonElement> recipes, String type, UnificationMap map) {
        Set<String> tags = new HashSet<>();
        for (JsonElement recipe : recipes.values()) {
            if (RecipeJson.isType(recipe, type) && RecipeJson.conditionsMet(recipe.getAsJsonObject())
                    && recipe.getAsJsonObject().get("itemIngredients") instanceof JsonArray inputs
                    && !inputs.isEmpty() && inputs.get(0) instanceof JsonObject first) {
                JsonElement ingredient = first.get("ingredient");
                if (ingredient instanceof JsonArray options) {
                    options.forEach(option -> RecipeJson.inputTag(option, map).ifPresent(tags::add));
                } else {
                    RecipeJson.inputTag(ingredient, map).ifPresent(tags::add);
                }
            }
        }
        return tags;
    }

    private static int put(Map<ResourceLocation, JsonElement> recipes, String machine, Material material, String source, JsonObject recipe) {
        recipes.put(UniMats.id(MOD_ID + "/" + machine + "/" + material.getName() + "_from_" + source), recipe);
        return 1;
    }

    private static JsonObject recipe(String type, String tag, int count, @Nullable List<JsonObject> products) {
        JsonObject input = new JsonObject();
        input.addProperty("count", count);
        input.add("ingredient", RecipeJson.tag(tag));
        JsonArray inputs = new JsonArray();
        inputs.add(input);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", type);
        recipe.add("itemIngredients", inputs);
        if (products != null) {
            JsonArray outputs = new JsonArray();
            products.forEach(outputs::add);
            recipe.add("itemProducts", outputs);
        }
        recipe.addProperty("powerModifier", 1.0);
        recipe.addProperty("radiation", 0.0);
        recipe.addProperty("timeModifier", 1.0);
        return recipe;
    }

    private static JsonObject product(Item item, int count) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", RecipeJson.id(item));
        JsonObject product = new JsonObject();
        product.addProperty("count", count);
        product.add("ingredient", ingredient);
        return product;
    }

    private static JsonObject empty() {
        JsonObject product = new JsonObject();
        product.addProperty("count", 0);
        product.add("ingredient", new JsonArray());
        return product;
    }
}
