package io.github.twister716.unimats.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.resources.ResourceLocation;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class GeneratedData {
    //? if >=1.21 {
    private static final String LOOT_TABLE_DIR = "loot_table";
    //?} else
    /*private static final String LOOT_TABLE_DIR = "loot_tables";*/

    private final Map<ResourceLocation, Set<String>> tags = new LinkedHashMap<>();
    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();

    private GeneratedData() {
    }

    public static Map<ResourceLocation, byte[]> generate() {
        GeneratedData data = new GeneratedData();
        UniMatsContent.forEachRegistered(data::add);
        data.tags.forEach((path, values) -> data.files.put(path, tagJson(values)));
        UniMats.LOGGER.info("Generated {} data files", data.files.size());
        return data.files;
    }

    private void add(Material material, TagPrefix prefix) {
        String item = UniMatsContent.id(material, prefix).toString();
        String folder = prefix.getTagFolder();
        String child = folder + "/" + material.getName();

        tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, child, item);
        tag(CommonTags.ITEM_TAG_DIR, CommonTags.NAMESPACE, folder, "#" + CommonTags.NAMESPACE + ":" + child);

        if (prefix.isBlock()) {
            tag(CommonTags.BLOCK_TAG_DIR, CommonTags.NAMESPACE, child, item);
            tag(CommonTags.BLOCK_TAG_DIR, CommonTags.NAMESPACE, folder, "#" + CommonTags.NAMESPACE + ":" + child);
            tag(CommonTags.BLOCK_TAG_DIR, "minecraft", "mineable/pickaxe", item);
            tag(CommonTags.BLOCK_TAG_DIR, "minecraft", "needs_stone_tool", item);
            lootTable(UniMatsContent.id(material, prefix));
        }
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
