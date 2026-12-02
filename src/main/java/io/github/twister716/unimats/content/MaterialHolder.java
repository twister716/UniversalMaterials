package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public interface MaterialHolder {
    Material getMaterial();

    TagPrefix getPrefix();

    /**
     * Uses "tagprefix.<namespace>.<prefix>.<material>" when the current language has it,
     * so a language can name a single material and form freely (e.g. "残響のプレート").
     */
    default MutableComponent getMaterialName() {
        Component material = Component.translatable(getMaterial().getTranslationKey());
        String specific = getPrefix().getTranslationKey() + "." + getMaterial().getName();
        MutableComponent name = Language.getInstance().has(specific)
                ? Component.translatable(specific, material)
                : Component.translatable(getPrefix().getTranslationKey(), material);
        getMaterial().getNameStyleItem().flatMap(BuiltInRegistries.ITEM::getOptional).ifPresent(item -> {
            ItemStack source = new ItemStack(item);
            Style style = item.getName(source).getStyle();
            if (style.getColor() == null && source.getRarity() != Rarity.COMMON) {
                style = source.getRarity().getStyleModifier().apply(style);
            }
            name.withStyle(style);
        });
        return name;
    }
}
