package io.github.twister716.unimats.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class Grindings {
    public static final List<Grinding> ALL = List.of(
            new Grinding("minecraft:shulker_shell", "silentgear:crushed_shulker_shell", 1)
    );
    private static final List<Machine> MACHINES = List.of(
            new Machine("mekanism", "mekanism:crushing", "input", Grindings::mekanism),
            new Machine("enderio", "enderio:sag_milling", "input", Grindings::sagMill),
            new Machine("ltxi", "ltxi:grinding", "ingredients", Grindings::ltxi),
            new Machine("industrial_core", "industrial_core:machine_recipe", "ingredient", Grindings::voltex)
    );

    private Grindings() {
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes) {
        int count = 0;
        for (Grinding grinding : ALL) {
            if (!exists(grinding.input()) || !exists(grinding.output())) {
                continue;
            }
            ResourceLocation output = UniMats.parse(grinding.output());
            for (Machine machine : MACHINES) {
                if (!Platform.INSTANCE.isModLoaded(machine.modId()) || hasRecipe(recipes, machine, grinding.input())) {
                    continue;
                }
                recipes.put(UniMats.id(machine.modId() + "/grinding/" + output.getNamespace() + "/" + output.getPath()),
                        machine.recipe().apply(grinding));
                count++;
            }
        }
        UniMats.LOGGER.debug("Generated {} grinding recipes", count);
    }

    private static boolean exists(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && BuiltInRegistries.ITEM.containsKey(location);
    }

    private static boolean hasRecipe(Map<ResourceLocation, JsonElement> recipes, Machine machine, String input) {
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, machine.type()) && mentions(element.getAsJsonObject().get(machine.inputKey()), input)) {
                return true;
            }
        }
        return false;
    }

    private static boolean mentions(JsonElement element, String input) {
        if (element instanceof JsonArray array) {
            return array.size() > 0 && mentions(array.get(0), input);
        }
        return element instanceof JsonObject object && object.get("item") instanceof JsonPrimitive item && item.getAsString().equals(input);
    }

    private static JsonObject item(String id, int count) {
        JsonObject item = new JsonObject();
        item.addProperty("item", id);
        if (count > 0) {
            item.addProperty("count", count);
        }
        return item;
    }

    private static JsonObject stack(Grinding grinding) {
        JsonObject stack = new JsonObject();
        stack.addProperty("count", grinding.count());
        stack.addProperty("id", grinding.output());
        return stack;
    }

    private static JsonObject mekanism(Grinding grinding) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "mekanism:crushing");
        recipe.add("input", item(grinding.input(), 1));
        recipe.add("output", stack(grinding));
        return recipe;
    }

    private static JsonObject sagMill(Grinding grinding) {
        JsonObject output = new JsonObject();
        output.add("item", stack(grinding));
        JsonArray outputs = new JsonArray();
        outputs.add(output);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "enderio:sag_milling");
        recipe.addProperty("energy", 2400);
        recipe.add("input", item(grinding.input(), 0));
        recipe.add("outputs", outputs);
        return recipe;
    }

    private static JsonObject ltxi(Grinding grinding) {
        JsonArray ingredients = new JsonArray();
        ingredients.add(item(grinding.input(), 1));
        JsonArray results = new JsonArray();
        results.add(stack(grinding));
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "ltxi:grinding");
        recipe.add("ingredients", ingredients);
        recipe.add("item_results", results);
        return recipe;
    }

    private static JsonObject voltex(Grinding grinding) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "industrial_core:machine_recipe");
        recipe.addProperty("machine_type", "industrial_core:crushing");
        recipe.add("ingredient", item(grinding.input(), 0));
        recipe.addProperty("inputCount", 1);
        recipe.add("result", stack(grinding));
        recipe.addProperty("processingTime", 140);
        recipe.addProperty("energyCost", 50);
        return recipe;
    }

    /**
     * A plain item that every installed grinder should be able to crush into another item.
     */
    public record Grinding(String input, String output, int count) {
    }

    private record Machine(String modId, String type, String inputKey, Function<Grinding, JsonObject> recipe) {
    }
}
