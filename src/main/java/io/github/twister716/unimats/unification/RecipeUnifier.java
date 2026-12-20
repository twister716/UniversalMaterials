package io.github.twister716.unimats.unification;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.compat.avaritia.AvaritiaSingularities;
import io.github.twister716.unimats.config.UniMatsConfig;
import io.github.twister716.unimats.recipe.RecipeGenerator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.Item;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

public final class RecipeUnifier {
    private static final String PRODUCT_KEY = "itemProducts";
    static final Set<String> OUTPUT_KEYS = Set.of("result", "results", "output", "outputs",
            "byproduct", "byproducts", "secondary_output", "secondaryOutput", "item_results", "item_output", "guaranteed_outputs", "chance_outputs", PRODUCT_KEY);
    private static final Set<String> STACK_ID_KEYS = Set.of("id", "item");
    private static final Set<String> INGREDIENT_EXTRA_KEYS = Set.of("count", "consume_chance");
    private static final String KEYED_FORM = "form";
    private static final String KEYED_ID = "key";
    private static final String KEYED_STATIC = "static";
    private static final String KEYED_TAG = "tag";

    private final UnificationMap map;
    private final boolean outputs;
    private final boolean inputs;
    private final boolean inputsAsItem;
    private int outputCount;
    private int inputCount;

    private RecipeUnifier(UnificationMap map, UniMatsConfig.Unification config) {
        this.map = map;
        this.outputs = config.recipeOutputs();
        this.inputs = config.recipeInputs();
        this.inputsAsItem = config.recipeInputsAsUnifiedItem();
    }

    public static void unify(Map<ResourceLocation, JsonElement> recipes, ResourceManager resourceManager) {
        UnificationMap map = UnificationMap.build(LoadedItemTags.take().orElseGet(() -> loadTags(resourceManager)));
        UniMats.LOGGER.debug("Built unification map with {} items", map.size());

        UniMatsConfig settings = UniMatsConfig.get();
        UniMatsConfig.Unification config = settings.getUnification();
        boolean removeDuplicates = settings.isRemoveDuplicateRecipes() && config.recipeOutputs();
        if (settings.isGenerateRecipes() || removeDuplicates) {
            RecipeGenerator.generate(recipes, map, settings.isGenerateRecipes(), removeDuplicates);
        }
        if (settings.isGenerateRecipes() && AvaritiaSingularities.isLoaded()) {
            AvaritiaSingularities.generateRecipes(recipes, resourceManager, map);
        }

        if (map.size() > 0 && (config.recipeOutputs() || config.recipeInputs())) {
            RecipeUnifier unifier = new RecipeUnifier(map, config);
            recipes.values().forEach(unifier::unifyRecipe);
            UniMats.LOGGER.info("Unified {} recipe outputs and {} recipe inputs", unifier.outputCount, unifier.inputCount);
        }
        if (config.recipeInputs()) {
            CoalDusts.apply(recipes, map);
        }
    }

    private static Function<ResourceLocation, Collection<Item>> loadTags(ResourceManager resourceManager) {
        TagLoader<Item> loader = new TagLoader<>(BuiltInRegistries.ITEM::getOptional, CommonTags.ITEM_TAG_DIR);
        var tags = loader.loadAndBuild(resourceManager);
        return id -> {
            Collection<Item> items = tags.get(id);
            return items == null ? List.of() : items;
        };
    }

