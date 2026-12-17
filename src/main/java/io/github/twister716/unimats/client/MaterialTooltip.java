package io.github.twister716.unimats.client;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.envirocore.EnviroCoreTiers;
import io.github.twister716.unimats.content.MaterialHolder;
import io.github.twister716.unimats.detection.MaterialDetector;
import io.github.twister716.unimats.platform.ModSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class MaterialTooltip {
    private static final ChatFormatting HINT = ChatFormatting.DARK_GRAY;
    private static final ChatFormatting KEY_IDLE = ChatFormatting.YELLOW;
    private static final ChatFormatting KEY_ACTIVE = ChatFormatting.AQUA;
    private static final ChatFormatting TEXT = ChatFormatting.GRAY;
    private static final TextColor MOD_NAME = TextColor.fromRgb(0x87CEEB);

    @Nullable
    private static Map<Item, Material> existingItems;

    private MaterialTooltip() {
    }

    /**
     * The material of an item made by Universal Materials or used as one of its forms.
     */
    public static Optional<Material> getMaterial(Item item) {
        if (item instanceof MaterialHolder holder) {
            return Optional.of(holder.getMaterial());
        }
        return getExistingMaterial(item);
    }

    private static Optional<Material> getExistingMaterial(Item item) {
        if (existingItems == null) {
            Map<Item, Material> map = new HashMap<>();
            for (Material material : Material.all()) {
                for (TagPrefix prefix : material.getPrefixes()) {
                    material.getExistingItem(prefix).flatMap(BuiltInRegistries.ITEM::getOptional)
                            .ifPresent(existing -> map.put(existing, material));
                }
            }
            existingItems = map;
        }
        return Optional.ofNullable(existingItems.get(item));
    }

    /**
     * Adds the material tooltip above the advanced tooltip lines (durability and item id).
     */
    public static void insertBeforeAdvanced(Material material, ItemStack stack, List<Component> lines) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        int index = lines.size();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).getString().equals(id)) {
                index = i;
                if (lines.get(i - 1).getContents() instanceof TranslatableContents contents && contents.getKey().equals("item.durability")) {
                    index--;
                }
                break;
            }
        }
        List<Component> added = new ArrayList<>();
        EnviroCoreTiers.append(material, added);
        append(material, added);
        lines.addAll(index, added);
    }

    private static void append(Material material, List<Component> lines) {
        boolean shift = Screen.hasShiftDown();
        boolean ctrl = Screen.hasControlDown();
        String descriptionKey = material.getTranslationKey() + ".description";
        boolean hasDescription = material.hasFlag(MaterialFlags.HAS_DESCRIPTION) && I18n.exists(descriptionKey);
        Set<ModSource> sources = MaterialDetector.getSources(material);

        if (hasDescription) {
            lines.add(hint("tooltip.unimats.hold_shift", "tooltip.unimats.key.shift", shift));
            if (shift) {
                lines.add(Component.empty());
                for (String line : I18n.get(descriptionKey).split("\n")) {
                    lines.add(Component.literal(line).withStyle(TEXT));
                }
                lines.add(Component.empty());
            }
        }

        if (!sources.isEmpty()) {
            lines.add(hint("tooltip.unimats.hold_ctrl", "tooltip.unimats.key.ctrl", ctrl));
            if (ctrl) {
                lines.add(Component.empty());
                lines.add(Component.translatable("tooltip.unimats.added_by").withStyle(TEXT));
                for (ModSource source : sources) {
                    lines.add(Component.literal(source.displayName()).withStyle(style -> style.withColor(MOD_NAME).withItalic(true)));
                }
            }
        }
    }

    private static Component hint(String key, String keyName, boolean pressed) {
        Component button = Component.literal("[")
                .append(Component.translatable(keyName))
                .append("]")
                .withStyle(pressed ? KEY_ACTIVE : KEY_IDLE);
        return Component.translatable(key, button).withStyle(HINT);
    }
}
