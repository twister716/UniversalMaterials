package io.github.twister716.unimats.client;

import io.github.twister716.unimats.api.material.MaterialGroup;
import io.github.twister716.unimats.content.SectionMarkers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class SectionHeaderRenderer {
    private static final int WIDTH = 162;
    private static final int HEIGHT = 18;
    private static final int BAR_COLOR = 0xFFDBDBDB;
    private static final int BAR_SHADOW_COLOR = 0xFFA8A8A8;
    private static final int TEXT_COLOR = 0xFF404040;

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

    private static void renderHeader(GuiGraphics graphics, MaterialGroup group, int x, int y) {
        Optional<ResourceLocation> banner = group.getBanner();
        if (banner.isPresent()) {
            graphics.blit(banner.get(), x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        } else {
            graphics.fill(x, y, x + WIDTH, y + HEIGHT, BAR_SHADOW_COLOR);
            graphics.fill(x, y, x + WIDTH - 1, y + HEIGHT - 1, BAR_COLOR);
        }
        graphics.drawString(Minecraft.getInstance().font, group.getDisplayName(), x + 4, y + 5, TEXT_COLOR, false);
    }
}
