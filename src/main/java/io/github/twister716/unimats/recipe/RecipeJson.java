package io.github.twister716.unimats.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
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

public final class RecipeJson {
    private RecipeJson() {
    }

    public static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public static boolean isType(JsonElement element, String type) {
        return element instanceof JsonObject recipe && recipe.get("type") instanceof JsonPrimitive value && value.getAsString().equals(type);
    }

    public static JsonObject tag(String tag) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", tag);
        return ingredient;
    }

    public static JsonObject tag(String tag, int count) {
        JsonObject ingredient = tag(tag);
        ingredient.addProperty("count", count);
        return ingredient;
    }

    public static JsonObject stack(Item item, int count) {
        JsonObject stack = new JsonObject();
        //? if >=1.21 {
        stack.addProperty("id", id(item));
        //?} else {
        /*stack.addProperty("item", id(item));
        *///?}
        stack.addProperty("count", count);
        return stack;
    }

    public static boolean isForeign(Item item) {
        String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        return !namespace.equals(UniMats.MOD_ID) && !namespace.equals("minecraft");
    }

    public static Optional<String> inputTag(@Nullable JsonElement element, UnificationMap map) {
        if (!(element instanceof JsonObject ingredient)) {
            return Optional.empty();
        }
        if (ingredient.get("tag") instanceof JsonPrimitive tag) {
            return Optional.of(tag.getAsString());
        }
        if (ingredient.get("item") instanceof JsonPrimitive item) {
            return Optional.ofNullable(ResourceLocation.tryParse(item.getAsString()))
                    .flatMap(BuiltInRegistries.ITEM::getOptional)
                    .flatMap(found -> map.getTag(found).or(() -> map.getTagOfTarget(found)))
                    .map(tag -> tag.location().toString());
        }
        return Optional.empty();
    }

    public static Set<String> inputTags(Map<ResourceLocation, JsonElement> recipes, String type, String inputKey, UnificationMap map) {
        Set<String> tags = new HashSet<>();
        for (JsonElement recipe : recipes.values()) {
            if (isType(recipe, type)) {
                inputTag(recipe.getAsJsonObject().get(inputKey), map).ifPresent(tags::add);
            }
        }
        return tags;
    }

    /**
     * Checks the mod-loaded conditions of a recipe. Other condition types are treated as met.
     */
    public static boolean conditionsMet(JsonObject recipe) {
        if (!(recipe.get("neoforge:conditions") instanceof JsonArray conditions)) {
            return true;
        }
        for (JsonElement condition : conditions) {
            if (condition instanceof JsonObject object && !conditionMet(object)) {
                return false;
            }
        }
        return true;
    }

    private static boolean conditionMet(JsonObject condition) {
        String type = condition.get("type") instanceof JsonPrimitive primitive ? primitive.getAsString() : "";
        return switch (type) {
            case "neoforge:mod_loaded" -> Platform.INSTANCE.isModLoaded(condition.get("modid").getAsString());
            case "neoforge:not" -> !(condition.get("value") instanceof JsonObject value) || !conditionMet(value);
            default -> true;
        };
    }
}
