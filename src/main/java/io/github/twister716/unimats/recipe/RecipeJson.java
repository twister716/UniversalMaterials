package io.github.twister716.unimats.recipe;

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

public final class RecipeJson {
    private RecipeJson() {
    }

    public static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public static Optional<Item> item(String id) {
        return Optional.ofNullable(ResourceLocation.tryParse(id)).flatMap(BuiltInRegistries.ITEM::getOptional);
    }

    public static String tag(Material material, TagPrefix prefix) {
        return prefix.tagId(material).toString();
    }

    /**
     * Recipe ids follow "unimats:&lt;mod&gt;/&lt;recipe type&gt;/&lt;material&gt;/&lt;name&gt;", e.g. "unimats:mekanism/crushing/tin/from_ore".
     */
    public static ResourceLocation recipeId(String type, String material, String name) {
        return recipeId(type, material + "/" + name);
    }

    /**
     * Recipe ids that do not belong to one material, e.g. "unimats:enderio/alloy_smelting/bronze".
     */
    public static ResourceLocation recipeId(String type, String name) {
        return UniMats.id(type.replace(':', '/') + "/" + name);
    }

    /**
     * The forms of the first byproduct material of the given material, or an empty map.
     */
    public static Map<TagPrefix, Item> byproductItems(Material material, Map<Material, Map<TagPrefix, Item>> targets) {
        return material.getByproducts().stream().findFirst().map(other -> targets.getOrDefault(other, Map.of())).orElse(Map.of());
    }

    /**
     * The raw form of the first byproduct material, or its dust when it has no raw form.
     */
    public static Optional<Item> byproduct(Material material, Map<Material, Map<TagPrefix, Item>> targets) {
        Map<TagPrefix, Item> items = byproductItems(material, targets);
        return Optional.ofNullable(items.getOrDefault(TagPrefix.RAW, items.get(TagPrefix.DUST)));
    }

    /**
     * The ingot form when there is one, otherwise the gem form, or null for neither.
     */
    @Nullable
    public static TagPrefix solidForm(Map<TagPrefix, Item> items) {
        return items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
    }

    public static JsonObject ingredient(Item item) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", id(item));
        return ingredient;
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
        return stack(id(item), count);
    }

    public static JsonObject stack(String id, int count) {
        JsonObject stack = new JsonObject();
        //? if >=1.21 {
        stack.addProperty("id", id);
        //?} else {
        /*stack.addProperty("item", id);
        *///?}
        stack.addProperty("count", count);
        return stack;
    }

    public static boolean isForeign(Item item) {
        String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        return !namespace.equals(UniMats.MOD_ID) && !namespace.equals("minecraft");
    }

    public static boolean isForeign(Material material, Item item) {
        return isForeign(item) && !material.isMachineMade(BuiltInRegistries.ITEM.getKey(item));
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
     * Checks the mod-loaded and Kenergy Engineering provider conditions of a recipe.
     * Other condition types are treated as met, also inside "neoforge:not".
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
        return evaluate(condition).orElse(true);
    }

    private static Optional<Boolean> evaluate(JsonObject condition) {
        String type = condition.get("type") instanceof JsonPrimitive primitive ? primitive.getAsString() : "";
        return switch (type) {
            case "neoforge:mod_loaded" -> Optional.of(!(condition.get("modid") instanceof JsonPrimitive modId) || Platform.INSTANCE.isModLoaded(modId.getAsString()));
            case "neoforge:not" -> condition.get("value") instanceof JsonObject value ? evaluate(value).map(met -> !met) : Optional.empty();
            case "kenergyengineering:provider_priority" -> Optional.of(providerChosen(condition));
            default -> Optional.empty();
        };
    }

    private static boolean providerChosen(JsonObject condition) {
        if (!(condition.get("mod") instanceof JsonPrimitive mod) || !(condition.get("candidates") instanceof JsonArray candidates)) {
            return true;
        }
        for (JsonElement candidate : candidates) {
            String modId = candidate.getAsString();
            if (Platform.INSTANCE.isModLoaded(modId)) {
                return modId.equals(mod.getAsString());
            }
        }
        return false;
    }
}
