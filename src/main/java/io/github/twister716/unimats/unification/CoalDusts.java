package io.github.twister716.unimats.unification;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.ltxi.LTXIRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CoalDusts {
    private static final String COAL_DUST = TagPrefix.DUST.tagId("coal").toString();
    private static final String CHARCOAL_DUST = TagPrefix.DUST.tagId("charcoal").toString();
    private static final List<String> CARBON_DUSTS = List.of(LTXIRecipes.MOD_ID + ":carbon_dust");
    private static final Set<String> EXTRA_KEYS = Set.of("count", "consume_chance");

    private CoalDusts() {
    }

    public static void apply(Map<ResourceLocation, JsonElement> recipes, UnificationMap map) {
        Set<String> coalDust = new HashSet<>(Set.of(COAL_DUST));
        Set<String> family = new HashSet<>(Set.of("minecraft:coal", "minecraft:charcoal"));
        for (String material : List.of("coal", "charcoal")) {
            for (TagPrefix prefix : List.of(TagPrefix.GEM, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST)) {
                String tag = prefix.tagId(material).toString();
                family.add(tag);
                map.getTargetForTag(UniMats.parse(tag)).ifPresent(item -> {
                    String id = BuiltInRegistries.ITEM.getKey(item).toString();
                    family.add(id);
                    if (tag.equals(COAL_DUST)) {
                        coalDust.add(id);
                    }
                });
            }
        }
        List<String> carbonDusts = CARBON_DUSTS.stream()
                .filter(id -> BuiltInRegistries.ITEM.containsKey(UniMats.parse(id)))
                .toList();
        coalDust.addAll(carbonDusts);
        family.addAll(carbonDusts);
        JsonArray children = children(carbonDusts);
        int count = 0;
        for (JsonElement element : recipes.values()) {
            if (!(element instanceof JsonObject recipe) || producesFamily(recipe, family)) {
                continue;
            }
            for (Map.Entry<String, JsonElement> entry : recipe.entrySet()) {
                if (!RecipeUnifier.OUTPUT_KEYS.contains(entry.getKey())) {
                    count += widen(entry, coalDust, children);
                }
            }
        }
        UniMats.LOGGER.debug("Allowed charcoal dust in {} coal dust inputs", count);
    }

    private static int widen(Map.Entry<String, JsonElement> entry, Set<String> coalDust, JsonArray children) {
        JsonElement value = entry.getValue();
        if (value instanceof JsonObject object && isCoalDust(object, coalDust)) {
            entry.setValue(compound(object, children));
            return 1;
        }
        int count = 0;
        if (value instanceof JsonObject object && !object.has("children")) {
            for (Map.Entry<String, JsonElement> child : object.entrySet()) {
                count += widen(child, coalDust, children);
            }
        } else if (value instanceof JsonArray array) {
            for (int i = 0; i < array.size(); i++) {
                if (array.get(i) instanceof JsonObject object && isCoalDust(object, coalDust)) {
                    array.set(i, compound(object, children));
                    count++;
                } else {
                    count += widen(Map.entry("", array.get(i)), coalDust, children);
                }
            }
        }
        return count;
    }

    private static boolean isCoalDust(JsonObject object, Set<String> coalDust) {
        String key = object.has("tag") ? "tag" : object.has("item") ? "item" : null;
        return key != null && object.get(key) instanceof JsonPrimitive id && coalDust.contains(id.getAsString())
                && object.keySet().stream().allMatch(other -> other.equals(key) || EXTRA_KEYS.contains(other));
    }

    private static JsonArray children(List<String> carbonDusts) {
        JsonArray children = new JsonArray();
        for (String tag : List.of(COAL_DUST, CHARCOAL_DUST)) {
            JsonObject child = new JsonObject();
            child.addProperty("tag", tag);
            children.add(child);
        }
        for (String item : carbonDusts) {
            JsonObject child = new JsonObject();
            child.addProperty("item", item);
            children.add(child);
        }
        return children;
    }

    private static JsonObject compound(JsonObject object, JsonArray children) {
        JsonObject result = new JsonObject();
        result.addProperty("type", "neoforge:compound");
        result.add("children", children.deepCopy());
        object.entrySet().stream()
                .filter(entry -> EXTRA_KEYS.contains(entry.getKey()))
                .forEach(entry -> result.add(entry.getKey(), entry.getValue()));
        return result;
    }

    private static boolean producesFamily(JsonObject recipe, Set<String> family) {
        for (Map.Entry<String, JsonElement> entry : recipe.entrySet()) {
            if (RecipeUnifier.OUTPUT_KEYS.contains(entry.getKey()) && mentions(entry.getValue(), family)) {
                return true;
            }
        }
        return false;
    }

    private static boolean mentions(JsonElement element, Set<String> values) {
        if (element instanceof JsonPrimitive primitive) {
            return primitive.isString() && values.contains(primitive.getAsString());
        }
        if (element instanceof JsonObject object) {
            return object.entrySet().stream().anyMatch(entry -> mentions(entry.getValue(), values));
        }
        if (element instanceof JsonArray array) {
            for (JsonElement child : array) {
                if (mentions(child, values)) {
                    return true;
                }
            }
        }
        return false;
    }
}
