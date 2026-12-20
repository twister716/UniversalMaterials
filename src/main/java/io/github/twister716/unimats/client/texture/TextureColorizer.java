package io.github.twister716.unimats.client.texture;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TextureColorizer {
    private static final int GREY_RANGE = 24;
    private static final int NEAR_WHITE = 230;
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
     * With {@code glow}, the bright outline of the palette is left out of the body and drawn around the shape instead.
     */
    private static void addTranslucent(BufferedImage palette, int frame, int size, List<Integer> all, List<Integer> body) {
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = palette.getRGB(x, frame * size + y);
                if ((argb >>> 24) >= 0x80) {
                    all.add(argb | 0xFF000000);
                    body.add(argb | 0xFF000000);
                }
            }
        }
    }

    public static BufferedImage colorizePalette(BufferedImage base, BufferedImage palette, boolean glow) {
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
            List<Integer> body = new ArrayList<>();
            List<Integer> outline = new ArrayList<>();
            List<Integer> all = new ArrayList<>();
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int argb = palette.getRGB(x, frame * size + y);
                    if ((argb >>> 24) != 0xFF) {
                        continue;
                    }
                    all.add(argb);
                    (glow && isEdge(palette, x, y, frame * size, size) ? outline : body).add(argb);
                }
            }
            if (all.isEmpty()) {
                addTranslucent(palette, frame, size, all, body);
            }
            if (all.isEmpty()) {
                continue;
            }
            Comparator<Integer> byLuminance = Comparator.comparingDouble(TextureColorizer::luminance);
            all.sort(byLuminance);
            float median = luminance(all.get(all.size() / 2));
            List<Integer> glowColors = outline.stream().filter(color -> luminance(color) > median).sorted(byLuminance).toList();
            List<Integer> colors = glow && !body.isEmpty() && !glowColors.isEmpty() ? body : all;
            colors.sort(byLuminance);

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = base.getRGB(x, y);
                    int alpha = argb >>> 24;
                    if (alpha == 0) {
                        if (colors == body && hasSolidNeighbor(base, x, y)) {
                            boolean lit = isSolid(base, x, y + 1) || isSolid(base, x + 1, y);
                            result.setRGB(x, frame * height + y, glowColors.get(lit ? glowColors.size() - 1 : glowColors.size() / 2));
                        }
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

    private static boolean isEdge(BufferedImage image, int x, int y, int top, int size) {
        return !isOpaque(image, x - 1, y, top, size) || !isOpaque(image, x + 1, y, top, size)
                || !isOpaque(image, x, y - 1, top, size) || !isOpaque(image, x, y + 1, top, size);
    }

    private static boolean isOpaque(BufferedImage image, int x, int y, int top, int size) {
        return x >= 0 && y >= 0 && x < size && y < size && (image.getRGB(x, top + y) >>> 24) != 0;
    }

    private static boolean hasSolidNeighbor(BufferedImage image, int x, int y) {
        return isSolid(image, x - 1, y) || isSolid(image, x + 1, y) || isSolid(image, x, y - 1) || isSolid(image, x, y + 1);
    }

    private static boolean isSolid(BufferedImage image, int x, int y) {
        return x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight() && (image.getRGB(x, y) >>> 24) == 0xFF;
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

    public static BufferedImage subtract(BufferedImage image, BufferedImage base) {
        int width = Math.min(image.getWidth(), base.getWidth());
        int height = Math.min(image.getHeight(), base.getHeight());
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y);
                if ((pixel & 0xFFFFFF) != (base.getRGB(x, y) & 0xFFFFFF)) {
                    result.setRGB(x, y, pixel);
                }
            }
        }
        return result;
    }

    /**
     * Removes the grey stone shading around an ore pattern, keeping colored and near-white pixels.
     */
    public static BufferedImage withoutGrey(BufferedImage image) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int max = Math.max(r, Math.max(g, b));
                int min = Math.min(r, Math.min(g, b));
                if (max - min >= GREY_RANGE || max >= NEAR_WHITE) {
                    result.setRGB(x, y, argb);
                }
            }
        }
        return result;
    }

    public static BufferedImage multiply(BufferedImage image, int color) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                int r = ((argb >> 16) & 0xFF) * red / 255;
                int g = ((argb >> 8) & 0xFF) * green / 255;
                int b = (argb & 0xFF) * blue / 255;
                result.setRGB(x, y, (argb & 0xFF000000) | (r << 16) | (g << 8) | b);
            }
        }
        return result;
    }

    public static int scale(int color, float factor) {
        int red = Math.min(255, Math.round(((color >> 16) & 0xFF) * factor));
        int green = Math.min(255, Math.round(((color >> 8) & 0xFF) * factor));
        int blue = Math.min(255, Math.round((color & 0xFF) * factor));
        return (red << 16) | (green << 8) | blue;
    }

    public static BufferedImage darkMask(BufferedImage image, float threshold) {
        int size = image.getWidth();
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = image.getRGB(x, y);
                boolean cosmic = (argb >>> 24) != 0 && luminance(argb) < threshold;
                result.setRGB(x, y, cosmic ? 0xFFFFFFFF : 0xFF000000);
            }
        }
        return result;
    }
}
