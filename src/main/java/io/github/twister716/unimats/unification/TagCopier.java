package io.github.twister716.unimats.unification;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TagCopier {
    private static final String SOURCE = UniMats.MOD_ID;
    private static final ResourceLocation HIDDEN = UniMats.id(CommonTags.NAMESPACE, "hidden_from_recipe_viewers");

    private TagCopier() {
    }

    public static void copy(String directory, Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags) {
        boolean items = directory.equals(CommonTags.ITEM_TAG_DIR);
        boolean blocks = directory.equals(CommonTags.BLOCK_TAG_DIR);
        if (!items && !blocks) {
            return;
        }

        if (items) {
            prioritize(tags);
        }
        Map<ResourceLocation, ResourceLocation> targets = new HashMap<>();
        OreVariants ores = OreVariants.create(tag -> resolve(tags, tag, new HashSet<>()));
        UniMatsContent.forEachRegistered((material, prefix) -> {
            if (blocks && !prefix.isBlock()) {
                return;
            }
            ResourceLocation target = UniMatsContent.id(material, prefix);
            for (ResourceLocation source : resolve(tags, prefix.tagId(material), new HashSet<>())) {
                if (prefix.getOreVariant().isPresent() && !ores.matches(source, prefix.getOreVariant().get())) {
                    continue;
                }
                if (prefix.keepsItemsOf(source.getNamespace()) || material.keepsItem(prefix, source)) {
                    continue;
                }
                if (!source.equals(target)) {
                    targets.put(source, target);
                }
            }
        });
        if (targets.isEmpty()) {
            return;
        }

        int added = 0;
        for (Map.Entry<ResourceLocation, List<TagLoader.EntryWithSource>> tag : tags.entrySet()) {
            if (tag.getKey().equals(HIDDEN) || blocks && isMiningTag(tag.getKey())) {
                continue;
            }
            List<TagLoader.EntryWithSource> entries = tag.getValue();
            Set<ResourceLocation> present = new HashSet<>();
            Set<ResourceLocation> toAdd = new HashSet<>();
            for (TagLoader.EntryWithSource entry : entries) {
                if (!entry.remove() && !entry.entry().isTag()) {
                    present.add(entry.entry().getId());
                    ResourceLocation target = targets.get(entry.entry().getId());
                    if (target != null) {
                        toAdd.add(target);
                    }
                }
            }
            for (ResourceLocation target : toAdd) {
                if (present.add(target)) {
                    entries.add(new TagLoader.EntryWithSource(TagEntry.element(target), SOURCE));
                    added++;
                }
            }
        }
        UniMats.LOGGER.debug("Copied {} {} tag entries to unified content", added, items ? "item" : "block");
    }

    private static void prioritize(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags) {
        UniMatsContent.forEachUnificationTarget((material, prefix, item) -> {
            List<TagLoader.EntryWithSource> entries = tags.get(prefix.tagId(material));
            if (entries == null) {
                return;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            for (int i = 1; i < entries.size(); i++) {
                TagLoader.EntryWithSource entry = entries.get(i);
                if (!entry.remove() && !entry.entry().isTag() && entry.entry().getId().equals(id)) {
                    entries.add(0, entries.remove(i));
                    return;
                }
            }
        });
    }

    private static boolean isMiningTag(ResourceLocation tag) {
        String path = tag.getPath();
        return path.startsWith("mineable/") || path.startsWith("needs_") || path.startsWith("incorrect_for_");
    }

    static Set<ResourceLocation> resolve(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags, ResourceLocation tag, Set<ResourceLocation> visited) {
        Set<ResourceLocation> result = new HashSet<>();
        if (!visited.add(tag)) {
            return result;
        }
        for (TagLoader.EntryWithSource entry : tags.getOrDefault(tag, List.of())) {
            if (entry.remove()) {
                continue;
            }
            if (entry.entry().isTag()) {
                result.addAll(resolve(tags, entry.entry().getId(), visited));
            } else {
                result.add(entry.entry().getId());
            }
        }
        return result;
    }
}
