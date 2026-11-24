package io.github.twister716.unimats.api.tag;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class TagPrefix {
    private static final Map<ResourceLocation, TagPrefix> REGISTRY = new LinkedHashMap<>();

    public static final TagPrefix INGOT = create(UniMats.id("ingot"), "ingots", "%s_ingot", false);
    public static final TagPrefix NUGGET = create(UniMats.id("nugget"), "nuggets", "%s_nugget", false);
    public static final TagPrefix DUST = create(UniMats.id("dust"), "dusts", "%s_dust", false);
    public static final TagPrefix BLOCK = create(UniMats.id("block"), "storage_blocks", "%s_block", true);

    private final ResourceLocation id;
    private final String tagFolder;
    private final String idPattern;
    private final boolean block;

    private TagPrefix(ResourceLocation id, String tagFolder, String idPattern, boolean block) {
        this.id = id;
        this.tagFolder = tagFolder;
        this.idPattern = idPattern;
        this.block = block;
    }

    /**
     * Creates and registers a new tag prefix.
     * {@code tagFolder} is the common tag folder, e.g. "ingots" for c:ingots/iron.
     * {@code idPattern} builds the item id from the material name, e.g. "%s_ingot" for iron_ingot.
     */
    public static TagPrefix create(ResourceLocation id, String tagFolder, String idPattern, boolean block) {
        if (REGISTRY.containsKey(id)) {
            throw new IllegalArgumentException("Tag prefix already exists: " + id);
        }
        TagPrefix prefix = new TagPrefix(id, tagFolder, idPattern, block);
        REGISTRY.put(id, prefix);
        return prefix;
    }

    public static Optional<TagPrefix> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<TagPrefix> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    public String getTagFolder() {
        return tagFolder;
    }

    public String getTranslationKey() {
        return "tagprefix." + id.getNamespace() + "." + id.getPath();
    }

    public String getItemPath(Material material) {
        return String.format(idPattern, material.getName());
    }

    public boolean isBlock() {
        return block;
    }

    public ResourceLocation tagId(Material material) {
        return UniMats.id(CommonTags.NAMESPACE, tagFolder + "/" + material.getName());
    }

    public TagKey<Item> itemTag(Material material) {
        return TagKey.create(Registries.ITEM, tagId(material));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
