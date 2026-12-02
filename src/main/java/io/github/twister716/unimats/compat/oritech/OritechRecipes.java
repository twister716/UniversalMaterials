package io.github.twister716.unimats.compat.oritech;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.Alloys;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class OritechRecipes {
    public static final String MOD_ID = "oritech";
    private static final String PULVERIZER = MOD_ID + ":pulverizer";
    private static final String GRINDER = MOD_ID + ":grinder";
    private static final String CENTRIFUGE = MOD_ID + ":centrifuge";
    private static final String CENTRIFUGE_FLUID = MOD_ID + ":centrifuge_fluid";
    private static final String ATOMIC_FORGE = MOD_ID + ":atomic_forge";
    private static final String FOUNDRY = MOD_ID + ":foundry";
    private static final String DEEP_DRILL = MOD_ID + ":deep_drill";
    private static final String FLUXITE = "c:gems/fluxite";
    private static final String WATER = "minecraft:water";
    private static final String SULFURIC_ACID = MOD_ID + ":still_sulfuric_acid";
    private static final String MINERAL_SLURRY = MOD_ID + ":still_mineral_slurry";
    private static final int PULVERIZER_TIME = 100;
    private static final int GRINDER_TIME = 40;
    private static final int CENTRIFUGE_TIME = 100;
    private static final int CENTRIFUGE_FLUID_TIME = 150;
    private static final int ATOMIC_FORGE_TIME = 20;
    private static final int FOUNDRY_TIME = 80;
    private static final int DEEP_DRILL_TIME = 1;

    private static final Map<Material, Boolean> NATIVE = new ConcurrentHashMap<>();
    private static final List<String> COMPAT_TYPES = List.of(PULVERIZER, GRINDER, CENTRIFUGE, CENTRIFUGE_FLUID);

    private final Map<ResourceLocation, JsonElement> recipes;
    private final UnificationMap map;
    private int count;

    private OritechRecipes(Map<ResourceLocation, JsonElement> recipes, UnificationMap map) {
        this.recipes = recipes;
        this.map = map;
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    /**
     * Whether Oritech processes this material with its own gems and clumps, which are then kept as they are.
     */
    public static boolean isNative(Material material) {
        return NATIVE.computeIfAbsent(material, OritechRecipes::hasOwnGem);
    }

    private static boolean hasOwnGem(Material material) {
        return Platform.INSTANCE.getModSources().stream()
                .filter(source -> source.modId().equals(MOD_ID))
                .map(ModSource::root)
                .findFirst()
                .map(root -> Files.exists(root.resolve("assets/" + MOD_ID + "/models/item/" + material.getName() + "_gem.json")))
                .orElse(false);
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        OritechRecipes generator = new OritechRecipes(recipes, map);
        generator.removeCompatProcessing(targets);
        Set<String> pulverizer = generator.inputTags(PULVERIZER);
        Set<String> grinder = generator.inputTags(GRINDER);
        Set<String> centrifuge = generator.inputTags(CENTRIFUGE);
        Set<String> centrifugeFluid = generator.inputTags(CENTRIFUGE_FLUID);
        Set<String> atomicForge = generator.inputTags(ATOMIC_FORGE);
        Set<String> foundry = generator.inputTags(FOUNDRY);
        Set<String> deepDrill = generator.inputTags(DEEP_DRILL);
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            generator.crushing(PULVERIZER, PULVERIZER_TIME, entry.getKey(), entry.getValue(), targets, pulverizer, false);
            generator.crushing(GRINDER, GRINDER_TIME, entry.getKey(), entry.getValue(), targets, grinder, true);
            generator.refining(entry.getKey(), entry.getValue(), targets, centrifuge, centrifugeFluid, atomicForge, foundry);
            generator.deepDrill(entry.getKey(), entry.getValue(), deepDrill);
        }
        generator.alloys(targets);
        UniMats.LOGGER.debug("Oritech: generated {} recipes", generator.count);
    }

    private void removeCompatProcessing(Map<Material, Map<TagPrefix, Item>> targets) {
        Set<String> replaced = new HashSet<>();
        targets.forEach((material, items) -> {
            if (items.containsKey(TagPrefix.SMALL_CLUMP) && items.containsKey(TagPrefix.REFINED_GEM) && !isNative(material)) {
                replaced.add(tag(material, TagPrefix.ORE));
                replaced.add(tag(material, TagPrefix.RAW));
                replaced.add(tag(material, TagPrefix.CLUMP));
            }
        });
        int removed = 0;
        for (var iterator = recipes.entrySet().iterator(); iterator.hasNext(); ) {
            var entry = iterator.next();
            if (!entry.getKey().getNamespace().equals(MOD_ID) || !entry.getKey().getPath().contains("compat/")
                    || COMPAT_TYPES.stream().noneMatch(type -> RecipeJson.isType(entry.getValue(), type))
                    || !(entry.getValue().getAsJsonObject().get("ingredients") instanceof JsonArray ingredients) || ingredients.isEmpty()) {
                continue;
            }
            if (RecipeJson.inputTag(ingredients.get(0), map).filter(replaced::contains).isPresent()) {
                iterator.remove();
                removed++;
            }
        }
        UniMats.LOGGER.debug("Oritech: replaced {} compat processing recipes", removed);
    }

    private static Optional<Item> clump(Material material, Map<TagPrefix, Item> items) {
        return Optional.ofNullable(items.get(TagPrefix.CLUMP))
                .or(() -> BuiltInRegistries.ITEM.getOptional(UniMats.id("mekanism", "clump_" + material.getName())));
    }

    private void crushing(String type, int time, Material material, Map<TagPrefix, Item> items,
                          Map<Material, Map<TagPrefix, Item>> targets, Set<String> existing, boolean grinder) {
        Item dust = items.get(TagPrefix.DUST);
        Item raw = items.get(TagPrefix.RAW);
        Map<TagPrefix, Item> byproduct = byproduct(material, targets);
        String machine = type.substring(MOD_ID.length() + 1);
        if (material.hasOre() && raw != null && existing.add(tag(material, TagPrefix.ORE))) {
            List<JsonObject> results = new ArrayList<>(List.of(RecipeJson.stack(raw, 2)));
            if (grinder && byproduct.containsKey(TagPrefix.RAW)) {
                results.add(RecipeJson.stack(byproduct.get(TagPrefix.RAW), 1));
            }
            put(machine, material, "ore", machine(type, time, List.of(tag(material, TagPrefix.ORE)), results));
        }
        if (raw != null && existing.add(tag(material, TagPrefix.RAW))) {
            List<JsonObject> results = new ArrayList<>();
            Item clump = clump(material, items).orElse(null);
            Item smallClump = items.get(TagPrefix.SMALL_CLUMP);
            if (grinder && clump != null && smallClump != null) {
                results.add(RecipeJson.stack(clump, 1));
                results.add(RecipeJson.stack(smallClump, 3));
                if (byproduct.containsKey(TagPrefix.SMALL_CLUMP)) {
                    results.add(RecipeJson.stack(byproduct.get(TagPrefix.SMALL_CLUMP), 2));
                }
            } else if (dust != null) {
                results.add(RecipeJson.stack(dust, 1));
                if (items.containsKey(TagPrefix.TINY_DUST)) {
                    results.add(RecipeJson.stack(items.get(TagPrefix.TINY_DUST), 3));
                }
            }
            if (!results.isEmpty()) {
                put(machine, material, "raw", machine(type, time, List.of(tag(material, TagPrefix.RAW)), results));
            }
        }
        if (dust == null) {
            return;
        }
        TagPrefix solid = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
        if (solid != null && existing.add(tag(material, solid))) {
            put(machine, material, solid.getId().getPath(), machine(type, time, List.of(tag(material, solid)), List.of(RecipeJson.stack(dust, 1))));
        }
        Item tiny = items.get(TagPrefix.TINY_DUST);
        if (tiny != null && items.containsKey(TagPrefix.NUGGET) && existing.add(tag(material, TagPrefix.NUGGET))) {
            put(machine, material, "nugget", machine(type, time, List.of(tag(material, TagPrefix.NUGGET)), List.of(RecipeJson.stack(tiny, 1))));
        }
    }

    private void refining(Material material, Map<TagPrefix, Item> items, Map<Material, Map<TagPrefix, Item>> targets,
                          Set<String> centrifuge, Set<String> centrifugeFluid, Set<String> atomicForge, Set<String> foundry) {
        Item clump = clump(material, items).orElse(null);
        Item gem = items.get(TagPrefix.REFINED_GEM);
        if (clump == null || gem == null) {
            return;
        }
        String clumpTag = tag(material, TagPrefix.CLUMP);
        String gemTag = tag(material, TagPrefix.REFINED_GEM);
        Item smallClump = items.get(TagPrefix.SMALL_CLUMP);
        if (smallClump != null) {
            JsonArray ingredients = new JsonArray();
            for (int i = 0; i < 9; i++) {
                ingredients.add(RecipeJson.tag(tag(material, TagPrefix.SMALL_CLUMP)));
            }
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shapeless");
            recipe.addProperty("category", "misc");
            recipe.add("ingredients", ingredients);
            recipe.add("result", RecipeJson.stack(clump, 1));
            recipes.putIfAbsent(UniMats.id(MOD_ID + "/crafting/" + material.getName() + "_clump_from_small_clump"), recipe);
        }
        if (centrifuge.add(clumpTag)) {
            List<JsonObject> results = new ArrayList<>(List.of(RecipeJson.stack(gem, 1)));
            Item byproductDust = byproduct(material, targets).get(TagPrefix.TINY_DUST);
            if (byproductDust != null) {
                results.add(RecipeJson.stack(byproductDust, 2));
            }
            put("centrifuge", material, "clump", machine(CENTRIFUGE, CENTRIFUGE_TIME, List.of(clumpTag), results));
        }
        if (centrifugeFluid.add(clumpTag)) {
            JsonObject water = machine(CENTRIFUGE_FLUID, CENTRIFUGE_FLUID_TIME, List.of(clumpTag), List.of(RecipeJson.stack(gem, 2)));
            water.add("fluidInput", fluid(WATER, null));
            put("centrifuge_fluid", material, "clump", water);

            JsonObject acid = machine(CENTRIFUGE_FLUID, CENTRIFUGE_FLUID_TIME, List.of(clumpTag), List.of(RecipeJson.stack(gem, 3)));
            acid.add("fluidInput", fluid(SULFURIC_ACID, null));
            JsonArray outputs = new JsonArray();
            outputs.add(fluid(MINERAL_SLURRY, 250));
            acid.add("fluidOutputs", outputs);
            put("centrifuge_fluid", material, "clump_acid", acid);
        }
        Item dust = items.get(TagPrefix.DUST);
        if (dust != null && atomicForge.add(gemTag)) {
            put("atomic_forge", material, "gem", machine(ATOMIC_FORGE, ATOMIC_FORGE_TIME, List.of(gemTag, FLUXITE, FLUXITE), List.of(RecipeJson.stack(dust, 2))));
        }
        Item ingot = items.get(TagPrefix.INGOT);
        if (ingot != null && foundry.add(gemTag)) {
            put("foundry", material, "gem", machine(FOUNDRY, FOUNDRY_TIME, List.of(gemTag, gemTag), List.of(RecipeJson.stack(ingot, 3))));
            for (String cooking : List.of("smelting", "blasting")) {
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", "minecraft:" + cooking);
                recipe.addProperty("category", "misc");
                recipe.addProperty("cookingtime", cooking.equals("smelting") ? 200 : 100);
                recipe.addProperty("experience", 1.0F);
                recipe.add("ingredient", RecipeJson.tag(gemTag));
                recipe.add("result", RecipeJson.stack(ingot, 1));
                recipes.putIfAbsent(UniMats.id(MOD_ID + "/" + cooking + "/" + material.getName() + "_ingot_from_gem"), recipe);
            }
        }
    }

    private void deepDrill(Material material, Map<TagPrefix, Item> items, Set<String> existing) {
        Item raw = items.get(TagPrefix.RAW);
        if (raw != null && items.containsKey(TagPrefix.RESOURCE_NODE) && existing.add(tag(material, TagPrefix.RESOURCE_NODE))) {
            put("deep_drill", material, "resource_node",
                    machine(DEEP_DRILL, DEEP_DRILL_TIME, List.of(tag(material, TagPrefix.RESOURCE_NODE)), List.of(RecipeJson.stack(raw, 1))));
        }
    }

    private void alloys(Map<Material, Map<TagPrefix, Item>> targets) {
        Set<Item> existing = new HashSet<>();
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, FOUNDRY) && RecipeJson.conditionsMet(element.getAsJsonObject())
                    && element.getAsJsonObject().get("results") instanceof JsonArray results) {
                results.forEach(result -> {
                    if (result instanceof JsonObject stack && stack.get("id") instanceof JsonPrimitive id) {
                        Optional.ofNullable(ResourceLocation.tryParse(id.getAsString())).flatMap(BuiltInRegistries.ITEM::getOptional)
                                .ifPresent(item -> existing.add(map.getTarget(item).orElse(item)));
                    }
                });
            }
        }
        for (Alloys.Alloy alloy : Alloys.all(recipes, targets, map)) {
            Item ingot = Material.get(UniMats.id(alloy.output()))
                    .map(material -> targets.getOrDefault(material, Map.of()).get(TagPrefix.INGOT))
                    .orElse(null);
            if (ingot == null || existing.contains(ingot)) {
                continue;
            }
            for (Map<String, Integer> variant : alloy.variants()) {
                if (variant.size() != 2) {
                    continue;
                }
                int inputs = variant.values().stream().mapToInt(Integer::intValue).sum();
                int output = Math.max(1, Math.round(alloy.count() * 2.0F / inputs));
                JsonArray ingredients = new JsonArray();
                variant.keySet().forEach(key -> ingredients.add(ingredient(key)));
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", FOUNDRY);
                recipe.add("ingredients", ingredients);
                JsonArray results = new JsonArray();
                results.add(RecipeJson.stack(ingot, output));
                recipe.add("results", results);
                recipe.addProperty("time", FOUNDRY_TIME);
                recipes.put(UniMats.id(MOD_ID + "/foundry/" + alloy.output()), recipe);
                count++;
                break;
            }
        }
    }

    private static JsonObject ingredient(String key) {
        JsonObject ingredient = Alloys.ingredient(key, 1);
        ingredient.remove("count");
        return ingredient;
    }

    private static Map<TagPrefix, Item> byproduct(Material material, Map<Material, Map<TagPrefix, Item>> targets) {
        return material.getByproducts().stream().findFirst().map(other -> targets.getOrDefault(other, Map.of())).orElse(Map.of());
    }

    private Set<String> inputTags(String type) {
        Set<String> tags = new HashSet<>();
        for (JsonElement element : recipes.values()) {
            if (RecipeJson.isType(element, type) && RecipeJson.conditionsMet(element.getAsJsonObject())
                    && element.getAsJsonObject().get("ingredients") instanceof JsonArray ingredients && !ingredients.isEmpty()) {
                RecipeJson.inputTag(ingredients.get(0), map).ifPresent(tags::add);
            }
        }
        return tags;
    }

    private static JsonObject machine(String type, int time, List<String> inputs, List<JsonObject> results) {
        JsonArray ingredients = new JsonArray();
        inputs.forEach(input -> ingredients.add(RecipeJson.tag(input)));
        JsonArray outputs = new JsonArray();
        results.forEach(outputs::add);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", type);
        recipe.add("ingredients", ingredients);
        recipe.add("results", outputs);
        recipe.addProperty("time", time);
        return recipe;
    }

    private static JsonObject fluid(String id, @Nullable Integer amount) {
        JsonObject fluid = new JsonObject();
        if (amount != null) {
            fluid.addProperty("amount", amount);
        }
        fluid.addProperty("fluid", id);
        return fluid;
    }

    private static String tag(Material material, TagPrefix prefix) {
        return prefix.tagId(material).toString();
    }

    private void put(String machine, Material material, String source, JsonObject recipe) {
        recipes.put(UniMats.id(MOD_ID + "/" + machine + "/" + material.getName() + "_from_" + source), recipe);
        count++;
    }
}
