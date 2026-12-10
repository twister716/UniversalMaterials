package io.github.twister716.unimats.unification;

import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class UnificationMap {
    private static volatile UnificationMap current = new UnificationMap();

    private final Map<Item, Item> targets = new LinkedHashMap<>();
    private final Map<Item, TagKey<Item>> tags = new LinkedHashMap<>();
    private final Map<ResourceLocation, Item> tagTargets = new LinkedHashMap<>();
    private final Map<Item, TagKey<Item>> targetTags = new LinkedHashMap<>();

    private UnificationMap() {
    }

    public static UnificationMap build(Function<ResourceLocation, Collection<Item>> tagContents) {
        UnificationMap map = create(tagContents);
        current = map;
        return map;
    }

    public static UnificationMap create(Function<ResourceLocation, Collection<Item>> tagContents) {
        UnificationMap map = new UnificationMap();
        OreVariants ores = OreVariants.create(tag -> tagContents.apply(tag).stream()
                .map(BuiltInRegistries.ITEM::getKey)
                .collect(Collectors.toSet()));
        UniMatsContent.forEachUnificationTarget((material, prefix, target) -> {
            TagKey<Item> tag = prefix.itemTag(material);
            Optional<String> variant = prefix.getOreVariant();
            map.targetTags.putIfAbsent(target, tag);
            if (variant.isEmpty()) {
                map.tagTargets.put(tag.location(), target);
            }
            for (Item item : tagContents.apply(tag.location())) {
                if (variant.isPresent() && !ores.matches(BuiltInRegistries.ITEM.getKey(item), variant.get())) {
                    continue;
                }
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (prefix.keepsItemsOf(id.getNamespace()) || material.keepsItem(prefix, id)) {
                    continue;
                }
                if (item != target) {
                    map.targets.put(item, target);
                    map.tags.put(item, tag);
                }
            }
        });
        return map;
    }

    public static UnificationMap get() {
        return current;
    }

    public Optional<Item> getTarget(Item item) {
        return Optional.ofNullable(targets.get(item));
    }

    public Optional<TagKey<Item>> getTag(Item item) {
        return Optional.ofNullable(tags.get(item));
    }

    public Optional<TagKey<Item>> getTagOfTarget(Item target) {
        return Optional.ofNullable(targetTags.get(target));
    }

    public Optional<Item> getTargetForTag(ResourceLocation tag) {
        return Optional.ofNullable(tagTargets.get(tag));
    }

    public Set<Item> getUnifiedItems() {
        return Collections.unmodifiableSet(targets.keySet());
    }

    public int size() {
        return targets.size();
    }
}
