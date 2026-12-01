package io.github.twister716.unimats.content;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.material.MaterialGroup;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.mekanism.MekanismCompat;
import io.github.twister716.unimats.config.UniMatsConfig;
import io.github.twister716.unimats.detection.MaterialDetector;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

public final class UniMatsContent {
    private static final Map<Material, Map<TagPrefix, MaterialBlock>> BLOCKS = new LinkedHashMap<>();
    private static final Map<Material, Map<TagPrefix, Item>> ITEMS = new LinkedHashMap<>();
    private static final int ROW_SIZE = 9;
    private static Item tabIcon;

    private UniMatsContent() {
    }

    public static void registerBlocks(BiConsumer<ResourceLocation, Block> registrar) {
        forEachEntry((material, prefix) -> {
            if (!prefix.isBlock()) {
                return;
            }
            BlockBehaviour.Properties properties = prefix.createBlockProperties();
            if (prefix == TagPrefix.BLOCK && material.hasFlag(MaterialFlags.LIGHT_SOURCE)) {
                properties.lightLevel(state -> 15);
            }
            if (prefix == TagPrefix.BLOCK && material.hasFlag(MaterialFlags.NETHERITE_SOUND)) {
                properties.sound(SoundType.NETHERITE_BLOCK);
            }
            MaterialBlock block = new MaterialBlock(material, prefix, properties);
            registrar.accept(id(material, prefix), block);
            BLOCKS.computeIfAbsent(material, key -> new LinkedHashMap<>()).put(prefix, block);
        });
    }

    public static void registerItems(BiConsumer<ResourceLocation, Item> registrar) {
        tabIcon = new Item(new Item.Properties());
        registrar.accept(UniMats.id("tab_icon"), tabIcon);
        registrar.accept(UniMats.id("section_marker"), SectionMarkers.createItem());

        forEachEntry((material, prefix) -> {
            Item item = prefix.isBlock()
                    ? new MaterialBlockItem(BLOCKS.get(material).get(prefix), new Item.Properties())
                    : new MaterialItem(material, prefix, new Item.Properties());
            registrar.accept(id(material, prefix), item);
            ITEMS.computeIfAbsent(material, key -> new LinkedHashMap<>()).put(prefix, item);
        });

        int count = ITEMS.values().stream().mapToInt(Map::size).sum();
        UniMats.LOGGER.debug("Registered {} items for {} materials", count, ITEMS.size());
    }

    public static void registerCreativeTabs(BiConsumer<ResourceLocation, CreativeModeTab> registrar) {
        CreativeModeTab tab = Platform.INSTANCE.creativeTabBuilder()
                .title(Component.translatable("itemGroup." + UniMats.MOD_ID))
                .icon(() -> new ItemStack(tabIcon))
                .displayItems((parameters, output) -> fillCreativeTab(output))
                .build();
        registrar.accept(UniMats.id("materials"), tab);
    }

