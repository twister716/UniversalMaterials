package io.github.twister716.unimats.compat.kenergyengineering;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.Alloys;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class KEnergyRecipes {
    public static final String MOD_ID = "kenergyengineering";
    public static final String PULVERIZER = MOD_ID + ":pulverizer";
    private static final String COMPRESSOR = MOD_ID + ":compressor";
    private static final String INDUCTION_FURNACE = MOD_ID + ":induction_furnace";
    private static final String MATS = "mats/";
    private static final String ITEM_KEY = "item:";
    private static final int MAX_FURNACE_INPUTS = 3;

    private final Map<ResourceLocation, JsonElement> recipes;
    private final Map<Material, Map<TagPrefix, Item>> targets;
    private final UnificationMap map;
    private final Set<String> pulverized = new HashSet<>();
    private final Set<String> compressed = new HashSet<>();
    private final Set<Item> smelted = new HashSet<>();
    private int count;

    private KEnergyRecipes(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        this.recipes = recipes;
        this.targets = targets;
        this.map = map;
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        KEnergyRecipes generator = new KEnergyRecipes(recipes, targets, map);
        recipes.values().forEach(generator::collectExisting);
        targets.forEach(generator::addMaterial);
        generator.alloys();
        UniMats.LOGGER.debug("Kenergy Engineering: generated {} recipes", generator.count);
    }

    /**
     * The "mats" tag Kenergy Engineering uses for alloy inputs, holding the ingot or gem and the dust.
     */
    public static String matsTag(Material material) {
        return CommonTags.NAMESPACE + ":" + matsPath(material);
    }

    public static String matsPath(Material material) {
        return MATS + material.getName();
    }

    private void collectExisting(JsonElement element) {
        if (!(element instanceof JsonObject recipe) || !RecipeJson.conditionsMet(recipe)
                || !(recipe.get("inputs") instanceof JsonArray inputs) || inputs.isEmpty()) {
            return;
        }
        if (RecipeJson.isType(recipe, PULVERIZER)) {
            inputTag(inputs.get(0)).ifPresent(pulverized::add);
        } else if (RecipeJson.isType(recipe, COMPRESSOR)) {
            String mould = mould(inputs);
            if (mould != null) {
                inputTag(inputs.get(0)).ifPresent(tag -> compressed.add(mould + "|" + tag));
            }
        } else if (RecipeJson.isType(recipe, INDUCTION_FURNACE) && recipe.get("outputs") instanceof JsonArray outputs) {
            for (JsonElement output : outputs) {
                if (output instanceof JsonObject stack && stack.get("key") instanceof JsonPrimitive key) {
                    RecipeJson.item(key.getAsString()).ifPresent(item -> smelted.add(map.getTarget(item).orElse(item)));
                }
            }
        }
    }

    private Optional<String> inputTag(JsonElement element) {
        if (!(element instanceof JsonObject input) || !(input.get("key") instanceof JsonPrimitive key)) {
            return Optional.empty();
        }
        if (input.get("type") instanceof JsonPrimitive type && type.getAsString().equals("tag")) {
            return Optional.of(key.getAsString());
        }
        return RecipeJson.item(key.getAsString())
                .flatMap(item -> map.getTag(item).or(() -> map.getTagOfTarget(item)))
                .map(tag -> tag.location().toString());
    }

    @Nullable
    private static String mould(JsonArray inputs) {
        for (JsonElement element : inputs) {
            if (element instanceof JsonObject input && input.get("chance") instanceof JsonPrimitive chance
                    && chance.getAsFloat() == 0.0F && input.get("key") instanceof JsonPrimitive key) {
                return key.getAsString();
            }
        }
        return null;
    }

    private void addMaterial(Material material, Map<TagPrefix, Item> items) {
        Item dust = items.get(TagPrefix.DUST);
        Item raw = items.get(TagPrefix.RAW);
        Item gem = items.get(TagPrefix.GEM);
        TagPrefix solid = RecipeJson.solidForm(items);

        if (material.hasOre()) {
            Item ore = raw != null ? raw : gem;
            if (ore != null) {
                JsonArray outputs = new JsonArray();
                outputs.add(output(ore, 1, 1.0F));
                outputs.add(output(ore, 1, 0.33F));
                outputs.add(outputById("minecraft:cobblestone", 1, 0.15F));
                pulverize(material, TagPrefix.ORE, outputs, 120);
            }
            if (raw != null && dust != null) {
                JsonArray outputs = new JsonArray();
                outputs.add(output(dust, 1, 1.0F));
                outputs.add(output(dust, 1, 0.8F));
                pulverize(material, TagPrefix.RAW, outputs, 120);
            }
            if (items.containsKey(TagPrefix.RAW_BLOCK) && dust != null) {
                JsonObject bonus = output(dust, 1, 0.4F);
                bonus.addProperty("rolls", 9);
                JsonArray outputs = new JsonArray();
                outputs.add(output(dust, 9, 1.0F));
                outputs.add(bonus);
                pulverize(material, TagPrefix.RAW_BLOCK, outputs, 200);
            }
        }
        if (solid != null && dust != null) {
            JsonArray outputs = new JsonArray();
            outputs.add(output(dust, 1, 1.0F));
            pulverize(material, solid, outputs, 100);
        }

        if (solid != null) {
            compress(material, solid, 1, "mould_plate", TagPrefix.PLATE, items, 1);
            compress(material, solid, 4, "mould_gear", TagPrefix.GEAR, items, 1);
            compress(material, solid, 1, "mould_rod", TagPrefix.ROD, items, 1);
            compress(material, solid, 1, "mould_string", TagPrefix.WIRE, items, 2);
        }
    }

    private void pulverize(Material material, TagPrefix input, JsonArray outputs, int time) {
        String tag = input.tagId(material).toString();
        if (!pulverized.add(tag)) {
            return;
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", PULVERIZER);
        recipe.add("inputs", array(tagInput(tag, 1)));
        recipe.add("outputs", outputs);
        recipe.addProperty("time", time);
        put(RecipeJson.recipeId(PULVERIZER, material.getName(), "from_" + input.getId().getPath()), recipe);
    }

    private void compress(Material material, TagPrefix input, int amount, String mould, TagPrefix product, Map<TagPrefix, Item> items, int outputCount) {
        Item output = items.get(product);
        String tag = input.tagId(material).toString();
        String mouldId = MOD_ID + ":" + mould;
        if (output == null || RecipeJson.isForeign(material, output) || !compressed.add(mouldId + "|" + tag)) {
            return;
        }
        JsonObject catalyst = staticInput(mouldId, 1);
        catalyst.addProperty("chance", 0.0F);
        JsonArray inputs = new JsonArray();
        inputs.add(tagInput(tag, amount));
        inputs.add(catalyst);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", COMPRESSOR);
        recipe.add("inputs", inputs);
        recipe.add("outputs", array(output(output, outputCount, 1.0F)));
        recipe.addProperty("time", 100);
        put(RecipeJson.recipeId(COMPRESSOR, material.getName(), product.getId().getPath() + "_from_" + input.getId().getPath()), recipe);
    }

    private void alloys() {
        for (Alloys.Alloy alloy : Alloys.all(recipes, targets, map)) {
            Item ingot = Material.get(UniMats.id(alloy.output()))
                    .map(material -> targets.getOrDefault(material, Map.of()).get(TagPrefix.INGOT))
                    .orElse(null);
            if (ingot == null || smelted.contains(ingot)) {
                continue;
            }
            for (int variant = 0; variant < alloy.variants().size(); variant++) {
                Map<String, Integer> ingredients = alloy.variants().get(variant);
                if (ingredients.size() > MAX_FURNACE_INPUTS) {
                    continue;
                }
                JsonArray inputs = new JsonArray();
                ingredients.forEach((key, amount) -> inputs.add(alloyInput(key, amount)));
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", INDUCTION_FURNACE);
                recipe.add("inputs", inputs);
                recipe.add("outputs", array(output(ingot, alloy.count(), 1.0F)));
                recipe.addProperty("time", 200);
                put(RecipeJson.recipeId(INDUCTION_FURNACE, alloy.output(), "alloy" + (variant == 0 ? "" : "_" + variant)), recipe);
            }
        }
    }

    private JsonObject alloyInput(String key, int amount) {
        if (key.startsWith(ITEM_KEY)) {
            return staticInput(key.substring(ITEM_KEY.length()), amount);
        }
        String ingots = CommonTags.NAMESPACE + ":" + TagPrefix.INGOT.getTagFolder() + "/";
        if (key.startsWith(ingots)) {
            Optional<Material> material = Material.get(UniMats.id(key.substring(ingots.length())))
                    .filter(targets::containsKey);
            if (material.isPresent()) {
                return tagInput(matsTag(material.get()), amount);
            }
        }
        return tagInput(key, amount);
    }

    private void put(ResourceLocation id, JsonObject recipe) {
        recipes.put(id, recipe);
        count++;
    }

    private static JsonObject tagInput(String tag, int amount) {
        JsonObject input = new JsonObject();
        input.addProperty("type", "tag");
        input.addProperty("form", "item");
        input.addProperty("key", tag);
        if (amount > 1) {
            input.addProperty("count", amount);
        }
        return input;
    }

    private static JsonObject staticInput(String id, int amount) {
        JsonObject input = new JsonObject();
        input.addProperty("type", "static");
        input.addProperty("form", "item");
        input.addProperty("key", id);
        if (amount > 1) {
            input.addProperty("count", amount);
        }
        return input;
    }

    private static JsonObject output(Item item, int amount, float chance) {
        return outputById(BuiltInRegistries.ITEM.getKey(item).toString(), amount, chance);
    }

    private static JsonObject outputById(String id, int amount, float chance) {
        JsonObject output = staticInput(id, 1);
        output.addProperty("count", amount);
        if (chance < 1.0F) {
            output.addProperty("chance", chance);
        }
        return output;
    }

    private static JsonArray array(JsonObject element) {
        JsonArray array = new JsonArray();
        array.add(element);
        return array;
    }
}
