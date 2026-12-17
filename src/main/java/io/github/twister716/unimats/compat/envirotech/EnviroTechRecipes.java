package io.github.twister716.unimats.compat.envirotech;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.OreGeneration;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.Platform;
import io.github.twister716.unimats.recipe.RecipeJson;
import io.github.twister716.unimats.unification.UnificationMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class EnviroTechRecipes {
    public static final String MOD_ID = "envirotech";
    private static final String VOID_MINER_DROPS = MOD_ID + ":void_miner_drops";
    private static final int FOCUS_MULTIPLIER = 8;
    private static final int WEIGHT_PER_BLOCK = 8;
    private static final int BOTANIC_WEIGHT = 40;
    private static final List<TagPrefix> ORE_PRIORITY = List.of(
            TagPrefix.ORE, TagPrefix.DEEPSLATE_ORE, TagPrefix.NETHERRACK_ORE, TagPrefix.END_STONE_ORE);
    private static final Map<String, String> BOTANIC_DROPS = Map.of(
            "ltxi:spark_fruit", "crops",
            "ltxi:vitriol_berries", "crops",
            "ltxi:gloom_shroom", "mushrooms"
    );

    private EnviroTechRecipes() {
    }

    public static boolean isLoaded() {
        return Platform.INSTANCE.isModLoaded(MOD_ID);
    }

    public static void process(Map<ResourceLocation, JsonElement> recipes, Map<Material, Map<TagPrefix, Item>> targets, UnificationMap map) {
        Map<String, Material> oreTags = new HashMap<>();
        Map<Item, Material> materialsByItem = new HashMap<>();
        targets.forEach((material, items) -> {
            Item ore = voidMinerOre(material, items);
            if (ore != null) {
                oreTags.put(TagPrefix.ORE.tagId(material).toString(), material);
            }
            items.values().forEach(item -> materialsByItem.put(item, material));
        });

        Set<Material> covered = new HashSet<>();
        int replaced = 0;
        for (JsonElement element : recipes.values()) {
            if (!(element instanceof JsonObject recipe) || !(recipe.get("type") instanceof JsonPrimitive type)
                    || !type.getAsString().equals(VOID_MINER_DROPS) || !(recipe.get("item") instanceof JsonObject item)) {
                continue;
            }
            Optional<Item> target = Optional.empty();
            if (item.get("raw:item_tag") instanceof JsonPrimitive tag) {
                Material material = oreTags.get(tag.getAsString());
                if (material != null) {
                    target = Optional.ofNullable(voidMinerOre(material, targets.get(material)));
                }
            } else if (item.get("raw:item") instanceof JsonPrimitive id) {
                ResourceLocation location = ResourceLocation.tryParse(id.getAsString());
                target = location == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(location).flatMap(map::getTarget);
            }
            if (target.isEmpty()) {
                continue;
            }
            Material material = materialsByItem.get(target.get());
            if (material != null) {
                covered.add(material);
            }
            item.remove("raw:item_tag");
            item.remove("selector");
            item.addProperty("raw:item", BuiltInRegistries.ITEM.getKey(target.get()).toString());
            if (material != null && recipe.get("config") instanceof JsonArray configs) {
                material.getLensColor().ifPresent(color -> configs.forEach(config -> {
                    if (config instanceof JsonObject object && object.has("focus")) {
                        object.addProperty("focus", MOD_ID + ":" + color.getSerializedName());
                    }
                }));
            }
            replaced++;
        }

        int generated = 0;
        for (Map.Entry<Material, Map<TagPrefix, Item>> entry : targets.entrySet()) {
            Material material = entry.getKey();
            Item ore = voidMinerOre(material, entry.getValue());
            if (ore == null || covered.contains(material)) {
                continue;
            }
            recipes.put(RecipeJson.recipeId(VOID_MINER_DROPS, material.getName(), "ore"), drops(material, ore));
            generated++;
        }
        generated += botanicDrops(recipes);
        UniMats.LOGGER.debug("Environmental Tech: replaced {} void miner drops, generated {}", replaced, generated);
    }

    @Nullable
    private static Item voidMinerOre(Material material, Map<TagPrefix, Item> items) {
        for (TagPrefix prefix : ORE_PRIORITY) {
            if (material.getExistingItem(prefix).isPresent() && items.containsKey(prefix)) {
                return items.get(prefix);
            }
        }
        return items.get(TagPrefix.ORE);
    }

    private static int botanicDrops(Map<ResourceLocation, JsonElement> recipes) {
        Set<String> existing = new HashSet<>();
        recipes.values().forEach(element -> {
            if (element instanceof JsonObject recipe && recipe.get("type") instanceof JsonPrimitive type
                    && type.getAsString().equals(VOID_MINER_DROPS) && recipe.get("item") instanceof JsonObject item
                    && item.get("raw:item") instanceof JsonPrimitive id) {
                existing.add(id.getAsString());
            }
        });
        int count = 0;
        for (Map.Entry<String, String> drop : BOTANIC_DROPS.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(drop.getKey());
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id) || existing.contains(drop.getKey())) {
                continue;
            }
            JsonArray programs = new JsonArray();
            programs.add(MOD_ID + ":botanic");
            programs.add(MOD_ID + ":garden_botanic");
            JsonObject item = new JsonObject();
            item.addProperty("raw:item", drop.getKey());
            item.addProperty("count", 1);
            JsonObject base = new JsonObject();
            base.addProperty("weight", BOTANIC_WEIGHT);
            JsonObject focused = new JsonObject();
            focused.addProperty("focus", MOD_ID + ":" + drop.getValue());
            focused.addProperty("weight", BOTANIC_WEIGHT * FOCUS_MULTIPLIER);
            JsonArray config = new JsonArray();
            config.add(base);
            config.add(focused);
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", VOID_MINER_DROPS);
            recipe.add("programs", programs);
            recipe.add("item", item);
            recipe.add("config", config);
            recipes.put(RecipeJson.recipeId(VOID_MINER_DROPS, "botanic/" + id.getNamespace() + "/" + id.getPath()), recipe);
            count++;
        }
        return count;
    }

    private static JsonObject drops(Material material, Item ore) {
        OreGeneration generation = material.getOreGeneration();
        int weight = Math.max(1, generation.veinSize() * generation.veinsPerChunk() * WEIGHT_PER_BLOCK);

        JsonArray programs = new JsonArray();
        programs.add("envirotech:ore");
        programs.add("envirotech:metallic_ore");
        JsonObject item = new JsonObject();
        item.addProperty("raw:item", BuiltInRegistries.ITEM.getKey(ore).toString());
        item.addProperty("count", 1);
        JsonArray config = new JsonArray();
        config.add(config(weight, null));
        DyeColor lens = material.getLensColor().orElseGet(() -> nearestDye(material.getRawColor()));
        config.add(config(weight * FOCUS_MULTIPLIER, MOD_ID + ":" + lens.getSerializedName()));

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", VOID_MINER_DROPS);
        recipe.add("programs", programs);
        recipe.add("item", item);
        recipe.add("config", config);
        return recipe;
    }

    private static JsonObject config(int weight, String focus) {
        JsonObject config = new JsonObject();
        if (focus != null) {
            config.addProperty("focus", focus);
        }
        config.addProperty("weight", weight);
        config.addProperty("blacklist_dimensions", true);
        JsonArray dimensions = new JsonArray();
        dimensions.add("minecraft:the_nether");
        dimensions.add("minecraft:the_end");
        config.add("dimensions", dimensions);
        return config;
    }

    private static DyeColor nearestDye(int color) {
        DyeColor nearest = DyeColor.WHITE;
        int best = Integer.MAX_VALUE;
        for (DyeColor dye : DyeColor.values()) {
            int other = dye.getTextureDiffuseColor();
            int dr = ((color >> 16) & 0xFF) - ((other >> 16) & 0xFF);
            int dg = ((color >> 8) & 0xFF) - ((other >> 8) & 0xFF);
            int db = (color & 0xFF) - (other & 0xFF);
            int distance = dr * dr + dg * dg + db * db;
            if (distance < best) {
                best = distance;
                nearest = dye;
            }
        }
        return nearest;
    }
}