    private static void fillCreativeTab(CreativeModeTab.Output output) {
        int index = 0;
        for (MaterialGroup group : getSortedGroups()) {
            List<Item> items = getOrderedItems(group);
            if (items.isEmpty()) {
                continue;
            }

            output.accept(SectionMarkers.create(SectionMarkers.Type.HEADER, group, index++), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            for (int i = 1; i < ROW_SIZE; i++) {
                output.accept(SectionMarkers.create(SectionMarkers.Type.HEADER_FILL, group, index++), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }

            items.forEach(item -> output.accept(item));

            int remainder = items.size() % ROW_SIZE;
            if (remainder != 0) {
                for (int i = remainder; i < ROW_SIZE; i++) {
                    output.accept(SectionMarkers.create(SectionMarkers.Type.PADDING, group, index++), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                }
            }
        }
    }

    /**
     * Built-in groups keep their order. Mod groups follow them, sorted by display name.
     */
    private static List<MaterialGroup> getSortedGroups() {
        Set<MaterialGroup> all = new LinkedHashSet<>(MaterialGroup.all());
        Material.all().forEach(material -> all.add(material.getGroup()));
        List<MaterialGroup> groups = new ArrayList<>(all.stream().filter(group -> !group.isModGroup()).toList());
        all.stream()
                .filter(MaterialGroup::isModGroup)
                .sorted(Comparator.comparing(group -> group.getDisplayName().getString(), String.CASE_INSENSITIVE_ORDER))
                .forEach(groups::add);
        return groups;
    }

    private static MaterialGroup getCreativeGroup(Material material, TagPrefix prefix) {
        return prefix.getCreativeGroup().flatMap(MaterialGroup::get).orElse(material.getGroup());
    }

    public static List<Item> getOrderedItems(MaterialGroup group) {
        List<Item> result = new ArrayList<>();
        for (Material material : Material.all()) {
            Map<TagPrefix, Item> items = ITEMS.getOrDefault(material, Map.of());
            for (TagPrefix prefix : TagPrefix.all()) {
                if (getCreativeGroup(material, prefix) != group) {
                    continue;
                }
                Optional<Item> existing = material.getExistingItem(prefix).flatMap(BuiltInRegistries.ITEM::getOptional);
                Item item = existing.orElse(items.get(prefix));
                if (item != null) {
                    result.add(item);
                }
            }
            if (material.getGroup() == group) {
                material.getDisplayItems().forEach(id -> BuiltInRegistries.ITEM.getOptional(id).ifPresent(result::add));
            }
        }
        return result;
    }

    public static Optional<Item> getItem(Material material, TagPrefix prefix) {
        return Optional.ofNullable(ITEMS.getOrDefault(material, Map.of()).get(prefix));
    }

    public static void forEachUnificationTarget(TriConsumer<Material, TagPrefix, Item> action) {
        for (Material material : Material.all()) {
            Map<TagPrefix, Item> registered = ITEMS.getOrDefault(material, Map.of());
            for (TagPrefix prefix : material.getPrefixes()) {
                Optional<Item> target = material.getExistingItem(prefix)
                        .flatMap(BuiltInRegistries.ITEM::getOptional)
                        .or(() -> Optional.ofNullable(registered.get(prefix)));
                target.ifPresent(item -> action.accept(material, prefix, item));
            }
        }
    }

    @FunctionalInterface
    public interface TriConsumer<A, B, C> {
        void accept(A a, B b, C c);
    }

    public static void forEachRegistered(BiConsumer<Material, TagPrefix> action) {
        ITEMS.forEach((material, items) -> items.keySet().forEach(prefix -> action.accept(material, prefix)));
    }

    private static void forEachEntry(BiConsumer<Material, TagPrefix> action) {
        for (Material material : Material.all()) {
            for (TagPrefix prefix : material.getPrefixes()) {
                if (shouldRegister(material, prefix)) {
                    action.accept(material, prefix);
                }
            }
        }
    }

    public static boolean shouldRegister(Material material, TagPrefix prefix) {
        boolean debugAll = UniMatsConfig.get().isDebugRegisterAll();
        boolean registerAll = debugAll || UniMatsConfig.get().getPrefixRegistration() == UniMatsConfig.PrefixRegistrationMode.ALL;
        if (!debugAll && !MaterialDetector.isDetected(material)) {
            return false;
        }
        if (material.getExistingItem(prefix).isPresent()) {
            return false;
        }
        if (prefix.getRequiredMod().filter(mod -> !Platform.INSTANCE.isModLoaded(mod)).isPresent()) {
            return false;
        }
        if (prefix.getRequiredMod().filter(MekanismCompat.MOD_ID::equals).isPresent() && MekanismCompat.isNative(material)) {
            return false;
        }
        Optional<TagPrefix> needs = prefix.getNeeds();
        if (needs.isPresent() && material.getExistingItem(needs.get()).isEmpty() && !shouldRegister(material, needs.get())) {
            return false;
        }
        boolean modForm = prefix.getRequiredMod().isPresent() && prefix.getAddedWith().isEmpty();
        return registerAll || prefix.isOreRelated() || modForm
                || isRequiredByProcessing(material, prefix) || MaterialDetector.isDetected(material, prefix);
    }

    private static boolean isRequiredByProcessing(Material material, TagPrefix prefix) {
        return prefix == TagPrefix.DUST && material.hasOre() && MekanismCompat.isLoaded();
    }

    public static ResourceLocation id(Material material, TagPrefix prefix) {
        return UniMats.id(prefix.getItemPath(material));
    }
}
