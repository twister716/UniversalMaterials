package io.github.twister716.unimats.compat.mekanism;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    private static final List<Alloy> ALLOYS = List.of(
            new Alloy("brass", "zinc", "copper", 3, 4),
            new Alloy("invar", "nickel", "iron", 2, 3),
            new Alloy("constantan", "nickel", "copper", 1, 2),
            new Alloy("electrum", "mekanism:gold", "silver", 1, 2),
            new Alloy("pulsating_alloy", "ender_pearl", "iron", 1, 2),
            new Alloy("vivid_alloy", "ender_pearl", "energetic_silver", 1, 1),
            new Alloy("hard_carbon", "mekanism:diamond", "graphite", 1, 2),
            new Alloy("silicon_carbide", "mekanism:carbon", "silicon", 1, 2),
            new Alloy("tungsten_carbide", "mekanism:carbon", "tungsten", 1, 2),
            new Alloy("zircaloy", "mekanism:tin", "zirconium", 7, 8),
            new Alloy("niobium_tin", "mekanism:tin", "niobium", 3, 4),
            new Alloy("nichrome", "nickel", "chromium", 1, 2),
            new Alloy("ferroboron", "boron", "steel", 1, 2),
            new Alloy("stainless_steel", "chromium", "steel", 5, 6),
            new Alloy("magnesium_diboride", "boron", "magnesium", 1, 3, 20)
    );
    private static final int CHEMICAL_PER_INFUSION = 10;
    private static final int CHEMICAL_FROM_ENRICHED = 80;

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
                    recipes.put(RecipeJson.recipeId(MekanismCompat.MOD_ID + ":processing", material.getName(), template.getKey()), recipe);
                    count++;
                }
            }
        }
        UniMats.LOGGER.debug("Mekanism: generated {} processing recipes", count);
    }

    /**
     * Adds a crusher recipe from ingot or gem to dust for every material, unless one already exists.
     */
    public static void generateCrushing(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                        UnificationMap map) {
        Set<String> existing = RecipeJson.inputTags(recipes, "mekanism:crushing", "input", map);

        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            TagPrefix source = RecipeJson.solidForm(items);
            if (dust == null || source == null) {
                continue;
            }
            String inputTag = source.tagId(material).toString();
            if (existing.contains(inputTag)) {
                continue;
            }
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "mekanism:crushing");
            recipe.add("input", RecipeJson.tag(inputTag, 1));
            recipe.add("output", RecipeJson.stack(dust, 1));
            recipes.put(RecipeJson.recipeId("mekanism:crushing", material.getName(), "from_" + source.getId().getPath()), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Mekanism: generated {} crushing recipes", count);
    }

    /**
     * Adds an enrichment chamber recipe from dust back to gem for every gem material, unless one already exists.
     */
    public static void generateEnriching(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                         UnificationMap map) {
        Set<String> existing = RecipeJson.inputTags(recipes, "mekanism:enriching", "input", map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Item gem = entry.getValue().get(TagPrefix.GEM);
            String inputTag = TagPrefix.DUST.tagId(material).toString();
            if (gem == null || !entry.getValue().containsKey(TagPrefix.DUST) || existing.contains(inputTag)) {
                continue;
            }
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "mekanism:enriching");
            recipe.add("input", RecipeJson.tag(inputTag, 1));
            recipe.add("output", RecipeJson.stack(gem, 1));
            recipes.put(RecipeJson.recipeId("mekanism:enriching", material.getName(), "gem_from_dust"), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Mekanism: generated {} enriching recipes", count);
    }

    /**
     * Adds enriched items, infuse type conversions and metallurgic infusing alloys.
     */
    public static void generateInfusing(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                        UnificationMap map) {
        List<Material> infused = MekanismCompat.getInfusedMaterials();
        Set<String> enriching = RecipeJson.inputTags(recipes, "mekanism:enriching", "input", map);
        int count = 0;
        for (Material material : infused) {
            Map<TagPrefix, Item> items = targets.getOrDefault(material, Map.of());
            Item enriched = items.get(TagPrefix.ENRICHED);
            if (enriched == null || !items.containsKey(TagPrefix.DUST)) {
                continue;
            }
            String chemical = MekanismCompat.infuseType(material).toString();
            TagPrefix source = items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : TagPrefix.DUST;
            String sourceTag = source.tagId(material).toString();
            if (!enriching.contains(sourceTag)) {
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", "mekanism:enriching");
                recipe.add("input", RecipeJson.tag(sourceTag, 1));
                recipe.add("output", RecipeJson.stack(enriched, 1));
                recipes.put(RecipeJson.recipeId("mekanism:enriching", material.getName(), "enriched_from_" + source.getId().getPath()), recipe);
                count++;
            }
            recipes.put(RecipeJson.recipeId("mekanism:chemical_conversion", material.getName(), "from_enriched"),
                    conversion(TagPrefix.ENRICHED.tagId(material).toString(), chemical, CHEMICAL_FROM_ENRICHED));
            recipes.put(RecipeJson.recipeId("mekanism:chemical_conversion", material.getName(), "from_dust"),
                    conversion(TagPrefix.DUST.tagId(material).toString(), chemical, CHEMICAL_PER_INFUSION));
            count += 2;
        }

        Set<Item> existing = new HashSet<>();
        recipes.values().forEach(recipe -> {
            if (RecipeJson.isType(recipe, "mekanism:metallurgic_infusing") && recipe.getAsJsonObject().get("output") instanceof JsonObject output
                    && output.get("id") instanceof JsonPrimitive id) {
                BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(id.getAsString()))
                        .ifPresent(item -> existing.add(map.getTarget(item).orElse(item)));
            }
        });
        for (Alloy alloy : ALLOYS) {
            Optional<String> chemical = alloy.chemical().contains(":")
                    ? Optional.of(alloy.chemical())
                    : material(alloy.chemical()).filter(infused::contains).map(material -> MekanismCompat.infuseType(material).toString());
            if (chemical.isEmpty()) {
                continue;
            }
            Map<TagPrefix, Item> outputs = material(alloy.output()).map(material -> targets.getOrDefault(material, Map.of())).orElse(Map.of());
            Item ingot = outputs.get(TagPrefix.INGOT);
            if (ingot == null || existing.contains(ingot)) {
                continue;
            }
            for (TagPrefix form : List.of(TagPrefix.INGOT, TagPrefix.DUST)) {
                Optional<Material> input = material(alloy.input()).filter(material -> targets.getOrDefault(material, Map.of()).containsKey(form));
                Optional<Item> output = Optional.ofNullable(outputs.get(form));
                if (input.isEmpty() || output.isEmpty()) {
                    continue;
                }
                JsonObject chemicalInput = new JsonObject();
                chemicalInput.addProperty("amount", alloy.chemicalAmount());
                chemicalInput.addProperty("chemical", chemical.get());
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", "mekanism:metallurgic_infusing");
                recipe.add("chemical_input", chemicalInput);
                recipe.add("item_input", RecipeJson.tag(form.tagId(input.get()).toString(), alloy.inputCount()));
                recipe.add("output", RecipeJson.stack(output.get(), alloy.outputCount()));
                recipe.addProperty("per_tick_usage", false);
                recipes.put(RecipeJson.recipeId("mekanism:metallurgic_infusing", alloy.output(), "from_" + form.getId().getPath()), recipe);
                count++;
            }
        }
        UniMats.LOGGER.debug("Mekanism: generated {} infusing recipes", count);
    }

    private static Optional<Material> material(String name) {
        return Material.get(UniMats.id(name));
    }

    private static JsonObject conversion(String inputTag, String chemical, int amount) {
        JsonObject output = new JsonObject();
        output.addProperty("amount", amount);
        output.addProperty("id", chemical);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "mekanism:chemical_conversion");
        recipe.add("input", RecipeJson.tag(inputTag, 1));
        recipe.add("output", output);
        return recipe;
    }

    private record Alloy(String output, String chemical, String input, int inputCount, int outputCount, int chemicalAmount) {
        private Alloy(String output, String chemical, String input, int inputCount, int outputCount) {
            this(output, chemical, input, inputCount, outputCount, CHEMICAL_PER_INFUSION);
        }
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