    private void unifyRecipe(JsonElement recipe) {
        if (!recipe.isJsonObject()) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : recipe.getAsJsonObject().entrySet()) {
            if (entry.getKey().equals(PRODUCT_KEY)) {
                if (outputs) {
                    replaceProducts(entry.getValue());
                }
            } else if (OUTPUT_KEYS.contains(entry.getKey())) {
                if (outputs) {
                    replaceOutputs(entry.getValue());
                }
            } else if (inputs) {
                JsonElement replaced = replaceIngredient(entry.getValue());
                if (replaced != null) {
                    entry.setValue(replaced);
                } else {
                    replaceInputs(entry.getValue());
                }
            }
        }
    }

    private void replaceProducts(JsonElement element) {
        if (!(element instanceof JsonArray products)) {
            return;
        }
        for (JsonElement product : products) {
            if (!(product instanceof JsonObject stack) || !(stack.get("ingredient") instanceof JsonObject ingredient) || ingredient.size() != 1) {
                continue;
            }
            Optional<Item> target = ingredient.get("tag") instanceof JsonPrimitive tag
                    ? Optional.ofNullable(ResourceLocation.tryParse(tag.getAsString())).flatMap(map::getTargetForTag)
                    : findItem(ingredient.get("item")).flatMap(map::getTarget);
            target.ifPresent(item -> {
                JsonObject replaced = new JsonObject();
                replaced.addProperty("item", BuiltInRegistries.ITEM.getKey(item).toString());
                stack.add("ingredient", replaced);
                outputCount++;
            });
        }
    }

    private void replaceOutputs(JsonElement element) {
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(this::replaceOutputs);
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        if (isKeyedItem(object, KEYED_STATIC)) {
            findItem(object.get(KEYED_ID)).flatMap(map::getTarget).ifPresent(target -> {
                object.addProperty(KEYED_ID, BuiltInRegistries.ITEM.getKey(target).toString());
                outputCount++;
            });
            return;
        }
        if (STACK_ID_KEYS.stream().noneMatch(object::has) && object.get("tag") instanceof JsonPrimitive tag) {
            Optional.ofNullable(ResourceLocation.tryParse(tag.getAsString())).flatMap(map::getTargetForTag).ifPresent(target -> {
                object.remove("tag");
                object.addProperty("id", BuiltInRegistries.ITEM.getKey(target).toString());
                outputCount++;
            });
        }
        for (String key : STACK_ID_KEYS) {
            findItem(object.get(key)).flatMap(map::getTarget).ifPresent(target -> {
                object.addProperty(key, BuiltInRegistries.ITEM.getKey(target).toString());
                outputCount++;
            });
        }
        object.entrySet().forEach(entry -> replaceOutputs(entry.getValue()));
    }

    private void replaceInputs(JsonElement element) {
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                JsonElement replaced = replaceIngredient(array.get(i));
                if (replaced != null) {
                    array.set(i, replaced);
                } else {
                    replaceInputs(array.get(i));
                }
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            JsonElement replaced = replaceIngredient(entry.getValue());
            if (replaced != null) {
                entry.setValue(replaced);
            } else {
                replaceInputs(entry.getValue());
            }
        }
    }

    private JsonElement replaceIngredient(JsonElement element) {
        if (!element.isJsonObject()) {
            return null;
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has(KEYED_FORM)) {
            return replaceKeyedIngredient(object);
        }
        if (object.size() != 1) {
            return replaceCountedIngredient(object);
        }
        if (object.has("tag")) {
            return inputsAsItem ? replaceTagIngredient(object.get("tag")) : null;
        }
        if (!object.has("item")) {
            return null;
        }
        Optional<Item> item = findItem(object.get("item"));
        if (item.isEmpty() || map.getTarget(item.get()).isEmpty()) {
            return null;
        }

        JsonObject ingredient = new JsonObject();
        if (inputsAsItem) {
            ingredient.addProperty("item", BuiltInRegistries.ITEM.getKey(map.getTarget(item.get()).get()).toString());
        } else {
            ingredient.addProperty("tag", map.getTag(item.get()).get().location().toString());
        }
        inputCount++;
        return ingredient;
    }

    private JsonElement replaceCountedIngredient(JsonObject object) {
        if (object.keySet().stream().anyMatch(key -> !key.equals("item") && !key.equals("tag") && !INGREDIENT_EXTRA_KEYS.contains(key))) {
            return null;
        }
        if (object.has("item") && !object.has("tag")) {
            Optional<Item> item = findItem(object.get("item"));
            Optional<Item> target = item.flatMap(map::getTarget);
            if (target.isEmpty()) {
                return null;
            }
            if (inputsAsItem) {
                object.addProperty("item", BuiltInRegistries.ITEM.getKey(target.get()).toString());
            } else {
                object.remove("item");
                object.addProperty("tag", map.getTag(item.get()).orElseThrow().location().toString());
            }
            inputCount++;
            return object;
        }
        if (object.has("tag") && !object.has("item") && inputsAsItem && replaceTagIngredient(object.get("tag")) instanceof JsonObject replaced) {
            object.remove("tag");
            object.add("item", replaced.get("item"));
            return object;
        }
        return null;
    }

    private JsonElement replaceKeyedIngredient(JsonObject object) {
        if (isKeyedItem(object, KEYED_STATIC)) {
            Optional<Item> item = findItem(object.get(KEYED_ID));
            Optional<Item> target = item.flatMap(map::getTarget);
            if (target.isEmpty()) {
                return null;
            }
            if (inputsAsItem) {
                object.addProperty(KEYED_ID, BuiltInRegistries.ITEM.getKey(target.get()).toString());
            } else {
                object.addProperty("type", KEYED_TAG);
                object.addProperty(KEYED_ID, map.getTag(item.get()).orElseThrow().location().toString());
            }
            inputCount++;
            return object;
        }
        if (inputsAsItem && isKeyedItem(object, KEYED_TAG) && replaceTagIngredient(object.get(KEYED_ID)) instanceof JsonObject replaced) {
            object.addProperty("type", KEYED_STATIC);
            object.add(KEYED_ID, replaced.get("item"));
            return object;
        }
        return null;
    }

    private static boolean isKeyedItem(JsonObject object, String type) {
        return object.get(KEYED_FORM) instanceof JsonPrimitive form && form.getAsString().equals("item")
                && object.get("type") instanceof JsonPrimitive kind && kind.getAsString().equals(type)
                && object.get(KEYED_ID) instanceof JsonPrimitive;
    }

    private JsonElement replaceTagIngredient(JsonElement element) {
        if (!(element instanceof JsonPrimitive primitive) || !primitive.isString()) {
            return null;
        }
        ResourceLocation tag = ResourceLocation.tryParse(primitive.getAsString());
        if (tag == null || map.hasKeptItems(tag)) {
            return null;
        }
        return map.getTargetForTag(tag).map(target -> {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", BuiltInRegistries.ITEM.getKey(target).toString());
            inputCount++;
            return (JsonElement) ingredient;
        }).orElse(null);
    }

    private static Optional<Item> findItem(JsonElement element) {
        if (!(element instanceof JsonPrimitive primitive) || !primitive.isString()) {
            return Optional.empty();
        }
        ResourceLocation id = ResourceLocation.tryParse(primitive.getAsString());
        return id == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(id);
    }
}
