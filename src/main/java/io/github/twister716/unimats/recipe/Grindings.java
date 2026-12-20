package io.github.twister716.unimats.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.compat.actuallyadditions.ActuallyAdditionsRecipes;
import io.github.twister716.unimats.compat.enderio.EnderIOCompat;
import io.github.twister716.unimats.compat.exu.ExURecipes;
import io.github.twister716.unimats.compat.kenergyengineering.KEnergyRecipes;
import io.github.twister716.unimats.compat.ltxi.LTXIRecipes;
import io.github.twister716.unimats.compat.mekanism.MekanismCompat;
import io.github.twister716.unimats.compat.nuclearcraft.NuclearcraftRecipes;
import io.github.twister716.unimats.compat.oritech.OritechRecipes;
import io.github.twister716.unimats.compat.voltex.VoltexRecipes;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class Grindings {
    public static final List<Grinding> ALL = List.of(
            new Grinding("minecraft:shulker_shell", "silentgear:crushed_shulker_shell", 1),
            new Grinding("ae2:sky_stone_block", "ae2:sky_dust", 1)
    );
    private static final List<Machine> MACHINES = List.of(
            new Machine(MekanismCompat.MOD_ID, MekanismCompat.MOD_ID + ":crushing", "input", Grindings::mekanism),
            new Machine(EnderIOCompat.MOD_ID, EnderIOCompat.MOD_ID + ":sag_milling", "input", Grindings::sagMill),
            new Machine(LTXIRecipes.MOD_ID, LTXIRecipes.MOD_ID + ":grinding", "ingredients", Grindings::ltxi),
            new Machine(VoltexRecipes.MOD_ID, VoltexRecipes.MOD_ID + ":machine_recipe", "ingredient", Grindings::voltex),
            new Machine(OritechRecipes.MOD_ID, OritechRecipes.MOD_ID + ":pulverizer", "ingredients", grinding -> oritech(grinding, OritechRecipes.MOD_ID + ":pulverizer", 100)),
            new Machine(OritechRecipes.MOD_ID, OritechRecipes.MOD_ID + ":grinder", "ingredients", grinding -> oritech(grinding, OritechRecipes.MOD_ID + ":grinder", 40)),
            new Machine(NuclearcraftRecipes.MOD_ID, NuclearcraftRecipes.MOD_ID + ":manufactory_recipe", "itemIngredients", Grindings::manufactory),
            new Machine(ActuallyAdditionsRecipes.MOD_ID, ActuallyAdditionsRecipes.MOD_ID + ":crushing", "ingredient", Grindings::actuallyAdditions),
            new Machine(ExURecipes.MOD_ID, ExURecipes.MOD_ID + ":crusher", "ingredient", Grindings::exu),
            new Machine(KEnergyRecipes.MOD_ID, KEnergyRecipes.PULVERIZER, "inputs", Grindings::kenergy)
    );

    private Grindings() {
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes) {
        int count = 0;
        for (Grinding grinding : ALL) {
            if (!exists(grinding.input()) || !exists(grinding.output())) {
                continue;
            }
            ResourceLocation input = UniMats.parse(grinding.input());
            for (Machine machine : MACHINES) {
                if (!Platform.INSTANCE.isModLoaded(machine.modId()) || hasRecipe(recipes, machine, grinding.input())) {
                    continue;
                }
                recipes.put(RecipeJson.recipeId(machine.type(), "grinding/" + input.getNamespace() + "/" + input.getPath()),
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
        if (element instanceof JsonObject object && object.get("ingredient") instanceof JsonElement ingredient) {
            return mentions(ingredient, input);
        }
        return element instanceof JsonObject object
                && (object.get("item") instanceof JsonPrimitive item ? item : object.get("key")) instanceof JsonPrimitive id
                && id.getAsString().equals(input);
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
        return RecipeJson.stack(grinding.output(), grinding.count());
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

    private static JsonObject oritech(Grinding grinding, String type, int time) {
        JsonArray ingredients = new JsonArray();
        ingredients.add(item(grinding.input(), 0));
        JsonArray results = new JsonArray();
        results.add(stack(grinding));
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", type);
        recipe.add("ingredients", ingredients);
        recipe.add("results", results);
        recipe.addProperty("time", time);
        return recipe;
    }

    private static JsonObject manufactory(Grinding grinding) {
        JsonObject input = new JsonObject();
        input.addProperty("count", 1);
        input.add("ingredient", item(grinding.input(), 0));
        JsonArray inputs = new JsonArray();
        inputs.add(input);
        JsonObject product = new JsonObject();
        product.addProperty("count", grinding.count());
        product.add("ingredient", item(grinding.output(), 0));
        JsonArray products = new JsonArray();
        products.add(product);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "nuclearcraftneohaul:manufactory_recipe");
        recipe.add("itemIngredients", inputs);
        recipe.add("itemProducts", products);
        recipe.addProperty("powerModifier", 1.0);
        recipe.addProperty("radiation", 0.0);
        recipe.addProperty("timeModifier", 1.0);
        return recipe;
    }

    private static JsonObject exu(Grinding grinding) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "excessive_utilities:crusher");
        recipe.add("ingredient", item(grinding.input(), 0));
        recipe.add("primary_output", stack(grinding));
        return recipe;
    }

    private static JsonObject kenergy(Grinding grinding) {
        JsonObject input = new JsonObject();
        input.addProperty("type", "static");
        input.addProperty("form", "item");
        input.addProperty("key", grinding.input());
        JsonArray inputs = new JsonArray();
        inputs.add(input);
        JsonObject output = new JsonObject();
        output.addProperty("type", "static");
        output.addProperty("form", "item");
        output.addProperty("key", grinding.output());
        output.addProperty("count", grinding.count());
        JsonArray outputs = new JsonArray();
        outputs.add(output);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", KEnergyRecipes.PULVERIZER);
        recipe.add("inputs", inputs);
        recipe.add("outputs", outputs);
        recipe.addProperty("time", 120);
        return recipe;
    }

    private static JsonObject actuallyAdditions(Grinding grinding) {
        JsonObject output = new JsonObject();
        output.add("result", stack(grinding));
        JsonArray result = new JsonArray();
        result.add(output);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "actuallyadditions:crushing");
        recipe.add("ingredient", item(grinding.input(), 0));
        recipe.add("result", result);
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
