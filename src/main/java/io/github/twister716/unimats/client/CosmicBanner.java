package io.github.twister716.unimats.client;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.IntUnaryOperator;

public final class CosmicBanner {
    private static final float EDGE_SHADOW = 0.77F;
    private static final int PULSE_TICKS = 400;

    private CosmicBanner() {
    }

    public static void render(GuiGraphics graphics, int start, int x, int y, int width, int height) {
        float pulse = (Util.getMillis() / 50.0F % PULSE_TICKS) / PULSE_TICKS;
        int cosmic = rgb(0.1F,
                (float) Math.sin(pulse * Math.PI * 2) * 0.075F + 0.225F,
                (float) Math.cos(pulse * Math.PI * 2) * 0.05F + 0.3F);
        drawBar(graphics, x, y, width, height, EDGE_SHADOW, column -> {
            float t = column / (float) (width - 1);
            return lerp(start, cosmic, Math.min(1.0F, t * t * (3 - 2 * t) * 1.4F));
        });
    }

    /**
     * Draws a bar column by column, with a darker line along the bottom and right edges.
     */
    static void drawBar(GuiGraphics graphics, int x, int y, int width, int height, float shadowScale, IntUnaryOperator colorAt) {
        for (int column = 0; column < width; column++) {
            int color = colorAt.applyAsInt(column);
            int shadow = scale(color, shadowScale);
            if (column == width - 1) {
                graphics.fill(x + column, y, x + column + 1, y + height, 0xFF000000 | shadow);
            } else {
                graphics.fill(x + column, y, x + column + 1, y + height - 1, 0xFF000000 | color);
                graphics.fill(x + column, y + height - 1, x + column + 1, y + height, 0xFF000000 | shadow);
            }
        }
    }

    private static int rgb(float red, float green, float blue) {
        return (Math.round(red * 255) << 16) | (Math.round(green * 255) << 8) | Math.round(blue * 255);
    }

    static int lerp(int from, int to, float t) {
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
}
