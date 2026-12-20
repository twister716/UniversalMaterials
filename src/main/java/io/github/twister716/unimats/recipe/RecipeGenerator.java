package io.github.twister716.unimats.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.actuallyadditions.ActuallyAdditionsRecipes;
import io.github.twister716.unimats.compat.ae2.AE2Recipes;
import io.github.twister716.unimats.compat.enderio.EnderIOCompat;
import io.github.twister716.unimats.compat.envirotech.EnviroTechRecipes;
import io.github.twister716.unimats.compat.exu.ExURecipes;
import io.github.twister716.unimats.compat.kenergyengineering.KEnergyRecipes;
import io.github.twister716.unimats.compat.ltxi.LTXIRecipes;
import io.github.twister716.unimats.compat.mekanism.MekanismCompat;
import io.github.twister716.unimats.compat.mekanism.MekanismRecipes;
import io.github.twister716.unimats.compat.nuclearcraft.NuclearcraftRecipes;
import io.github.twister716.unimats.compat.oritech.OritechRecipes;
import io.github.twister716.unimats.compat.thaumaturge.ThaumaturgeCompat;
import io.github.twister716.unimats.compat.voltex.VoltexRecipes;
import io.github.twister716.unimats.content.UniMatsContent;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class RecipeGenerator {
    private static final Map<String, String> RECIPE_GROUPS = Map.of(
            "minecraft:crafting_shaped", "crafting",
            "minecraft:crafting_shapeless", "crafting",
            "minecraft:smelting", "smelting",
            "minecraft:blasting", "blasting"
    );
    private static final List<TagPrefix> ORES = List.of(TagPrefix.ORE, TagPrefix.DEEPSLATE_ORE, TagPrefix.NETHERRACK_ORE, TagPrefix.END_STONE_ORE);

    private static final String IRON_NUGGET = "c:nuggets/iron";

    private final UnificationMap map;
    private final Set<String> existing = new HashSet<>();
    private final Set<String> vanilla = new HashSet<>();
    private final Set<String> signatures = new HashSet<>();
    private final Set<String> cookingInputs = new HashSet<>();
    private boolean removeDuplicates;
    private final Map<ResourceLocation, JsonObject> generated = new LinkedHashMap<>();
    private int skipped;

    private RecipeGenerator(UnificationMap map) {
        this.map = map;
    }

    public static void generate(Map<ResourceLocation, JsonElement> recipes, UnificationMap map, boolean generate, boolean removeDuplicates) {
        RecipeGenerator generator = new RecipeGenerator(map);
        Map<String, List<ResourceLocation>> bySignature = new HashMap<>();
        recipes.forEach((id, recipe) -> {
            generator.signature(recipe)
                    .ifPresent(signature -> bySignature.computeIfAbsent(signature, key -> new ArrayList<>()).add(id));
            generator.cookingInput(recipe).ifPresent(generator.cookingInputs::add);
        });
        bySignature.forEach((signature, ids) -> {
            if (ids.stream().anyMatch(id -> id.getNamespace().equals("minecraft"))) {
                generator.vanilla.add(signature);
            }
            generator.existing.add(signature);
        });

        Map<Material, Map<TagPrefix, Item>> targets = new LinkedHashMap<>();
        UniMatsContent.forEachUnificationTarget((material, prefix, item) ->
                targets.computeIfAbsent(material, key -> new LinkedHashMap<>()).put(prefix, item));
        generator.removeDuplicates = removeDuplicates;
        if (generate) {
            targets.forEach(generator::addMaterial);
            if (EnderIOCompat.isLoaded()) {
                EnderIOCompat.generateRecipes(recipes, targets, generator.map);
            }
            if (VoltexRecipes.isLoaded()) {
                VoltexRecipes.generate(recipes, targets, generator.map);
            }
            if (AE2Recipes.isLoaded()) {
                AE2Recipes.generate(recipes, targets, generator.map);
            }
            if (ExURecipes.isLoaded()) {
                ExURecipes.generate(recipes, targets, generator.map);
            }
            if (EnviroTechRecipes.isLoaded()) {
                EnviroTechRecipes.process(recipes, targets, generator.map);
            }
            if (LTXIRecipes.isLoaded()) {
                LTXIRecipes.generate(recipes, targets, generator.map);
            }
            if (ActuallyAdditionsRecipes.isLoaded()) {
                ActuallyAdditionsRecipes.generate(recipes, targets, generator.map);
            }
            if (NuclearcraftRecipes.isLoaded()) {
                NuclearcraftRecipes.generate(recipes, targets, generator.map);
            }
            if (OritechRecipes.isLoaded()) {
                OritechRecipes.generate(recipes, targets, generator.map);
            }
            if (KEnergyRecipes.isLoaded()) {
                KEnergyRecipes.generate(recipes, targets, generator.map);
            }
            if (ThaumaturgeCompat.isLoaded()) {
                ThaumaturgeCompat.generateRecipes(recipes, targets, generator.map);
            }
            if (MekanismCompat.isLoaded()) {
                MekanismRecipes.generate(recipes, targets);
                MekanismRecipes.generateCrushing(recipes, targets, generator.map);
                MekanismRecipes.generateEnriching(recipes, targets, generator.map);
                MekanismRecipes.generateInfusing(recipes, targets, generator.map);
            }
            Grindings.generate(recipes);
        }

        int removed = 0;
        if (removeDuplicates) {
            for (Map.Entry<String, List<ResourceLocation>> entry : bySignature.entrySet()) {
                List<ResourceLocation> ids = new ArrayList<>(entry.getValue());
                ids.sort(Comparator.comparing((ResourceLocation id) -> !id.getNamespace().equals("minecraft")).thenComparing(ResourceLocation::toString));
                boolean replacedByUm = generator.signatures.contains(entry.getKey());
                for (int i = replacedByUm ? 0 : 1; i < ids.size(); i++) {
                    recipes.remove(ids.get(i));
                    removed++;
                }
            }
        }

        generator.generated.forEach(recipes::putIfAbsent);
        UniMats.LOGGER.debug("Generated {} recipes, skipped {} already provided, removed {} duplicates",
                generator.generated.size(), generator.skipped, removed);
    }

    private void addMaterial(Material material, Map<TagPrefix, Item> items) {
        Item ingot = items.get(TagPrefix.INGOT);
        boolean compression = ingot != null && !material.hasFlag(MaterialFlags.NO_COMPRESSION_RECIPES);
        if (compression && items.containsKey(TagPrefix.NUGGET)) {
            shapeless(material, "ingot_from_nugget", RecipeJson.tag(material, TagPrefix.NUGGET), 9, ingot, 1);
            shapeless(material, "nugget_from_ingot", RecipeJson.tag(material, TagPrefix.INGOT), 1, items.get(TagPrefix.NUGGET), 9);
        }
        if (compression && items.containsKey(TagPrefix.BLOCK)) {
            shaped(material, "block_from_ingot", RecipeJson.tag(material, TagPrefix.INGOT), List.of("###", "###", "###"), items.get(TagPrefix.BLOCK), 1);
            if (material.getExistingItem(TagPrefix.BLOCK).isEmpty()) {
                shapeless(material, "ingot_from_block", RecipeJson.tag(material, TagPrefix.BLOCK), 1, ingot, 9);
            }
        }
        Item dust = items.get(TagPrefix.DUST);
        if (dust != null && items.containsKey(TagPrefix.SMALL_DUST)) {
            shapeless(material, "dust_from_small_dust", RecipeJson.tag(material, TagPrefix.SMALL_DUST), 4, dust, 1);
            shapeless(material, "small_dust_from_dust", RecipeJson.tag(material, TagPrefix.DUST), 1, items.get(TagPrefix.SMALL_DUST), 4);
        }
        if (dust != null && items.containsKey(TagPrefix.TINY_DUST)) {
            shapeless(material, "dust_from_tiny_dust", RecipeJson.tag(material, TagPrefix.TINY_DUST), 9, dust, 1);
            shapeless(material, "tiny_dust_from_dust", RecipeJson.tag(material, TagPrefix.DUST), 1, items.get(TagPrefix.TINY_DUST), 9);
        }
        if (items.containsKey(TagPrefix.RAW) && items.containsKey(TagPrefix.RAW_BLOCK)) {
            shaped(material, "raw_block_from_raw", RecipeJson.tag(material, TagPrefix.RAW), List.of("###", "###", "###"), items.get(TagPrefix.RAW_BLOCK), 1);
            shapeless(material, "raw_from_raw_block", RecipeJson.tag(material, TagPrefix.RAW_BLOCK), 1, items.get(TagPrefix.RAW), 9);
        }
        if (ingot != null) {
            if (items.containsKey(TagPrefix.RAW)) {
                cooking(material, "ingot_from_raw", RecipeJson.tag(material, TagPrefix.RAW), ingot, 0.7F);
            }
            if (ORES.stream().anyMatch(items::containsKey)) {
                cooking(material, "ingot_from_ore", RecipeJson.tag(material, TagPrefix.ORE), ingot, 0.7F);
            }
            if (items.containsKey(TagPrefix.DUST)) {
                cooking(material, "ingot_from_dust", RecipeJson.tag(material, TagPrefix.DUST), ingot, 0.0F);
            }
        }
        Item gem = items.get(TagPrefix.GEM);
        if (gem != null && dust != null && !MekanismCompat.isLoaded()) {
            cooking(material, "gem_from_dust", RecipeJson.tag(material, TagPrefix.DUST), gem, 0.0F);
        }
        if (ingot != null) {
            if (items.containsKey(TagPrefix.PLATE) && !isModOwned(material, TagPrefix.PLATE)) {
                shaped(material, "plate_from_ingot", RecipeJson.tag(material, TagPrefix.INGOT), List.of("##"), items.get(TagPrefix.PLATE), 1);
            }
            if (items.containsKey(TagPrefix.ROD) && !isModOwned(material, TagPrefix.ROD)) {
                shaped(material, "rod_from_ingot", RecipeJson.tag(material, TagPrefix.INGOT), List.of("#", "#"), items.get(TagPrefix.ROD), 2);
            }
            if (items.containsKey(TagPrefix.GEAR) && !isModOwned(material, TagPrefix.GEAR)) {
                shaped(material, "gear_from_ingot", Map.of('#', RecipeJson.tag(material, TagPrefix.INGOT), 'n', IRON_NUGGET),
                        List.of("n#n", "# #", "n#n"), items.get(TagPrefix.GEAR), 1);
            }
        }
    }

    private static boolean isModOwned(Material material, TagPrefix prefix) {
        return material.getExistingItem(prefix).filter(item -> !item.getNamespace().equals("minecraft")).isPresent();
    }

    private void shaped(Material material, String name, String input, List<String> pattern, Item output, int count) {
        shaped(material, name, Map.of('#', input), pattern, output, count);
    }

    private void shaped(Material material, String name, Map<Character, String> inputs, List<String> pattern, Item output, int count) {
        JsonObject key = new JsonObject();
        inputs.forEach((symbol, input) -> key.add(String.valueOf(symbol), RecipeJson.tag(input)));
        JsonArray rows = new JsonArray();
        pattern.forEach(rows::add);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "misc");
        recipe.add("key", key);
        recipe.add("pattern", rows);
        recipe.add("result", RecipeJson.stack(output, count));
        add(material, "minecraft:crafting", name, recipe);
    }

    private void shapeless(Material material, String name, String input, int inputCount, Item output, int count) {
        JsonArray ingredients = new JsonArray();
        for (int i = 0; i < inputCount; i++) {
            ingredients.add(RecipeJson.tag(input));
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", "misc");
        recipe.add("ingredients", ingredients);
        recipe.add("result", RecipeJson.stack(output, count));
        add(material, "minecraft:crafting", name, recipe);
    }

    private void cooking(Material material, String name, String input, Item output, float experience) {
        for (String type : List.of("smelting", "blasting")) {
            if (cookingInputs.contains(type + "|#" + input)) {
                skipped++;
                continue;
            }
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:" + type);
            recipe.addProperty("category", "misc");
            recipe.add("ingredient", RecipeJson.tag(input));
            recipe.addProperty("experience", experience);
            recipe.addProperty("cookingtime", type.equals("smelting") ? 200 : 100);
            recipe.add("result", RecipeJson.stack(output, 1));
            add(material, "minecraft:" + type, name, recipe);
        }
    }

    private void add(Material material, String type, String name, JsonObject recipe) {
        Optional<String> signature = signature(recipe);
        if (signature.isPresent()) {
            boolean keepExisting = removeDuplicates ? vanilla.contains(signature.get()) : existing.contains(signature.get());
            if (keepExisting) {
                skipped++;
                return;
            }
            signatures.add(signature.get());
        }
        generated.put(RecipeJson.recipeId(type, material.getName(), name), recipe);
    }

    private Optional<String> cookingInput(JsonElement element) {
        if (!(element instanceof JsonObject recipe) || !(recipe.get("type") instanceof JsonPrimitive type)) {
            return Optional.empty();
        }
        String group = RECIPE_GROUPS.get(type.getAsString());
        if (!"smelting".equals(group) && !"blasting".equals(group)) {
            return Optional.empty();
        }
        return ingredientKey(recipe.get("ingredient")).map(key -> group + "|" + key);
    }

    private Optional<String> signature(JsonElement element) {
        if (!(element instanceof JsonObject recipe)) {
            return Optional.empty();
        }
        String group = recipe.get("type") instanceof JsonPrimitive type ? RECIPE_GROUPS.get(type.getAsString()) : null;
        if (group == null) {
            return Optional.empty();
        }
        Optional<String> output = output(recipe.get("result"));
        Map<String, Integer> inputs = new TreeMap<>();
        boolean valid = switch (group) {
            case "crafting" -> recipe.has("key") ? shapedInputs(recipe, inputs) : shapelessInputs(recipe, inputs);
            default -> addInput(recipe.get("ingredient"), 1, inputs);
        };
        if (output.isEmpty() || !valid || inputs.isEmpty()) {
            return Optional.empty();
        }
        StringBuilder signature = new StringBuilder(group).append('|').append(output.get()).append('|');
        inputs.forEach((input, count) -> signature.append(input).append('*').append(count).append(','));
        return Optional.of(signature.toString());
    }

    private boolean shapedInputs(JsonObject recipe, Map<String, Integer> inputs) {
        if (!(recipe.get("key") instanceof JsonObject key) || !(recipe.get("pattern") instanceof JsonArray pattern)) {
            return false;
        }
        Map<Character, Integer> counts = new HashMap<>();
        for (JsonElement row : pattern) {
            for (char symbol : row.getAsString().toCharArray()) {
                if (symbol != ' ') {
                    counts.merge(symbol, 1, Integer::sum);
                }
            }
        }
        for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
            if (!addInput(key.get(String.valueOf(entry.getKey())), entry.getValue(), inputs)) {
                return false;
            }
        }
        return true;
    }

    private boolean shapelessInputs(JsonObject recipe, Map<String, Integer> inputs) {
        if (!(recipe.get("ingredients") instanceof JsonArray ingredients)) {
            return false;
        }
        for (JsonElement ingredient : ingredients) {
            if (!addInput(ingredient, 1, inputs)) {
                return false;
            }
        }
        return true;
    }

    private boolean addInput(JsonElement ingredient, int count, Map<String, Integer> inputs) {
        Optional<String> key = ingredientKey(ingredient);
        key.ifPresent(value -> inputs.merge(value, count, Integer::sum));
        return key.isPresent();
    }

    private Optional<String> ingredientKey(JsonElement element) {
        if (element instanceof JsonArray array) {
            Set<String> options = new TreeSet<>();
            for (JsonElement option : array) {
                Optional<String> key = ingredientKey(option);
                if (key.isEmpty()) {
                    return Optional.empty();
                }
                options.add(key.get());
            }
            return options.size() == 1 ? Optional.of(options.iterator().next()) : Optional.of("[" + String.join("|", options) + "]");
        }
        if (element instanceof JsonObject object) {
            if (object.get("tag") instanceof JsonPrimitive tag) {
                return Optional.of("#" + tag.getAsString());
            }
            if (object.get("item") instanceof JsonPrimitive item) {
                return Optional.of(normalizeIngredient(item.getAsString()));
            }
        }
        return Optional.empty();
    }

    private Optional<String> output(JsonElement element) {
        String id = null;
        int count = 1;
        if (element instanceof JsonPrimitive primitive) {
            id = primitive.getAsString();
        } else if (element instanceof JsonObject object) {
            JsonElement value = object.has("id") ? object.get("id") : object.get("item");
            id = value != null && value.isJsonPrimitive() ? value.getAsString() : null;
            if (object.get("count") instanceof JsonPrimitive amount && amount.isNumber()) {
                count = amount.getAsInt();
            }
        }
        int finalCount = count;
        String data = element instanceof JsonObject object ? outputData(object) : "";
        return Optional.ofNullable(id).map(value -> normalizeItem(value) + "x" + finalCount + data);
    }

    private static String outputData(JsonObject stack) {
        StringBuilder data = new StringBuilder();
        for (String key : List.of("components", "nbt", "tag")) {
            if (stack.has(key)) {
                data.append('{').append(key).append('=').append(stack.get(key)).append('}');
            }
        }
        return data.toString();
    }

    private String normalizeItem(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return id;
        }
        return BuiltInRegistries.ITEM.getOptional(location)
                .flatMap(map::getTarget)
                .map(target -> BuiltInRegistries.ITEM.getKey(target).toString())
                .orElse(location.toString());
    }

    private String normalizeIngredient(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return id;
        }
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(location);
        return item.flatMap(map::getTag)
                .or(() -> item.flatMap(map::getTagOfTarget))
                .map(tag -> "#" + tag.location())
                .orElse(location.toString());
    }
}
