package io.github.twister716.unimats.compat.mekanism;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class MekanismRecipes {
    private static final String TEMPLATE = "tin";
    private static final String TEMPLATE_PATH = "processing/" + TEMPLATE + "/";
    private static final Set<String> STEPS = Set.of("clump", "crystal", "dirty_dust", "dust", "shard", "slurry", "ore");
    private static final Map<String, TagPrefix> ORES = Map.of(
            "mekanism:" + TEMPLATE + "_ore", TagPrefix.ORE,
            "mekanism:deepslate_" + TEMPLATE + "_ore", TagPrefix.DEEPSLATE_ORE,
            "mekanism:netherrack_" + TEMPLATE + "_ore", TagPrefix.NETHERRACK_ORE,
            "mekanism:end_stone_" + TEMPLATE + "_ore", TagPrefix.END_STONE_ORE
    );
    private static final Map<String, TagPrefix> ITEMS = Map.of(
            "clump", TagPrefix.CLUMP,
            "shard", TagPrefix.SHARD,
            "crystal", TagPrefix.CRYSTAL,
            "dirty_dust", TagPrefix.DIRTY_DUST,
            "dust", TagPrefix.DUST
    );

    private MekanismRecipes() {
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets) {
        Map<String, JsonObject> templates = new LinkedHashMap<>();
        recipes.forEach((id, recipe) -> {
            if (id.getNamespace().equals(MekanismCompat.MOD_ID) && id.getPath().startsWith(TEMPLATE_PATH)
                    && recipe instanceof JsonObject object) {
                String path = id.getPath().substring(TEMPLATE_PATH.length());
                if (STEPS.contains(path.substring(0, path.indexOf('/')))) {
                    templates.put(path, object);
                }
            }
        });
        if (templates.isEmpty()) {
            UniMats.LOGGER.warn("Mekanism processing recipes for {} were not found, skipping Mekanism processing", TEMPLATE);
            return;
        }

        JsonObject stoneOre = templates.get("ore/from_raw");
        if (stoneOre != null) {
            templates.put("ore/netherrack_from_raw", groundVariant(stoneOre, "c:netherracks", "mekanism:netherrack_" + TEMPLATE + "_ore"));
            templates.put("ore/end_stone_from_raw", groundVariant(stoneOre, "c:end_stones", "mekanism:end_stone_" + TEMPLATE + "_ore"));
        }

        int count = 0;
        for (Material material : MekanismCompat.getProcessedMaterials()) {
            Map<TagPrefix, Item> items = targets.getOrDefault(material, Map.of());
            for (Map.Entry<String, JsonObject> template : templates.entrySet()) {
                JsonObject recipe = template.getValue().deepCopy();
                if (rewrite(recipe, material, items)) {
                    recipes.put(UniMats.id("mekanism/" + material.getName() + "/" + template.getKey()), recipe);
                    count++;
                }
            }
        }
        UniMats.LOGGER.debug("Generated {} Mekanism processing recipes", count);
    }

    /**
     * Adds a crusher recipe from ingot or gem to dust for every material, unless one already exists.
     */
    public static void generateCrushing(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                        UnificationMap map) {
        Set<String> existing = existingInputs(recipes, "mekanism:crushing", map);

        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            TagPrefix source = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
            if (dust == null || source == null) {
                continue;
            }
            String inputTag = source.tagId(material).toString();
            if (existing.contains(inputTag)) {
                continue;
            }
            JsonObject input = new JsonObject();
            input.addProperty("count", 1);
            input.addProperty("tag", inputTag);
            JsonObject output = new JsonObject();
            output.addProperty("count", 1);
            output.addProperty("id", BuiltInRegistries.ITEM.getKey(dust).toString());
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "mekanism:crushing");
            recipe.add("input", input);
            recipe.add("output", output);
            recipes.put(UniMats.id("mekanism/" + material.getName() + "/dust/from_" + source.getId().getPath()), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Generated {} Mekanism crushing recipes", count);
    }

    /**
     * Adds an enrichment chamber recipe from dust back to gem for every gem material, unless one already exists.
     */
    public static void generateEnriching(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                         UnificationMap map) {
        Set<String> existing = existingInputs(recipes, "mekanism:enriching", map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Item gem = entry.getValue().get(TagPrefix.GEM);
            String inputTag = TagPrefix.DUST.tagId(material).toString();
            if (gem == null || !entry.getValue().containsKey(TagPrefix.DUST) || existing.contains(inputTag)) {
                continue;
            }
            JsonObject input = new JsonObject();
            input.addProperty("count", 1);
            input.addProperty("tag", inputTag);
            JsonObject output = new JsonObject();
            output.addProperty("count", 1);
            output.addProperty("id", BuiltInRegistries.ITEM.getKey(gem).toString());
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "mekanism:enriching");
            recipe.add("input", input);
            recipe.add("output", output);
            recipes.put(UniMats.id("mekanism/" + material.getName() + "/gem/from_dust"), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Generated {} Mekanism enriching recipes", count);
    }

    private static Set<String> existingInputs(Map<ResourceLocation, JsonElement> recipes, String recipeType, UnificationMap map) {
        Set<String> existing = new HashSet<>();
        recipes.values().forEach(recipe -> {
            if (recipe instanceof JsonObject object && object.get("type") instanceof JsonPrimitive type
                    && type.getAsString().equals(recipeType) && object.get("input") instanceof JsonObject input) {
                if (input.get("tag") instanceof JsonPrimitive tag) {
                    existing.add(tag.getAsString());
                } else if (input.get("item") instanceof JsonPrimitive item) {
                    ResourceLocation id = ResourceLocation.tryParse(item.getAsString());
                    if (id != null) {
                        BuiltInRegistries.ITEM.getOptional(id)
                                .flatMap(found -> map.getTag(found).or(() -> map.getTagOfTarget(found)))
                                .ifPresent(tag -> existing.add(tag.location().toString()));
                    }
                }
            }
        });
        return existing;
    }

    private static JsonObject groundVariant(JsonObject template, String groundTag, String output) {
        JsonObject recipe = template.deepCopy();
        if (recipe.get("extra_input") instanceof JsonObject extra) {
            extra.addProperty("tag", groundTag);
        }
        if (recipe.get("output") instanceof JsonObject result) {
            result.addProperty("id", output);
        }
        return recipe;
    }

    private static boolean rewrite(JsonElement element, Material material, Map<TagPrefix, Item> items) {
        if (element instanceof JsonObject object) {
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                if (entry.getValue() instanceof JsonPrimitive primitive && primitive.isString()) {
                    String replaced = replace(primitive.getAsString(), material, items);
                    if (replaced == null) {
                        return false;
                    }
                    entry.setValue(new JsonPrimitive(replaced));
                } else if (!rewrite(entry.getValue(), material, items)) {
                    return false;
                }
            }
        } else if (element instanceof JsonArray array) {
            for (JsonElement child : array) {
                if (!rewrite(child, material, items)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static String replace(String value, Material material, Map<TagPrefix, Item> items) {
        if (value.equals("mekanism:dirty_" + TEMPLATE)) {
            return MekanismCompat.dirtySlurry(material).toString();
        }
        if (value.equals("mekanism:clean_" + TEMPLATE)) {
            return MekanismCompat.cleanSlurry(material).toString();
        }
        TagPrefix ore = ORES.get(value);
        if (ore != null) {
            Item target = items.get(ore);
            return target == null ? null : BuiltInRegistries.ITEM.getKey(target).toString();
        }
        for (Map.Entry<String, TagPrefix> item : ITEMS.entrySet()) {
            if (value.equals("mekanism:" + item.getKey() + "_" + TEMPLATE)) {
                Item target = items.get(item.getValue());
                return target == null ? null : BuiltInRegistries.ITEM.getKey(target).toString();
            }
        }
        for (TagPrefix prefix : TagPrefix.all()) {
            if (value.equals(prefix.tagId(TEMPLATE).toString())) {
                return items.containsKey(prefix) ? prefix.tagId(material).toString() : null;
            }
        }
        return value.endsWith("_" + TEMPLATE) || value.endsWith("/" + TEMPLATE) ? null : value;
    }
}
