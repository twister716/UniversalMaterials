package io.github.twister716.unimats.unification;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public final class LoadedItemTags {
    @Nullable
    private static volatile Map<ResourceLocation, List<TagLoader.EntryWithSource>> latest;

    private LoadedItemTags() {
    }

    public static void capture(Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags) {
        latest = tags;
    }

    public static Optional<Function<ResourceLocation, Collection<Item>>> take() {
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags = latest;
        latest = null;
        if (tags == null) {
            return Optional.empty();
        }
        Map<ResourceLocation, Collection<Item>> cache = new HashMap<>();
        return Optional.of(id -> cache.computeIfAbsent(id, key -> TagCopier.resolve(tags, key, new HashSet<>()).stream()
                .map(BuiltInRegistries.ITEM::getOptional)
                .flatMap(Optional::stream)
                .toList()));
    }
}
