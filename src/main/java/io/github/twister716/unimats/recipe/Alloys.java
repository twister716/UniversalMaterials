package io.github.twister716.unimats.recipe;

import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    private Alloys() {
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
