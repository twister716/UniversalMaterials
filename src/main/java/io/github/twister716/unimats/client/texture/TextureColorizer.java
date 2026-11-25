package io.github.twister716.unimats.client.texture;

import java.awt.image.BufferedImage;

public final class TextureColorizer {
    private static final float SHADOW = 0.35F;
    private static final float HIGHLIGHT = 0.55F;

    private TextureColorizer() {
    }

    public static BufferedImage colorize(BufferedImage base, int color) {
        int width = base.getWidth();
        int height = base.getHeight();

        float min = 1.0F;
        float max = 0.0F;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = base.getRGB(x, y);
                if ((argb >>> 24) == 0) {
                    continue;
                }
                float luminance = luminance(argb);
                min = Math.min(min, luminance);
                max = Math.max(max, luminance);
            }
        }

        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = base.getRGB(x, y);
                int alpha = argb >>> 24;
                if (alpha == 0) {
                    continue;
                }

                float t = max > min ? (luminance(argb) - min) / (max - min) : 0.5F;
                result.setRGB(x, y, (alpha << 24)
                        | (shade(red, t) << 16)
                        | (shade(green, t) << 8)
                        | shade(blue, t));
            }
        }
        return result;
    }

    private static float luminance(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;
    }

    private static int shade(int channel, float t) {
        float dark = channel * SHADOW;
        float light = channel + (255 - channel) * HIGHLIGHT;
        float value = t < 0.5F
                ? dark + (channel - dark) * (t * 2.0F)
                : channel + (light - channel) * ((t - 0.5F) * 2.0F);
        return Math.round(Math.max(0.0F, Math.min(255.0F, value)));
    }
}
