package io.github.twister716.unimats.client.texture;

import io.github.twister716.unimats.api.material.TextureStyle;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public final class StyledTextures {
    private static final int RINGS = 3;
    private static final int INSIDE = RINGS * 2;
    private static final int GLITCH_FRAMES = 8;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFC4C4C4;
    private static final byte[] GLITCH_META = ("{\"animation\":{\"frames\":[{\"index\":0,\"time\":12},"
            + "{\"index\":1,\"time\":2},{\"index\":2,\"time\":2},{\"index\":3,\"time\":2},{\"index\":4,\"time\":2},"
            + "{\"index\":5,\"time\":2},{\"index\":6,\"time\":2},{\"index\":7,\"time\":2}]}}").getBytes(StandardCharsets.UTF_8);

    private StyledTextures() {
    }

    public static BufferedImage framed(BufferedImage base, BufferedImage palette, TextureStyle.Type type) {
        boolean outlined = type == TextureStyle.Type.OUTLINED;
        float contrast = type == TextureStyle.Type.SOFT_FRAMED ? 0.6F : 1.0F;
        int width = base.getWidth();
        int height = base.getHeight();
        int size = palette.getWidth();
        int[][] baseDepth = depth(base, width, height);
        int[][] paletteDepth = depth(palette, size, size);

        List<List<Float>> baseLevels = new ArrayList<>();
        List<List<Integer>> colors = new ArrayList<>();
        for (int i = 0; i <= INSIDE; i++) {
            baseLevels.add(new ArrayList<>());
            colors.add(new ArrayList<>());
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (baseDepth[y][x] > 0) {
                    baseLevels.get(slot(baseDepth, x, y, baseDepth[y][x])).add(luminance(base.getRGB(x, y)));
                }
            }
        }
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (paletteDepth[y][x] > 0) {
                    colors.get(slot(paletteDepth, x, y, paletteDepth[y][x])).add(palette.getRGB(x, y) | 0xFF000000);
                }
            }
        }
        baseLevels.forEach(Collections::sort);
        colors.forEach(list -> list.sort(Comparator.comparingDouble(StyledTextures::luminance)));
        List<Float> thinLevels = thinLevels(base, baseDepth);

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int depth = baseDepth[y][x];
                if (depth == 0) {
                    continue;
                }
                float level = luminance(base.getRGB(x, y));
                if (type == TextureStyle.Type.SOFT_FRAMED && depth == 1 && isThin(baseDepth, x, y)) {
                    float middle = (thinLevels.getFirst() + thinLevels.getLast()) / 2.0F;
                    result.setRGB(x, y, middle(colors(colors, level > middle ? 4 : 3)));
                    continue;
                }
                int slot = slot(baseDepth, x, y, outlined ? Math.min(RINGS, depth + 1) : depth);
                float t = rank(baseLevels.get(slot(baseDepth, x, y, depth)), level);
                if (outlined) {
                    t = slot != INSIDE ? 0.5F : nearShade(baseDepth, x, y) ? 0.2F : t > 0.85F ? 0.85F : 0.6F;
                } else if (slot == INSIDE) {
                    t = 0.5F + (t - 0.5F) * contrast;
                }
                result.setRGB(x, y, pick(colors(colors, slot), t));
            }
        }
        if (outlined) {
            addOutline(result, baseDepth, colors);
        }
        return result;
    }

    public static BufferedImage patterned(BufferedImage base, BufferedImage pattern, BufferedImage palette) {
        int width = base.getWidth();
        int height = base.getHeight();
        int size = palette.getWidth();
        int patternSize = pattern.getWidth();
        int[][] baseDepth = depth(base, width, height);
        int[][] paletteDepth = depth(palette, size, size);

        List<Integer> lit = new ArrayList<>();
        List<Integer> shade = new ArrayList<>();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (paletteDepth[y][x] == 1) {
                    (isShaded(paletteDepth, x, y) ? shade : lit).add(palette.getRGB(x, y) | 0xFF000000);
                }
            }
        }
        if (lit.isEmpty() || shade.isEmpty()) {
            (lit.isEmpty() ? lit : shade).addAll(lit.isEmpty() ? shade : lit);
        }
        lit.sort(Comparator.comparingDouble(StyledTextures::luminance));
        shade.sort(Comparator.comparingDouble(StyledTextures::luminance));
        List<Float> inside = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (baseDepth[y][x] > 1) {
                    inside.add(luminance(base.getRGB(x, y)));
                }
            }
        }
        Collections.sort(inside);

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int depth = baseDepth[y][x];
                if (depth == 0) {
                    continue;
                }
                if (depth == 1) {
                    result.setRGB(x, y, middle(isShaded(baseDepth, x, y) ? shade : lit));
                    continue;
                }
                float t = rank(inside, luminance(base.getRGB(x, y)));
                float factor = t > 0.9F ? 1.35F : t < 0.15F ? 0.75F : 1.0F;
                result.setRGB(x, y, scale(pattern.getRGB(x % patternSize, y % patternSize), factor));
            }
        }
        return result;
    }

    public static BufferedImage glitch(BufferedImage base, long seed) {
        int width = base.getWidth();
        int height = base.getHeight();
        int[][] baseDepth = depth(base, width, height);
        List<Float> inside = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (baseDepth[y][x] > 1) {
                    inside.add(luminance(base.getRGB(x, y)));
                }
            }
        }
        Collections.sort(inside);
        float cut = inside.isEmpty() ? 0.0F : inside.get(inside.size() / 4);
        boolean[][] line = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                line[y][x] = baseDepth[y][x] == 1 || (baseDepth[y][x] > 1 && luminance(base.getRGB(x, y)) <= cut);
            }
        }

        BufferedImage result = new BufferedImage(width, height * GLITCH_FRAMES, BufferedImage.TYPE_INT_ARGB);
        Random random = new Random(seed);
        for (int frame = 0; frame < GLITCH_FRAMES; frame++) {
            int[] shift = new int[height];
            boolean[] gray = new boolean[height];
            if (frame > 0) {
                int bands = 1 + random.nextInt(2);
                for (int band = 0; band < bands; band++) {
                    int top = random.nextInt(height);
                    int length = 1 + random.nextInt(3);
                    int direction = random.nextBoolean() ? 1 : -1;
                    for (int y = top; y < Math.min(height, top + length); y++) {
                        shift[y] = direction;
                        gray[y] = random.nextInt(3) == 0;
                    }
                }
            }
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int source = x - shift[y];
                    if (source < 0 || source >= width || !line[y][source]) {
                        continue;
                    }
                    int color = gray[y] ? GRAY : WHITE;
                    if (frame > 0 && shift[y] == 0 && random.nextInt(40) == 0) {
                        color = GRAY;
                    }
                    result.setRGB(x, frame * height + y, color);
                }
            }
        }
        return result;
    }

    public static BufferedImage crystal(BufferedImage base, BufferedImage palette, boolean thin) {
        List<Integer> body = new ArrayList<>();
        List<Integer> glint = new ArrayList<>();
        int size = Math.min(palette.getWidth(), palette.getHeight());
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = palette.getRGB(x, y);
                if ((argb >>> 24) != 0xFF || body.contains(argb) || glint.contains(argb)) {
                    continue;
                }
                float[] hsb = Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, null);
                (hsb[1] >= 0.5F && luminance(argb) >= 0.35F ? glint : body).add(argb);
            }
        }
        if (body.isEmpty()) {
            body.addAll(glint);
        }
        if (glint.isEmpty()) {
            glint.addAll(body);
        }
        if (body.isEmpty()) {
            return base;
        }
        Comparator<Integer> byLuminance = Comparator.comparingDouble(StyledTextures::luminance);
        body.sort(byLuminance);
        glint.sort(byLuminance);

        int width = base.getWidth();
        int height = base.getHeight();
        float min = 1.0F;
        float max = 0.0F;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (isOpaque(base, x, y)) {
                    min = Math.min(min, luminance(base.getRGB(x, y)));
                    max = Math.max(max, luminance(base.getRGB(x, y)));
                }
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
                boolean below = !isOpaque(base, x, y + 1);
                boolean lowerRight = !isOpaque(base, x + 1, y) || below;
                boolean upperLeft = !isOpaque(base, x - 1, y) || !isOpaque(base, x, y - 1);
                int color;
                if (thin) {
                    if (t > 0.6F) {
                        color = pick(body, 0.6F + 0.4F * t);
                    } else {
                        color = below ? glint.get(glint.size() / 2) : pick(body, 0.3F);
                    }
                } else if (lowerRight && !upperLeft) {
                    color = pick(glint, 0.4F + 0.6F * t);
                } else if (lowerRight || upperLeft) {
                    color = pick(body, 0.45F * t);
                } else {
                    color = t > 0.92F && !isOpaque(base, x - 1, y - 1) ? WHITE : pick(body, 0.35F + 0.65F * t);
                }
                result.setRGB(x, y, color);
            }
        }
        return result;
    }

    private static boolean isOpaque(BufferedImage image, int x, int y) {
        return x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight() && (image.getRGB(x, y) >>> 24) == 0xFF;
    }

    public static byte[] glitchMeta() {
        return GLITCH_META.clone();
    }

    private static void addOutline(BufferedImage result, int[][] depth, List<List<Integer>> colors) {
        for (int y = 0; y < depth.length; y++) {
            for (int x = 0; x < depth[0].length; x++) {
                if (depth[y][x] != 0) {
                    continue;
                }
                boolean belowShape = at(depth, x, y - 1) > 0 || at(depth, x - 1, y) > 0;
                boolean aboveShape = at(depth, x, y + 1) > 0 || at(depth, x + 1, y) > 0;
                if (belowShape || aboveShape) {
                    result.setRGB(x, y, middle(colors(colors, belowShape && !aboveShape ? 3 : 2)));
                }
            }
        }
    }

    private static int[][] depth(BufferedImage image, int width, int height) {
        int[][] depth = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                depth[y][x] = (image.getRGB(x, y) >>> 24) == 0xFF ? Integer.MAX_VALUE : 0;
            }
        }
        for (int ring = 1; ring < RINGS; ring++) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (depth[y][x] == Integer.MAX_VALUE && (at(depth, x - 1, y) < ring || at(depth, x + 1, y) < ring
                            || at(depth, x, y - 1) < ring || at(depth, x, y + 1) < ring)) {
                        depth[y][x] = ring;
                    }
                }
            }
        }
        for (int[] row : depth) {
            for (int x = 0; x < row.length; x++) {
                if (row[x] == Integer.MAX_VALUE) {
                    row[x] = RINGS;
                }
            }
        }
        return depth;
    }

    private static int slot(int[][] depth, int x, int y, int ring) {
        return ring < RINGS ? ring * 2 + (isShaded(depth, x, y) ? 1 : 0) : INSIDE;
    }

    private static boolean isShaded(int[][] depth, int x, int y) {
        int ring = depth[y][x];
        boolean lit = at(depth, x, y - 1) < ring || at(depth, x - 1, y) < ring;
        boolean shaded = at(depth, x, y + 1) < ring || at(depth, x + 1, y) < ring;
        return shaded && !lit;
    }

    private static boolean nearShade(int[][] depth, int x, int y) {
        int[][] offsets = {{0, 1}, {1, 0}, {1, 1}};
        for (int[] offset : offsets) {
            int ring = at(depth, x + offset[0], y + offset[1]);
            if (ring > 0 && ring < RINGS && isShaded(depth, x + offset[0], y + offset[1])) {
                return true;
            }
        }
        return false;
    }

    private static boolean isThin(int[][] depth, int x, int y) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (at(depth, x + dx, y + dy) > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<Float> thinLevels(BufferedImage base, int[][] depth) {
        List<Float> levels = new ArrayList<>();
        for (int y = 0; y < depth.length; y++) {
            for (int x = 0; x < depth[0].length; x++) {
                if (depth[y][x] == 1 && isThin(depth, x, y)) {
                    levels.add(luminance(base.getRGB(x, y)));
                }
            }
        }
        Collections.sort(levels);
        return levels;
    }

    private static List<Integer> colors(List<List<Integer>> colors, int slot) {
        if (!colors.get(slot).isEmpty()) {
            return colors.get(slot);
        }
        if (slot != INSIDE && !colors.get(slot ^ 1).isEmpty()) {
            return colors.get(slot ^ 1);
        }
        for (int i = INSIDE; i >= 0; i--) {
            if (!colors.get(i).isEmpty()) {
                return colors.get(i);
            }
        }
        return List.of(WHITE);
    }

    private static int at(int[][] depth, int x, int y) {
        return y < 0 || y >= depth.length || x < 0 || x >= depth[0].length ? 0 : depth[y][x];
    }

    private static float rank(List<Float> sorted, float value) {
        if (sorted.isEmpty()) {
            return 0.5F;
        }
        int low = 0;
        while (low < sorted.size() && sorted.get(low) < value) {
            low++;
        }
        int high = low;
        while (high < sorted.size() && sorted.get(high) <= value) {
            high++;
        }
        return (low + high) / 2.0F / sorted.size();
    }

    private static int pick(List<Integer> colors, float t) {
        return colors.get(Math.max(0, Math.min(colors.size() - 1, (int) (t * colors.size()))));
    }

    private static int middle(List<Integer> colors) {
        return colors.get(colors.size() / 2);
    }

    private static int scale(int argb, float factor) {
        int red = Math.min(255, (int) (((argb >> 16) & 0xFF) * factor));
        int green = Math.min(255, (int) (((argb >> 8) & 0xFF) * factor));
        int blue = Math.min(255, (int) ((argb & 0xFF) * factor));
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private static float luminance(int argb) {
        return (0.299F * ((argb >> 16) & 0xFF) + 0.587F * ((argb >> 8) & 0xFF) + 0.114F * (argb & 0xFF)) / 255.0F;
    }
}
