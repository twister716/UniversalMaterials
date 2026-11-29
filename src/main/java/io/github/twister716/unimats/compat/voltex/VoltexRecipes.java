package io.github.twister716.unimats.compat.voltex;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class VoltexRecipes {
    public static final String MOD_ID = "industrial_core";
    private static final String MACHINE_RECIPE = MOD_ID + ":machine_recipe";
    private static final String WASHING_RECIPE = MOD_ID + ":ore_washing_recipe";
    private static final String CRUSHING = MOD_ID + ":crushing";
    private static final String ROLLING = MOD_ID + ":rolling";
    private static final String EXTRUDING = MOD_ID + ":extruding";
    private static final String WASHING = "washing";
    private static final String LATE_WASHING = "late_washing";
    private static final String HAMMER = MOD_ID + ":hammer";
    private static final String CUTTERS = MOD_ID + ":cutters";
    private static final float BYPRODUCT_CHANCE = 0.3F;

    private final Map<ResourceLocation, JsonElement> recipes;
    private final Map<Material, Map<TagPrefix, Item>> targets;
    private final UnificationMap map;
    private final Map<String, Set<String>> existing;
    private int count;

    private VoltexRecipes(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        this.recipes = recipes;
        this.targets = targets;
        this.map = map;
        this.existing = Map.of(CRUSHING, new HashSet<>(), ROLLING, new HashSet<>(), EXTRUDING, new HashSet<>(),
                WASHING, new HashSet<>(), LATE_WASHING, new HashSet<>(), HAMMER, new HashSet<>(), CUTTERS, new HashSet<>());
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        VoltexRecipes generator = new VoltexRecipes(recipes, targets, map);
        recipes.values().forEach(generator::collectExisting);
        targets.forEach(generator::addMaterial);
        UniMats.LOGGER.debug("Generated {} Voltex recipes", generator.count);
    }

    private void addMaterial(Material material, Map<TagPrefix, Item> items) {
        Item dust = items.get(TagPrefix.DUST);
        Item plate = items.get(TagPrefix.PLATE);
        Item wire = items.get(TagPrefix.BARE_WIRE);
        TagPrefix solid = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;

        if (solid != null && dust != null) {
            machine(material, CRUSHING, solid, dust, 1, 140, 50);
        }
        if (solid != null && plate != null) {
            machine(material, ROLLING, solid, plate, 2, 140, 50);
        }
        if (solid == TagPrefix.INGOT && plate != null) {
            tool(material, HAMMER, TagPrefix.INGOT, plate);
        }
        if (plate != null && wire != null) {
            machine(material, EXTRUDING, TagPrefix.PLATE, wire, 4, 140, 100);
            tool(material, CUTTERS, TagPrefix.PLATE, wire);
        }
        if (material.hasOre() && dust != null) {
            if (items.containsKey(TagPrefix.RAW)) {
                machine(material, CRUSHING, TagPrefix.RAW, dust, 2, 140, 50);
                washing(material, TagPrefix.RAW, dust, 2, null, false);
            }
            machine(material, CRUSHING, TagPrefix.ORE, dust, 2, 140, 50);
            washing(material, TagPrefix.ORE, dust, 3, null, false);
            Item byproduct = material.getByproducts().stream().findFirst()
                    .map(other -> targets.getOrDefault(other, Map.of()).get(TagPrefix.DUST)).orElse(null);
            washing(material, TagPrefix.ORE, dust, 4, byproduct, true);
        }
    }

    private void machine(Material material, String machine, TagPrefix input, Item output, int amount, int time, int energy) {
        String tag = input.tagId(material).toString();
        boolean solidToDust = machine.equals(CRUSHING) && (input == TagPrefix.INGOT || input == TagPrefix.GEM);
        if ((isForeign(output) && !solidToDust) || !existing.get(machine).add(tag)) {
            return;
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", MACHINE_RECIPE);
        recipe.addProperty("machine_type", machine);
        recipe.add("ingredient", ingredient(tag));
        recipe.addProperty("inputCount", 1);
        recipe.add("result", result(output, amount));
        recipe.addProperty("processingTime", time);
        recipe.addProperty("energyCost", energy);
        put(machine.substring(machine.indexOf(':') + 1) + "/" + material.getName() + "_from_" + input.getId().getPath(), recipe);
    }

    private void washing(Material material, TagPrefix input, Item output, int amount, @Nullable Item byproduct, boolean late) {
        String tag = input.tagId(material).toString();
        if (isForeign(output) || !existing.get(late ? LATE_WASHING : WASHING).add(tag)) {
            return;
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", WASHING_RECIPE);
        recipe.add("ingredient", ingredient(tag));
        recipe.addProperty("inputCount", 1);
        recipe.addProperty("waterAmount", 1000);
        recipe.add("result", result(output, amount));
        if (byproduct != null) {
            recipe.add("byproduct", result(byproduct, 1));
            recipe.addProperty("byproductChance", BYPRODUCT_CHANCE);
        }
        recipe.addProperty("processingTime", 200);
        recipe.addProperty("energyCostPerTick", late ? 400 : 40);
        if (late) {
            recipe.addProperty("lateOnly", true);
        }
        put((late ? "late_washing/" : "washing/") + material.getName() + "_from_" + input.getId().getPath(), recipe);
    }

    private void tool(Material material, String tool, TagPrefix input, Item output) {
        String tag = input.tagId(material).toString();
        if (isForeign(output) || !existing.get(tool).add(tag)) {
            return;
        }
        JsonObject toolItem = new JsonObject();
        toolItem.addProperty("item", tool);
        JsonArray ingredients = new JsonArray();
        ingredients.add(ingredient(tag));
        ingredients.add(toolItem);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.add("ingredients", ingredients);
        recipe.add("result", result(output, 1));
        put(tool.substring(tool.indexOf(':') + 1) + "/" + material.getName() + "_from_" + input.getId().getPath(), recipe);
    }

    private void collectExisting(JsonElement element) {
        if (!(element instanceof JsonObject recipe) || !(recipe.get("type") instanceof JsonPrimitive type)) {
            return;
        }
        switch (type.getAsString()) {
            case MACHINE_RECIPE -> {
                if (recipe.get("machine_type") instanceof JsonPrimitive machine && existing.containsKey(machine.getAsString())) {
                    inputTag(recipe.get("ingredient")).ifPresent(existing.get(machine.getAsString())::add);
                }
            }
            case WASHING_RECIPE -> {
                boolean late = recipe.get("lateOnly") instanceof JsonPrimitive flag && flag.getAsBoolean();
                inputTag(recipe.get("ingredient")).ifPresent(existing.get(late ? LATE_WASHING : WASHING)::add);
            }
            case "minecraft:crafting_shapeless" -> {
                if (!(recipe.get("ingredients") instanceof JsonArray ingredients) || ingredients.size() != 2) {
                    return;
                }
                for (String tool : new String[]{HAMMER, CUTTERS}) {
                    for (int i = 0; i < 2; i++) {
                        if (ingredients.get(i) instanceof JsonObject first && first.get("item") instanceof JsonPrimitive item
                                && item.getAsString().equals(tool)) {
                            inputTag(ingredients.get(1 - i)).ifPresent(existing.get(tool)::add);
                        }
                    }
                }
            }
            default -> {
            }
        }
    }

    private Optional<String> inputTag(@Nullable JsonElement element) {
        if (!(element instanceof JsonObject ingredient)) {
            return Optional.empty();
        }
        if (ingredient.get("tag") instanceof JsonPrimitive tag) {
            return Optional.of(tag.getAsString());
        }
        if (ingredient.get("item") instanceof JsonPrimitive item) {
            ResourceLocation id = ResourceLocation.tryParse(item.getAsString());
            return Optional.ofNullable(id).flatMap(BuiltInRegistries.ITEM::getOptional)
                    .flatMap(found -> map.getTag(found).or(() -> map.getTagOfTarget(found)))
                    .map(tag -> tag.location().toString());
        }
        return Optional.empty();
    }

    private void put(String path, JsonObject recipe) {
        recipes.put(UniMats.id("voltex/" + path), recipe);
        count++;
    }

    private static boolean isForeign(Item item) {
        String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        return !namespace.equals(UniMats.MOD_ID) && !namespace.equals("minecraft");
    }

    private static JsonObject ingredient(String tag) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", tag);
        return ingredient;
    }

    private static JsonObject result(Item item, int amount) {
        JsonObject result = new JsonObject();
        result.addProperty("id", BuiltInRegistries.ITEM.getKey(item).toString());
        result.addProperty("count", amount);
        return result;
    }
}
