package io.github.twister716.unimats.client.texture;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TextureColorizer {
    private static final float SHADOW = 0.35F;
    private static final float HIGHLIGHT = 0.55F;
    private static final float MAX_HUE_SHIFT = 0.04F;
    private static final float GRAY_SATURATION = 0.15F;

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
                if ((argb >>> 24) != 0xFF) {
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
                if (alpha != 0xFF) {
                    result.setRGB(x, y, argb);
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

    /**
     * Desaturates an already colored texture and colors it again. With {@code keepGray},
     * pixels that have almost no color keep their original color.
     */
    public static BufferedImage recolor(BufferedImage image, int color, boolean keepGray) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage gray = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        BufferedImage kept = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = image.getRGB(x, y);
                if ((argb >>> 24) == 0) {
                    continue;
                }
                float[] hsb = Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, null);
                if (keepGray && hsb[1] < GRAY_SATURATION) {
                    kept.setRGB(x, y, argb);
                } else {
                    int value = Math.round(luminance(argb) * 255.0F);
                    gray.setRGB(x, y, (argb & 0xFF000000) | (value << 16) | (value << 8) | value);
                }
            }
        }
        BufferedImage result = colorize(gray, color);
        result.getGraphics().drawImage(kept, 0, 0, null);
        return result;
    }

    /**
     * Maps the brightness of {@code base} onto the colors of {@code palette}, from darkest to brightest.
     * A palette with several square frames gives a result with the same frames.
     */
    public static BufferedImage colorizePalette(BufferedImage base, BufferedImage palette) {
        int width = base.getWidth();
        int height = base.getHeight();
        int size = palette.getWidth();
        int frames = Math.max(1, palette.getHeight() / size);

        float min = 1.0F;
        float max = 0.0F;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = base.getRGB(x, y);
                if ((argb >>> 24) == 0xFF) {
                    min = Math.min(min, luminance(argb));
                    max = Math.max(max, luminance(argb));
                }
            }
        }

        BufferedImage result = new BufferedImage(width, height * frames, BufferedImage.TYPE_INT_ARGB);
        for (int frame = 0; frame < frames; frame++) {
            List<Integer> colors = new ArrayList<>();
            for (int y = frame * size; y < (frame + 1) * size; y++) {
                for (int x = 0; x < size; x++) {
                    int argb = palette.getRGB(x, y);
                    if ((argb >>> 24) == 0xFF) {
                        colors.add(argb);
                    }
                }
            }
            if (colors.isEmpty()) {
                continue;
            }
            colors.sort(Comparator.comparingDouble(TextureColorizer::luminance));
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = base.getRGB(x, y);
                    int alpha = argb >>> 24;
                    if (alpha == 0) {
                        continue;
                    }
                    if (alpha != 0xFF) {
                        result.setRGB(x, frame * height + y, argb);
                        continue;
                    }
                    float t = max > min ? (luminance(argb) - min) / (max - min) : 0.5F;
                    result.setRGB(x, frame * height + y, colors.get(Math.min(colors.size() - 1, (int) (t * colors.size()))));
                }
            }
        }
        return result;
    }

    public static BufferedImage colorizeOre(BufferedImage base, int color) {
        return colorizeMineral(base, color, false, 0.42F, 0.80F, 0.75F);
    }

    public static BufferedImage colorizeRaw(BufferedImage base, int color) {
        return colorizeMineral(base, color, true, 0.38F, 0.98F, 0.8F);
    }

    private static BufferedImage colorizeMineral(BufferedImage base, int color, boolean deepShadow,
                                                 float low, float high, float saturationScale) {
        float[] hsb = Color.RGBtoHSB((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, null);
        float hue = hsb[0];
        float saturation = Math.min(0.9F, hsb[1] * 1.8F + 0.072F) * saturationScale;
        float value = Math.min(1.0F, hsb[2] / 0.85F);
        float dark = low * Math.max(value, 0.7F);
        int shadow = hsb(towards(hue, 0.11F, 0.35F), saturation, dark);
        int lowMid = hsb(towards(hue, 0.10F, 0.21F), saturation * 1.1F, dark + (high - low) * 0.35F * value);
        int highMid = hsb(towards(hue, 0.07F, 0.105F), saturation, low + (high - low) * 0.75F * value);
        int light = hsb(hue, saturation * 0.6F, high * Math.max(value, 0.85F));

        float[] stops;
        int[] colors;
        if (deepShadow) {
            stops = new float[]{0.0F, 0.2F, 0.45F, 0.75F, 1.0F};
            colors = new int[]{hsb(towards(hue, 0.11F, 0.35F), saturation, 0.18F), shadow, lowMid, highMid, light};
        } else {
            stops = new float[]{0.0F, 0.35F, 0.7F, 1.0F};
            colors = new int[]{shadow, lowMid, highMid, light};
        }
        return map(base, t -> {
            for (int i = 0; i < stops.length - 1; i++) {
                if (t <= stops[i + 1]) {
                    return lerp(colors[i], colors[i + 1], (t - stops[i]) / (stops[i + 1] - stops[i]));
                }
            }
            return colors[colors.length - 1];
        });
    }

    private static BufferedImage map(BufferedImage base, FloatToIntFunction gradient) {
        int width = base.getWidth();
        int height = base.getHeight();
        float min = 1.0F;
        float max = 0.0F;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = base.getRGB(x, y);
                if ((argb >>> 24) != 0xFF) {
                    continue;
                }
                float luminance = luminance(argb);
                min = Math.min(min, luminance);
                max = Math.max(max, luminance);
            }
        }

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = base.getRGB(x, y);
                int alpha = argb >>> 24;
                if (alpha == 0) {
                    continue;
                }
                if (alpha != 0xFF) {
                    result.setRGB(x, y, argb);
                    continue;
                }
                float t = max > min ? (luminance(argb) - min) / (max - min) : 0.5F;
                result.setRGB(x, y, 0xFF000000 | (gradient.apply(t) & 0xFFFFFF));
            }
        }
        return result;
    }

    private static float towards(float hue, float target, float amount) {
        float difference = ((target - hue + 1.5F) % 1.0F) - 0.5F;
        float shift = Math.max(-MAX_HUE_SHIFT, Math.min(MAX_HUE_SHIFT, difference * amount));
        return (hue + shift + 1.0F) % 1.0F;
    }

    private static int hsb(float hue, float saturation, float brightness) {
        return Color.HSBtoRGB(hue, Math.max(0.0F, Math.min(1.0F, saturation)), Math.max(0.0F, Math.min(1.0F, brightness)));
    }

    private static int lerp(int from, int to, float t) {
        int red = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int green = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int blue = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (red << 16) | (green << 8) | blue;
    }

    @FunctionalInterface
    private interface FloatToIntFunction {
        int apply(float value);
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
