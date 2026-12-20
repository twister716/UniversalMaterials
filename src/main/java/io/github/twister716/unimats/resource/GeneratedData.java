package io.github.twister716.unimats.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.enderio.EnderIOCompat;
import io.github.twister716.unimats.compat.kenergyengineering.KEnergyRecipes;
import io.github.twister716.unimats.compat.mekanism.MekanismCompat;
import io.github.twister716.unimats.compat.thaumaturge.ThaumaturgeCompat;
import io.github.twister716.unimats.config.UniMatsConfig;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GeneratedData {
    //? if >=1.21 {
    private static final String LOOT_TABLE_DIR = "loot_table";
    //?} else
    /*private static final String LOOT_TABLE_DIR = "loot_tables";*/
    private static final String CHEMICAL_TAG_DIR = "tags/mekanism/chemical";

    private final Map<ResourceLocation, Set<String>> tags = new LinkedHashMap<>();
    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();

    private GeneratedData() {
    }

    public static Map<ResourceLocation, byte[]> generate() {
        GeneratedData data = new GeneratedData();
        UniMatsContent.forEachRegistered(data::add);
        data.existingItemTags();
        data.extraTags();
        if (MekanismCompat.isLoaded()) {
            data.mekanism();
        }
        if (EnderIOCompat.isLoaded()) {
            data.grindingBalls();
        }
        if (KEnergyRecipes.isLoaded()) {
            data.kenergyMats();
        }
        if (ThaumaturgeCompat.isLoaded() && UniMatsConfig.get().isThaumaturgeAspects()) {
            JsonObject aspects = ThaumaturgeCompat.baseAspects();
            aspects.addProperty("replace", false);
            data.files.put(UniMats.id(ThaumaturgeCompat.MOD_ID, "data_maps/item/base_aspects.json"), bytes(aspects));
        }
        data.tags.forEach((path, values) -> data.files.put(path, tagJson(values)));
        GeneratedWorldgen.generate(data.files);
        UniMats.LOGGER.debug("Generated {} data files", data.files.size());
        return data.files;
    }

    private void add(Material material, TagPrefix prefix) {
        String item = UniMatsContent.id(material, prefix).toString();
        String folder = prefix.getTagFolder();
        String child = prefix.tagId(material).getPath();

        tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, child, item);
        tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, folder, "#" + CommonTags.NAMESPACE + ":" + child);
        for (String extra : prefix.getExtraTags()) {
            tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, extra, item);
        }
        for (ResourceLocation parent : prefix.getParentTags()) {
            tag(CommonTags.ITEM_TAG_DIR, parent.getNamespace(), parent.getPath(), "#" + CommonTags.NAMESPACE + ":" + child);
        }

        if (prefix.isBlock()) {
            tag(CommonTags.BLOCK_TAG_DIR, CommonTags.NAMESPACE, child, item);
            tag(CommonTags.BLOCK_TAG_DIR, CommonTags.NAMESPACE, folder, "#" + CommonTags.NAMESPACE + ":" + child);
            for (String extra : prefix.getExtraTags()) {
                tag(CommonTags.BLOCK_TAG_DIR, CommonTags.NAMESPACE, extra, item);
            }
            for (ResourceLocation parent : prefix.getParentTags()) {
                tag(CommonTags.BLOCK_TAG_DIR, parent.getNamespace(), parent.getPath(), "#" + CommonTags.NAMESPACE + ":" + child);
            }
            tag(CommonTags.BLOCK_TAG_DIR, "minecraft", "mineable/pickaxe", item);
            tag(CommonTags.BLOCK_TAG_DIR, "minecraft", material.getHarvestLevel().getTag(), item);

            ResourceLocation block = UniMatsContent.id(material, prefix);
            TagPrefix drop = material.hasPrefix(TagPrefix.RAW) ? TagPrefix.RAW : TagPrefix.GEM;
            if (prefix.getOreGround().isPresent() && material.hasPrefix(drop)) {
                oreLootTable(block, material.getExistingItem(drop).orElseGet(() -> UniMatsContent.id(material, drop)));
            } else {
                lootTable(block);
            }
        }
    }

    private void oreLootTable(ResourceLocation block, ResourceLocation raw) {
        JsonObject level = new JsonObject();
        level.addProperty("min", 1);
        JsonObject enchantment = new JsonObject();
        enchantment.addProperty("enchantments", "minecraft:silk_touch");
        enchantment.add("levels", level);
        JsonObject predicates = new JsonObject();
        predicates.add("minecraft:enchantments", array(enchantment));
        JsonObject predicate = new JsonObject();
        predicate.add("predicates", predicates);
        JsonObject silkTouch = new JsonObject();
        silkTouch.addProperty("condition", "minecraft:match_tool");
        silkTouch.add("predicate", predicate);

        JsonObject self = new JsonObject();
        self.addProperty("type", "minecraft:item");
        self.add("conditions", array(silkTouch));
        self.addProperty("name", block.toString());

        JsonObject fortune = new JsonObject();
        fortune.addProperty("function", "minecraft:apply_bonus");
        fortune.addProperty("enchantment", "minecraft:fortune");
        fortune.addProperty("formula", "minecraft:ore_drops");
        JsonObject decay = new JsonObject();
        decay.addProperty("function", "minecraft:explosion_decay");
        JsonArray functions = new JsonArray();
        functions.add(fortune);
        functions.add(decay);

        JsonObject drop = new JsonObject();
        drop.addProperty("type", "minecraft:item");
        drop.add("functions", functions);
        drop.addProperty("name", raw.toString());

        JsonArray children = new JsonArray();
        children.add(self);
        children.add(drop);
        JsonObject alternatives = new JsonObject();
        alternatives.addProperty("type", "minecraft:alternatives");
        alternatives.add("children", children);

        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.addProperty("bonus_rolls", 0);
        pool.add("entries", array(alternatives));

        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        table.add("pools", array(pool));

        files.put(UniMats.id(block.getNamespace(), LOOT_TABLE_DIR + "/blocks/" + block.getPath() + ".json"), bytes(table));
    }

    private void existingItemTags() {
        for (Material material : Material.all()) {
            for (TagPrefix prefix : material.getPrefixes()) {
                List<ResourceLocation> items = new ArrayList<>(material.getAliases(prefix));
                material.getExistingItem(prefix).ifPresent(items::add);
                items.stream().filter(BuiltInRegistries.ITEM::containsKey).forEach(item -> {
                    String child = prefix.tagId(material).getPath();
                    tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, child, item.toString());
                    tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, prefix.getTagFolder(), "#" + CommonTags.NAMESPACE + ":" + child);
                });
            }
        }
    }

    private void extraTags() {
        UniMatsContent.forEachUnificationTarget((material, prefix, item) -> {
            for (ResourceLocation extra : material.getExtraTags(prefix)) {
                tag(CommonTags.ITEM_TAG_DIR, extra.getNamespace(), extra.getPath(), "#" + prefix.tagId(material));
            }
        });
    }

    private void kenergyMats() {
        UniMatsContent.forEachUnificationTarget((material, prefix, item) -> {
            if (prefix == TagPrefix.INGOT || prefix == TagPrefix.GEM || prefix == TagPrefix.DUST) {
                tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, KEnergyRecipes.matsPath(material), "#" + prefix.tagId(material));
            }
        });
    }

    private void grindingBalls() {
        JsonObject values = new JsonObject();
        UniMatsContent.forEachRegistered((material, prefix) -> {
            if (prefix == TagPrefix.GRINDING_BALL) {
                material.getGrindingBall().ifPresent(ball ->
                        values.add(UniMatsContent.id(material, prefix).toString(), EnderIOCompat.grindingBallValues(ball)));
            }
        });
        JsonObject dataMap = new JsonObject();
        dataMap.addProperty("replace", false);
        dataMap.add("values", values);
        files.put(UniMats.id(EnderIOCompat.MOD_ID, "data_maps/item/grinding_ball.json"), bytes(dataMap));
    }

    private void mekanism() {
        JsonObject values = new JsonObject();
        for (Material material : MekanismCompat.getProcessedMaterials()) {
            String clean = MekanismCompat.cleanSlurry(material).toString();
            tag(CHEMICAL_TAG_DIR, MekanismCompat.MOD_ID, "dirty", MekanismCompat.dirtySlurry(material).toString());
            tag(CHEMICAL_TAG_DIR, MekanismCompat.MOD_ID, "clean", clean);
            JsonObject representation = new JsonObject();
            representation.addProperty("representation", TagPrefix.ORE.tagId(material).toString());
            values.add(clean, representation);
        }
        JsonObject dataMap = new JsonObject();
        dataMap.add("values", values);
        files.put(UniMats.id(MekanismCompat.MOD_ID, "data_maps/mekanism/chemical/chemical_solid_tag.json"), bytes(dataMap));
    }

    private void tag(String dir, String namespace, String path, String value) {
        tags.computeIfAbsent(UniMats.id(namespace, dir + "/" + path + ".json"), key -> new LinkedHashSet<>()).add(value);
    }

    private void lootTable(ResourceLocation block) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", block.toString());

        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:survives_explosion");

        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("entries", array(entry));
        pool.add("conditions", array(condition));

        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        table.add("pools", array(pool));

        files.put(UniMats.id(block.getNamespace(), LOOT_TABLE_DIR + "/blocks/" + block.getPath() + ".json"), bytes(table));
    }

    private static byte[] tagJson(Set<String> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        tag.add("values", array);
        return bytes(tag);
    }

    private static JsonArray array(JsonObject element) {
        JsonArray array = new JsonArray();
        array.add(element);
        return array;
    }

    private static byte[] bytes(JsonObject json) {
        return json.toString().getBytes(StandardCharsets.UTF_8);
    }
}
