package io.github.twister716.unimats.compat.enderio;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.GrindingBall;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class EnderIOCompat {
    public static final String MOD_ID = "enderio";
    private static final int BALLS_PER_CRAFT = 24;
    private static final String SAG_MILLING = MOD_ID + ":sag_milling";
    private static final String ALLOY_SMELTING = MOD_ID + ":alloy_smelting";
    private static final int SAG_ENERGY = 2400;
    private static final int ALLOY_ENERGY = 3200;
    private static final ResourceLocation COBBLESTONE = UniMats.id("minecraft", "cobblestone");
    private static final List<Alloy> ALLOYS = List.of(
            Alloy.of("bronze", 4, ordered("c:ingots/copper", 3, "c:ingots/tin", 1)),
            Alloy.of("brass", 4, ordered("c:ingots/copper", 3, "c:ingots/zinc", 1)),
            Alloy.of("invar", 3, ordered("c:ingots/iron", 2, "c:ingots/nickel", 1)),
            Alloy.of("electrum", 2, ordered("c:ingots/gold", 1, "c:ingots/silver", 1)),
            Alloy.of("constantan", 2, ordered("c:ingots/copper", 1, "c:ingots/nickel", 1)),
            new Alloy("steel", 1, List.of(ordered("c:ingots/iron", 1, "minecraft:coals", 2), ordered("c:ingots/iron", 1, "c:dusts/coal", 2))),
            Alloy.of("signalum", 4, ordered("c:ingots/copper", 3, "c:ingots/silver", 1, "c:dusts/redstone", 4)),
            Alloy.of("lumium", 4, ordered("c:ingots/tin", 3, "c:ingots/silver", 1, "c:dusts/glowstone", 2)),
            Alloy.of("enderium", 2, ordered("c:ingots/lead", 3, "c:gems/diamond", 1, "c:ender_pearls", 2))
    );

    private EnderIOCompat() {
    }

    private static Map<String, Integer> ordered(Object... entries) {
        Map<String, Integer> inputs = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            inputs.put((String) entries[i], (Integer) entries[i + 1]);
        }
        return inputs;
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static JsonObject grindingBallValues(GrindingBall ball) {
        JsonObject values = new JsonObject();
        values.addProperty("BonusMultiplier", ball.bonusMultiplier());
        values.addProperty("Durability", ball.durability());
        values.addProperty("OutputMultiplier", ball.outputMultiplier());
        values.addProperty("PowerUse", ball.powerUse());
        return values;
    }

    public static void generateRecipes(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets,
                                       UnificationMap map) {
        sagMilling(recipes, targets, map);
        alloySmelting(recipes, targets, map);
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Item ball = entry.getValue().get(TagPrefix.GRINDING_BALL);
            if (ball == null || !entry.getValue().containsKey(TagPrefix.INGOT)
                    || !BuiltInRegistries.ITEM.getKey(ball).getNamespace().equals(UniMats.MOD_ID)) {
                continue;
            }
            JsonObject ingot = new JsonObject();
            ingot.addProperty("tag", TagPrefix.INGOT.tagId(material).toString());
            JsonObject key = new JsonObject();
            key.add("I", ingot);
            JsonArray pattern = new JsonArray();
            pattern.add(" I ");
            pattern.add("III");
            pattern.add(" I ");
            JsonObject result = new JsonObject();
            result.addProperty("id", BuiltInRegistries.ITEM.getKey(ball).toString());
            result.addProperty("count", BALLS_PER_CRAFT);
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            recipe.addProperty("category", "misc");
            recipe.add("key", key);
            recipe.add("pattern", pattern);
            recipe.add("result", result);
            recipes.put(UniMats.id("enderio/" + material.getName() + "_grinding_ball"), recipe);
            count++;
        }
        UniMats.LOGGER.debug("Generated {} Ender IO grinding ball recipes", count);
    }

    private static void sagMilling(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<String> existing = new HashSet<>();
        recipes.values().forEach(element -> {
            if (element instanceof JsonObject recipe && recipe.get("type") instanceof JsonPrimitive type
                    && type.getAsString().equals(SAG_MILLING)) {
                inputTag(recipe.get("input"), map).ifPresent(existing::add);
            }
        });
        int count = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Map<TagPrefix, Item> items = entry.getValue();
            Item dust = items.get(TagPrefix.DUST);
            if (dust == null) {
                continue;
            }
            TagPrefix solid = items.containsKey(TagPrefix.INGOT) ? TagPrefix.INGOT : items.containsKey(TagPrefix.GEM) ? TagPrefix.GEM : null;
            if (solid != null && existing.add(solid.tagId(material).toString())) {
                JsonObject recipe = sag(solid.tagId(material).toString(), output(dust, 1.0F));
                recipe.addProperty("bonus", "none");
                recipes.put(UniMats.id("enderio/sag_milling/" + material.getName() + "_from_" + solid.getId().getPath()), recipe);
                count++;
            }
            Item raw = items.get(TagPrefix.RAW);
            if (!material.hasOre() || raw == null || isForeign(raw) || isForeign(dust)) {
                continue;
            }
            if (existing.add(TagPrefix.ORE.tagId(material).toString())) {
                recipes.put(UniMats.id("enderio/sag_milling/" + material.getName() + "_from_ore"), sag(TagPrefix.ORE.tagId(material).toString(),
                        output(raw, 1.0F), output(raw, 0.33F), output(BuiltInRegistries.ITEM.get(COBBLESTONE), 0.15F)));
                count++;
            }
            if (existing.add(TagPrefix.RAW.tagId(material).toString())) {
                List<JsonObject> outputs = new ArrayList<>(List.of(output(dust, 1.0F), output(dust, 0.8F)));
                material.getByproducts().stream().findFirst()
                        .map(other -> targets.getOrDefault(other, Map.of()).get(TagPrefix.DUST))
                        .ifPresent(byproduct -> outputs.add(output(byproduct, 0.2F)));
                recipes.put(UniMats.id("enderio/sag_milling/" + material.getName() + "_from_raw"),
                        sag(TagPrefix.RAW.tagId(material).toString(), outputs.toArray(JsonObject[]::new)));
                count++;
            }
        }
        UniMats.LOGGER.debug("Generated {} Ender IO SAG milling recipes", count);
    }

    private static void alloySmelting(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Set<Item> existing = new HashSet<>();
        recipes.values().forEach(element -> {
            if (element instanceof JsonObject recipe && recipe.get("type") instanceof JsonPrimitive type
                    && type.getAsString().equals(ALLOY_SMELTING) && recipe.get("output") instanceof JsonObject output
                    && output.get("id") instanceof JsonPrimitive id) {
                Optional.ofNullable(ResourceLocation.tryParse(id.getAsString())).flatMap(BuiltInRegistries.ITEM::getOptional)
                        .ifPresent(item -> existing.add(map.getTarget(item).orElse(item)));
            }
        });
        int count = 0;
        for (Alloy alloy : ALLOYS) {
            Optional<Material> material = Material.get(UniMats.id(alloy.output()));
            Item ingot = material.map(found -> targets.getOrDefault(found, Map.of()).get(TagPrefix.INGOT)).orElse(null);
            if (ingot == null || isForeign(ingot) || existing.contains(ingot)) {
                continue;
            }
            for (int variant = 0; variant < alloy.variants().size(); variant++) {
                JsonArray inputs = new JsonArray();
                alloy.variants().get(variant).forEach((tag, amount) -> {
                    JsonObject input = new JsonObject();
                    input.addProperty("count", amount);
                    input.addProperty("tag", tag);
                    inputs.add(input);
                });
                JsonObject output = new JsonObject();
                output.addProperty("count", alloy.count());
                output.addProperty("id", BuiltInRegistries.ITEM.getKey(ingot).toString());
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", ALLOY_SMELTING);
                recipe.addProperty("energy", ALLOY_ENERGY);
                recipe.addProperty("experience", 0.3F);
                recipe.add("inputs", inputs);
                recipe.add("output", output);
                recipes.put(UniMats.id("enderio/alloy_smelting/" + alloy.output() + (variant == 0 ? "" : "_" + variant)), recipe);
                count++;
            }
        }
        UniMats.LOGGER.debug("Generated {} Ender IO alloy smelting recipes", count);
    }

    private static JsonObject sag(String input, JsonObject... outputs) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", input);
        JsonArray array = new JsonArray();
        for (JsonObject output : outputs) {
            array.add(output);
        }
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", SAG_MILLING);
        recipe.addProperty("energy", SAG_ENERGY);
        recipe.add("input", ingredient);
        recipe.add("outputs", array);
        return recipe;
    }

    private static JsonObject output(Item item, float chance) {
        JsonObject stack = new JsonObject();
        stack.addProperty("count", 1);
        stack.addProperty("id", BuiltInRegistries.ITEM.getKey(item).toString());
        JsonObject output = new JsonObject();
        if (chance < 1.0F) {
            output.addProperty("chance", chance);
        }
        output.add("item", stack);
        return output;
    }

    private static Optional<String> inputTag(JsonElement element, UnificationMap map) {
        if (!(element instanceof JsonObject ingredient)) {
            return Optional.empty();
        }
        if (ingredient.get("tag") instanceof JsonPrimitive tag) {
            return Optional.of(tag.getAsString());
        }
        if (ingredient.get("item") instanceof JsonPrimitive item) {
            return Optional.ofNullable(ResourceLocation.tryParse(item.getAsString())).flatMap(BuiltInRegistries.ITEM::getOptional)
                    .flatMap(found -> map.getTag(found).or(() -> map.getTagOfTarget(found)))
                    .map(tag -> tag.location().toString());
        }
        return Optional.empty();
    }

    private static boolean isForeign(Item item) {
        String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        return !namespace.equals(UniMats.MOD_ID) && !namespace.equals("minecraft");
    }

    private record Alloy(String output, int count, List<Map<String, Integer>> variants) {
        private static Alloy of(String output, int count, Map<String, Integer> inputs) {
            return new Alloy(output, count, List.of(inputs));
        }
    }
}
