package io.github.twister716.unimats.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Alloys {
    public static final List<Alloy> ALL = List.of(
            Alloy.of("bronze", 4, ordered("c:ingots/copper", 3, "c:ingots/tin", 1)),
            Alloy.of("brass", 4, ordered("c:ingots/copper", 3, "c:ingots/zinc", 1)),
            Alloy.of("invar", 3, ordered("c:ingots/iron", 2, "c:ingots/nickel", 1)),
            Alloy.of("electrum", 2, ordered("c:ingots/gold", 1, "c:ingots/silver", 1)),
            Alloy.of("constantan", 2, ordered("c:ingots/copper", 1, "c:ingots/nickel", 1)),
            new Alloy("steel", 1, List.of(ordered("c:ingots/iron", 1, "minecraft:coals", 2), ordered("c:ingots/iron", 1, "c:dusts/coal", 2))),
            Alloy.of("signalum", 4, ordered("c:ingots/copper", 3, "c:ingots/silver", 1, "c:dusts/redstone", 4)),
            Alloy.of("lumium", 4, ordered("c:ingots/tin", 3, "c:ingots/silver", 1, "c:dusts/glowstone", 2)),
            Alloy.of("enderium", 2, ordered("c:ingots/lead", 3, "c:gems/diamond", 1, "c:ender_pearls", 2)),
            Alloy.of("blaze_gold", 1, ordered("c:ingots/gold", 1, "item:minecraft:blaze_powder", 2)),
            Alloy.of("crimson_steel", 3, ordered("c:ingots/crimson_iron", 9, "c:rods/blaze", 2, "item:minecraft:magma_cream", 1)),
            Alloy.of("azure_electrum", 3, ordered("c:ingots/azure_silver", 9, "c:ingots/gold", 2, "c:ender_pearls", 1))
    );
    private static final String ITEM_PREFIX = "item:";
    private static final String NUCLEARCRAFT_ALLOY_FURNACE = "nuclearcraftneohaul:alloy_furnace_recipe";
    private static final String ENDERIO_ALLOY_SMELTING = "enderio:alloy_smelting";
    private static final String COMPOUND = "neoforge:compound";
    private static WeakReference<Map<ResourceLocation, JsonElement>> cachedRecipes = new WeakReference<>(null);
    @Nullable
    private static List<Alloy> cached;

    private Alloys() {
    }

    /**
     * The built-in alloys, followed by alloys of Universal Materials materials taken from
     * Nuclearcraft's alloy furnace and Ender IO's alloy smelter recipes.
     */
    public static synchronized List<Alloy> all(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        if (recipes == cachedRecipes.get() && cached != null) {
            return cached;
        }
        Map<Item, Material> ingots = new HashMap<>();
        targets.forEach((material, items) -> {
            Item ingot = items.get(TagPrefix.INGOT);
            if (ingot != null) {
                ingots.put(ingot, material);
            }
        });
        List<String> builtIn = ALL.stream().map(Alloy::output).toList();
        Map<String, Alloy> found = new LinkedHashMap<>();
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, NUCLEARCRAFT_ALLOY_FURNACE)) {
                JsonObject recipe = element.getAsJsonObject();
                Optional<Material> material = product(recipe, map).map(ingots::get);
                Optional<Map<String, Integer>> inputs = inputs(recipe, map);
                if (material.isPresent() && inputs.isPresent()) {
                    JsonObject product = recipe.getAsJsonArray("itemProducts").get(0).getAsJsonObject();
                    int count = product.get("count") instanceof JsonPrimitive amount ? amount.getAsInt() : 1;
                    add(found, builtIn, material.get(), count, inputs.get());
                }
            } else if (RecipeJson.isType(element, ENDERIO_ALLOY_SMELTING) && RecipeJson.conditionsMet(element.getAsJsonObject())) {
                JsonObject recipe = element.getAsJsonObject();
                if (!(recipe.get("output") instanceof JsonObject output) || !(output.get("id") instanceof JsonPrimitive id)) {
                    continue;
                }
                Optional<Material> material = item(id.getAsString(), map).map(ingots::get);
                if (material.isPresent()) {
                    int count = output.get("count") instanceof JsonPrimitive amount ? amount.getAsInt() : 1;
                    counted(recipe.get("inputs"), map).forEach(inputs -> add(found, builtIn, material.get(), count, inputs));
                }
            }
        }
        List<Alloy> all = new ArrayList<>();
        for (Alloy alloy : ALL) {
            available(alloy, map).ifPresent(all::add);
        }
        for (Alloy alloy : found.values()) {
            available(alloy, map).ifPresent(all::add);
        }
        cachedRecipes = new WeakReference<>(recipes);
        cached = List.copyOf(all);
        return cached;
    }

    private static Optional<Alloy> available(Alloy alloy, UnificationMap map) {
        List<Map<String, Integer>> variants = alloy.variants().stream()
                .filter(inputs -> inputs.keySet().stream().allMatch(key -> isAvailable(key, map)))
                .toList();
        return variants.isEmpty() ? Optional.empty() : Optional.of(new Alloy(alloy.output(), alloy.count(), variants));
    }

    private static boolean isAvailable(String key, UnificationMap map) {
        if (key.startsWith(ITEM_PREFIX)) {
            return Optional.ofNullable(ResourceLocation.tryParse(key.substring(ITEM_PREFIX.length())))
                    .filter(BuiltInRegistries.ITEM::containsKey)
                    .isPresent();
        }
        ResourceLocation tag = ResourceLocation.tryParse(key);
        return tag != null && map.hasItems(tag);
    }

    private static void add(Map<String, Alloy> found, List<String> builtIn, Material material, int count, Map<String, Integer> inputs) {
        if (builtIn.contains(material.getName())) {
            return;
        }
        Alloy alloy = found.computeIfAbsent(material.getName(), name -> new Alloy(name, count, new ArrayList<>()));
        if (alloy.count() == count && !alloy.variants().contains(inputs)) {
            alloy.variants().add(inputs);
        }
    }

    private static Optional<Item> product(JsonObject recipe, UnificationMap map) {
        if (!(recipe.get("itemProducts") instanceof JsonArray products) || products.size() != 1
                || !(products.get(0) instanceof JsonObject product) || !(product.get("ingredient") instanceof JsonObject ingredient)
                || !(ingredient.get("item") instanceof JsonPrimitive id)) {
            return Optional.empty();
        }
        return item(id.getAsString(), map);
    }

    private static Optional<Item> item(String id, UnificationMap map) {
        return Optional.ofNullable(ResourceLocation.tryParse(id))
                .flatMap(BuiltInRegistries.ITEM::getOptional)
                .map(item -> map.getTarget(item).orElse(item));
    }

    private static List<Map<String, Integer>> counted(@Nullable JsonElement element, UnificationMap map) {
        if (!(element instanceof JsonArray ingredients) || ingredients.size() < 2) {
            return List.of();
        }
        List<Map<String, Integer>> variants = List.of(new LinkedHashMap<>());
        for (JsonElement entry : ingredients) {
            if (!(entry instanceof JsonObject input)) {
                return List.of();
            }
            List<String> keys = options(input, map);
            if (keys.isEmpty()) {
                return List.of();
            }
            int count = input.get("count") instanceof JsonPrimitive amount ? amount.getAsInt() : 1;
            List<Map<String, Integer>> next = new ArrayList<>();
            for (Map<String, Integer> variant : variants) {
                for (String key : keys) {
                    Map<String, Integer> inputs = new LinkedHashMap<>(variant);
                    inputs.merge(key, count, Integer::sum);
                    next.add(inputs);
                }
            }
            variants = next;
        }
        return variants;
    }

    private static List<String> options(JsonObject input, UnificationMap map) {
        if (!input.has("type")) {
            return key(input, map).map(List::of).orElse(List.of());
        }
        if (!RecipeJson.isType(input, COMPOUND) || !(input.get("children") instanceof JsonArray children)) {
            return List.of();
        }
        List<String> keys = new ArrayList<>();
        for (JsonElement child : children) {
            Optional<String> key = key(child, map);
            if (key.isEmpty()) {
                return List.of();
            }
            keys.add(key.get());
        }
        return keys;
    }

    private static Optional<Map<String, Integer>> inputs(JsonObject recipe, UnificationMap map) {
        if (!(recipe.get("itemIngredients") instanceof JsonArray ingredients) || recipe.has("fluidIngredients")) {
            return Optional.empty();
        }
        Map<String, Integer> inputs = new LinkedHashMap<>();
        for (JsonElement element : ingredients) {
            if (!(element instanceof JsonObject input) || !(input.get("count") instanceof JsonPrimitive count)) {
                return Optional.empty();
            }
            JsonElement ingredient = input.get("ingredient");
            if (ingredient instanceof JsonArray options && !options.isEmpty()) {
                ingredient = options.get(0);
            }
            Optional<String> key = key(ingredient, map);
            if (key.isEmpty()) {
                return Optional.empty();
            }
            inputs.merge(key.get(), count.getAsInt(), Integer::sum);
        }
        return inputs.isEmpty() ? Optional.empty() : Optional.of(inputs);
    }

    private static Optional<String> key(JsonElement ingredient, UnificationMap map) {
        Optional<String> tag = RecipeJson.inputTag(ingredient, map);
        if (tag.isPresent()) {
            return tag;
        }
        if (ingredient instanceof JsonObject object && object.get("item") instanceof JsonPrimitive item) {
            return Optional.of(ITEM_PREFIX + item.getAsString());
        }
        return Optional.empty();
    }

    /**
     * Builds a counted ingredient from a tag, or from an item id written as "item:namespace:path".
     */
    public static JsonObject ingredient(String key, int count) {
        if (!key.startsWith(ITEM_PREFIX)) {
            return RecipeJson.tag(key, count);
        }
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", key.substring(ITEM_PREFIX.length()));
        ingredient.addProperty("count", count);
        return ingredient;
    }

    private static Map<String, Integer> ordered(Object... entries) {
        Map<String, Integer> inputs = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            inputs.put((String) entries[i], (Integer) entries[i + 1]);
        }
        return inputs;
    }

    /**
     * An alloy made in alloy furnaces from tags and their counts. Each variant is a separate recipe.
     */
    public record Alloy(String output, int count, List<Map<String, Integer>> variants) {
        private static Alloy of(String output, int count, Map<String, Integer> inputs) {
            return new Alloy(output, count, List.of(inputs));
        }
    }
}
