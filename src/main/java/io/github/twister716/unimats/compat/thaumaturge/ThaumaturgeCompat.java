package io.github.twister716.unimats.compat.thaumaturge;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.Materials;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ThaumaturgeCompat {
    public static final String MOD_ID = "thaumaturge";
    private static final String QUICKSILVER = MOD_ID + ":quicksilver";
    private static final String METALLUM = "metallum";
    private static final String VITREUS = "vitreus";
    private static final String TERRA = "terra";
    private static final String ORDO = "ordo";
    private static final int BASE = 10;
    private static final int SECONDARY = 5;
    private static final List<TagPrefix> ASPECT_FORMS = List.of(TagPrefix.INGOT, TagPrefix.GEM, TagPrefix.DUST,
            TagPrefix.NUGGET, TagPrefix.RAW, TagPrefix.ORE, TagPrefix.BLOCK);

    private record Target(Material material, TagPrefix prefix, String item) {
    }

    private ThaumaturgeCompat() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void generateRecipes(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        if (!targets.getOrDefault(Materials.CINNABAR, Map.of()).containsKey(TagPrefix.DUST)) {
            return;
        }
        String dust = TagPrefix.DUST.tagId(Materials.CINNABAR).toString();
        int count = 0;
        for (String type : List.of("minecraft:smelting", "minecraft:blasting")) {
            if (RecipeJson.inputTags(recipes, type, "ingredient", map).contains(dust)) {
                continue;
            }
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", type);
            recipe.addProperty("category", "misc");
            recipe.addProperty("cookingtime", type.equals("minecraft:smelting") ? 200 : 100);
            recipe.addProperty("experience", 0.7F);
            recipe.add("ingredient", RecipeJson.tag(dust));
            recipe.add("result", RecipeJson.stack(QUICKSILVER, 1));
            recipes.put(RecipeJson.recipeId(type, Materials.CINNABAR.getName(), "quicksilver_from_dust"), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Thaumaturge: generated {} recipes", count);
    }

    /**
     * The base aspects of Universal Materials forms, keyed by their item tags, for Thaumaturge's item aspect data map.
     * Entries Thaumaturge already defines are left to it.
     */
    public static JsonObject baseAspects() {
        Map<String, JsonArray> defined = definedAspects();
        Map<String, List<Target>> byTag = new LinkedHashMap<>();
        UniMatsContent.forEachUnificationTarget((material, prefix, item) -> {
            if (ASPECT_FORMS.contains(prefix) || prefix.getOreVariant().isPresent()) {
                byTag.computeIfAbsent("#" + prefix.tagId(material), key -> new ArrayList<>())
                        .add(new Target(material, prefix.getOreVariant().isPresent() ? TagPrefix.ORE : prefix, RecipeJson.id(item)));
            }
        });
        JsonObject entries = new JsonObject();
        byTag.forEach((key, targets) -> {
            if (defined.containsKey(key)) {
                return;
            }
            boolean owned = targets.stream().anyMatch(target -> isOwned(target.item(), defined));
            for (Target target : targets) {
                if (owned && isOwned(target.item(), defined)) {
                    continue;
                }
                Map<String, Integer> base = base(target.material(), defined);
                if (!base.isEmpty()) {
                    entries.add(owned ? target.item() : key, list(forForm(base, target.prefix())));
                }
                if (!owned) {
                    break;
                }
            }
        });
        JsonObject dataMap = new JsonObject();
        dataMap.add("values", entries);
        return dataMap;
    }

    private static boolean isOwned(String item, Map<String, JsonArray> defined) {
        return item.startsWith(MOD_ID + ":") || defined.containsKey(item);
    }

    private static Map<String, JsonArray> definedAspects() {
        Map<String, JsonArray> defined = new HashMap<>();
        for (ModSource source : Platform.INSTANCE.getModSources()) {
            if (!source.modId().equals(MOD_ID)) {
                continue;
            }
            Path file = source.root().resolve("data/" + MOD_ID + "/data_maps/item/base_aspects.json");
            if (!Files.isRegularFile(file)) {
                continue;
            }
            try (Reader reader = Files.newBufferedReader(file)) {
                JsonObject values = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("values");
                values.entrySet().forEach(entry -> defined.put(entry.getKey(), entry.getValue().getAsJsonArray()));
            } catch (IOException | RuntimeException e) {
                UniMats.LOGGER.warn("Failed to read Thaumaturge base aspects", e);
            }
        }
        return defined;
    }

    private static Map<String, Integer> forForm(Map<String, Integer> base, TagPrefix prefix) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (prefix == TagPrefix.NUGGET) {
            result.put(base.keySet().iterator().next(), 1);
        } else if (prefix == TagPrefix.RAW) {
            result.putAll(base);
            result.merge(TERRA, 2, Integer::sum);
        } else if (prefix == TagPrefix.ORE) {
            result.put(TERRA, SECONDARY);
            base.forEach((aspect, amount) -> result.merge(aspect, amount, Integer::sum));
        } else if (prefix == TagPrefix.BLOCK) {
            base.forEach((aspect, amount) -> result.put(aspect, amount * 3));
            result.merge(ORDO, SECONDARY, Integer::sum);
        } else {
            result.putAll(base);
        }
        return result;
    }

    private static Map<String, Integer> base(Material material, Map<String, JsonArray> defined) {
        for (TagPrefix primary : List.of(TagPrefix.INGOT, TagPrefix.GEM)) {
            if (!material.hasPrefix(primary)) {
                continue;
            }
            JsonArray existing = defined.get("#" + primary.tagId(material));
            if (existing == null) {
                existing = material.getExistingItem(primary).map(ResourceLocation::toString).map(defined::get).orElse(null);
            }
            if (existing != null) {
                return parse(existing);
            }
        }
        String spec = ThaumaturgeAspects.of(material.getName());
        if (spec == null) {
            return Map.of();
        }
        Map<String, Integer> aspects = new LinkedHashMap<>();
        boolean explicit = spec.startsWith("=");
        if (!explicit) {
            if (material.hasPrefix(TagPrefix.INGOT)) {
                aspects.put(METALLUM, BASE);
            } else if (material.hasPrefix(TagPrefix.GEM)) {
                aspects.put(VITREUS, BASE);
            }
        }
        for (String token : (explicit ? spec.substring(1) : spec).split(" ")) {
            int colon = token.indexOf(':');
            String aspect = colon < 0 ? token : token.substring(0, colon);
            int amount = colon < 0 ? SECONDARY : Integer.parseInt(token.substring(colon + 1));
            aspects.merge(aspect, amount, Integer::sum);
        }
        return aspects;
    }

    private static Map<String, Integer> parse(JsonArray array) {
        Map<String, Integer> aspects = new LinkedHashMap<>();
        for (JsonElement element : array) {
            JsonObject entry = element.getAsJsonObject();
            String aspect = entry.get("aspect").getAsString();
            aspects.merge(aspect.substring(aspect.indexOf(':') + 1), entry.get("amount").getAsInt(), Integer::sum);
        }
        return aspects;
    }

    private static JsonArray list(Map<String, Integer> aspects) {
        JsonArray array = new JsonArray();
        aspects.forEach((aspect, amount) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("aspect", MOD_ID + ":" + aspect);
            entry.addProperty("amount", amount);
            array.add(entry);
        });
        return array;
    }
}
