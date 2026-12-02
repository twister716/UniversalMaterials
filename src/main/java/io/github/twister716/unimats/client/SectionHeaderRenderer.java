package io.github.twister716.unimats.client;

import io.github.twister716.unimats.api.material.MaterialGroup;
import io.github.twister716.unimats.content.SectionMarkers;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SectionHeaderRenderer {
    private static final int WIDTH = 162;
    private static final int HEIGHT = 18;
    private static final float SHADOW_SCALE = 0.77F;
    private static final float RAINBOW_PERIOD = 40.0F;
    private static final float RAINBOW_STEP = 0.07F;

    private SectionHeaderRenderer() {
    }

    public static boolean renderSlot(GuiGraphics graphics, Slot slot) {
        ItemStack stack = slot.getItem();
        SectionMarkers.Type type = SectionMarkers.getType(stack);
        if (type == SectionMarkers.Type.NONE) {
            return false;
        }
        if (type == SectionMarkers.Type.HEADER) {
            SectionMarkers.getGroup(stack).ifPresent(group -> renderHeader(graphics, group, slot.x - 1, slot.y - 1));
        }
        return true;
    }

    public static void renderTooltip(GuiGraphics graphics, List<Slot> slots, int left, int top, int mouseX, int mouseY) {
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();
            if (SectionMarkers.getType(stack) != SectionMarkers.Type.HEADER) {
                continue;
            }
            int x = left + slot.x - 1;
            int y = top + slot.y - 1;
            if (mouseX < x || mouseX >= x + WIDTH || mouseY < y || mouseY >= y + HEIGHT) {
                continue;
            }
            SectionMarkers.getGroup(stack).ifPresent(group -> {
                List<Component> lines = new ArrayList<>();
                lines.add(group.getDisplayName());
                if (Language.getInstance().has(group.getDescriptionKey())) {
                    lines.add(Component.translatable(group.getDescriptionKey()).withStyle(ChatFormatting.GRAY));
                }
                graphics.renderComponentTooltip(Minecraft.getInstance().font, lines, mouseX, mouseY);
            });
            return;
        }
    }

    private static int lerp(int from, int to, float t) {
        int red = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int green = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int blue = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (red << 16) | (green << 8) | blue;
    }

    private static int scale(int color, float factor) {
        int red = Math.round(((color >> 16) & 0xFF) * factor);
        int green = Math.round(((color >> 8) & 0xFF) * factor);
        int blue = Math.round((color & 0xFF) * factor);
        return (red << 16) | (green << 8) | blue;
    }

    private static void renderRainbow(GuiGraphics graphics, Font font, String text, int x, int y) {
        float time = Util.getMillis() / 50.0F / RAINBOW_PERIOD;
        int index = 0;
        for (int offset = 0; offset < text.length(); ) {
            int codePoint = text.codePointAt(offset);
            String character = new String(Character.toChars(codePoint));
            float hue = time + index * RAINBOW_STEP;
            graphics.drawString(font, character, x + 1, y + 1, Mth.hsvToRgb(hue - Mth.floor(hue), 0.9F, 0.35F) | 0xFF000000, false);
            graphics.drawString(font, character, x, y, Mth.hsvToRgb(hue - Mth.floor(hue), 0.75F, 1.0F) | 0xFF000000, false);
            x += font.width(character);
            offset += Character.charCount(codePoint);
            index++;
        }
    }

    private static void renderHeader(GuiGraphics graphics, MaterialGroup group, int x, int y) {
        Optional<ResourceLocation> banner = group.getBanner();
        if (group.hasCosmicBanner()) {
            CosmicBanner.render(graphics, group.getGradientStart(), x, y, WIDTH, HEIGHT);
        } else if (banner.isPresent()) {
            graphics.blit(banner.get(), x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        } else {
            for (int column = 0; column < WIDTH; column++) {
                int color = lerp(group.getGradientStart(), group.getGradientEnd(), column / (float) (WIDTH - 1));
                int shadow = scale(color, SHADOW_SCALE);
                if (column == WIDTH - 1) {
                    graphics.fill(x + column, y, x + column + 1, y + HEIGHT, 0xFF000000 | shadow);
                } else {
                    graphics.fill(x + column, y, x + column + 1, y + HEIGHT - 1, 0xFF000000 | color);
                    graphics.fill(x + column, y + HEIGHT - 1, x + column + 1, y + HEIGHT, 0xFF000000 | shadow);
                }
            }
        }
        Optional<Item> icon = group.getIcon().flatMap(BuiltInRegistries.ITEM::getOptional);
        icon.ifPresent(item -> graphics.renderItem(new ItemStack(item), x + 1, y + 1));
        int textX = icon.isPresent() ? x + 19 : x + 4;
        Font font = Minecraft.getInstance().font;
        if (group.hasRainbowText()) {
            renderRainbow(graphics, font, group.getDisplayName().getString(), textX, y + 5);
            return;
        }
        group.getTextShadowColor().ifPresent(shadow ->
                graphics.drawString(font, group.getDisplayName(), textX + 1, y + 6, 0xFF000000 | shadow, false));
        graphics.drawString(font, group.getDisplayName(), textX, y + 5, 0xFF000000 | group.getTextColor(), false);
    }
}
