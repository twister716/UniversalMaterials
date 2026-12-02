package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

final class NameStyles {
    private static final Map<Material, Style> STYLES = new ConcurrentHashMap<>();

    private NameStyles() {
    }

    static Optional<Style> of(Material material) {
        Style cached = STYLES.get(material);
        if (cached != null) {
            return Optional.of(cached);
        }
        Optional<Item> item = material.getNameStyleItem().flatMap(BuiltInRegistries.ITEM::getOptional);
        if (item.isEmpty()) {
            return Optional.empty();
        }
        ItemStack source = new ItemStack(item.get());
        Style style = item.get().getName(source).getStyle();
        if (style.getColor() == null && source.getRarity() != Rarity.COMMON) {
            style = source.getRarity().getStyleModifier().apply(style);
        }
        STYLES.put(material, style);
        return Optional.of(style);
    }
}
