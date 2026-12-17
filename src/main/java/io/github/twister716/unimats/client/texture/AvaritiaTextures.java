package io.github.twister716.unimats.client.texture;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.Materials;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.compat.avaritia.AvaritiaSingularities;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class AvaritiaTextures {
    private static final ResourceLocation CRYSTAL_MATRIX = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/crystal/crystal_matrix_ingot");
    private static final ResourceLocation NEUTRONIUM = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/neutron/neutron_ingot");
    private static final ResourceLocation INFINITY = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/infinity/infinity_ingot");
    private static final ResourceLocation BLAZE_CUBE = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/blaze/blaze_cube");
    private static final ResourceLocation BARE_WIRE = UniMats.id("industrial_core", "item/bare_copper_wire");
    private static final String INFINITY_HALO = "{\"texture\":\"#halo\",\"color\":-16777216,\"size\":10,\"pulse\":true}";
    private static final String NEUTRONIUM_HALO = "{\"texture\":\"#halo\",\"color\":-1711276033,\"size\":6,\"pulse\":false}";
    private static final String NEUTRONIUM_SMALL_HALO = "{\"texture\":\"#halo\",\"color\":1308622847,\"size\":6,\"pulse\":false}";
    private static final float NEUTRONIUM_RIM = 0.35F;
    private static final int[][] BIG_STAR = star(4, 3);
    private static final int[][] SMALL_STAR = {{0, 0}, {0, -1}, {0, 1}, {0, 2}, {-1, 0}, {-2, 0}, {1, 0}, {2, 0}};
    private static final int[][] FOUR = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final Map<ResourceLocation, Optional<BufferedImage>> SOURCES = new ConcurrentHashMap<>();

    public record Result(BufferedImage image, ResourceLocation metaSource, @Nullable String haloTexture, @Nullable String halo) {
    }

    private AvaritiaTextures() {
    }

    public static Optional<Result> create(Material material, TagPrefix prefix) {
        if (prefix.isBlock() || prefix == TagPrefix.SINGULARITY) {
            return Optional.empty();
        }
        boolean ball = prefix == TagPrefix.GRINDING_BALL;
        Optional<BufferedImage> base = ball
                ? BaseTextures.readCustom("enderium", "grinding_ball").map(AvaritiaTextures::withoutRim)
                : prefix == TagPrefix.BARE_WIRE
                ? read(BARE_WIRE).map(image -> frame(image, 0))
                : BaseTextures.get(material.getIconSet(), prefix);
        if (base.isEmpty()) {
            return Optional.empty();
        }
        boolean small = prefix == TagPrefix.SMALL_DUST || prefix == TagPrefix.TINY_DUST;
        if (material == Materials.CRYSTAL_MATRIX) {
            return read(CRYSTAL_MATRIX).map(ingot -> new Result(
                    ball ? crystalBall(base.get(), ingot) : crystal(base.get(), ingot), CRYSTAL_MATRIX, null, null));
        }
        if (material == Materials.NEUTRONIUM) {
            BufferedImage shape = ball ? BaseTextures.readCustom("enderium", "grinding_ball").orElse(base.get()) : base.get();
            return read(NEUTRONIUM).map(ingot -> new Result(neutronium(shape, ingot, prefix == TagPrefix.WIRE, ball),
                    NEUTRONIUM, "avaritia:misc/halo_noise", small ? NEUTRONIUM_SMALL_HALO : NEUTRONIUM_HALO));
        }
        if (material == Materials.INFINITY) {
            return read(INFINITY).map(ingot -> new Result(infinity(base.get(), ingot), INFINITY, "avaritia:misc/halo", INFINITY_HALO));
        }
        if (material == Materials.BLAZE_CUBE) {
            return read(BLAZE_CUBE).map(ingot -> new Result(blazeCube(base.get(), ingot), BLAZE_CUBE, null, null));
        }
        return Optional.empty();
    }

    private static Optional<BufferedImage> read(ResourceLocation texture) {
        return SOURCES.computeIfAbsent(texture, BaseTextures::readModTextureFrames);
    }

    private static BufferedImage crystal(BufferedImage base, BufferedImage ingot) {
        BufferedImage result = TextureColorizer.colorizePalette(base, frame(ingot, 0), false);
        Rectangle bounds = bounds(result);
        int right = bounds.x + bounds.width;
        if (bounds.width < 9) {
            stamp(result, ingot, SMALL_STAR, 8, 10, clamp(right - 2, 2, 13), clamp(bounds.y + 1, 1, 13));
        } else {
            stamp(result, ingot, BIG_STAR, 12, 5, clamp(right - 4, 3, 12), clamp(bounds.y + 3, 4, 11));
        }
        return result;
    }

    private static BufferedImage crystalBall(BufferedImage base, BufferedImage ingot) {
        int[] body = {ingot.getRGB(1, 7), ingot.getRGB(1, 10), ingot.getRGB(2, 8), ingot.getRGB(4, 6), ingot.getRGB(4, 7)};
        int light = ingot.getRGB(1, 6);
        int white = ingot.getRGB(4, 9);
        int size = base.getWidth();
        float[] range = range(base);
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = base.getRGB(x, y);
                if (!opaque(argb)) {
                    continue;
                }
                int color;
                if (isEdge(base, x, y)) {
                    color = x + y < 15 ? ingot.getRGB(0, 6) : x + y < 19 ? ingot.getRGB(0, 9) : ingot.getRGB(15, 6);
                } else {
                    color = body[Math.min(4, (int) (normalize(argb, range) * 5))];
                    int diagonal = x + y;
                    if ((diagonal == 9 || diagonal == 13 || diagonal == 17) && Math.floorMod(x - y, 3) != 0) {
                        color = light;
                    }
                    if (diagonal == 9 && x >= 3 && x <= 5) {
                        color = white;
                    }
                }
                result.setRGB(x, y, color);
            }
        }
        stamp(result, ingot, BIG_STAR, 12, 5, 11, 4);
        return result;
    }

    private static BufferedImage neutronium(BufferedImage base, BufferedImage ingot, boolean bottomRim, boolean ball) {
        int size = base.getWidth();
        int frames = ingot.getHeight() / ingot.getWidth();
        List<Integer> inner = new ArrayList<>(new LinkedHashSet<>(pixels(frame(ingot, 0), false)));
        inner.sort(Comparator.comparingDouble(AvaritiaTextures::luminance));
        List<List<Integer>> rims = new ArrayList<>();
        for (int k = 0; k < frames; k++) {
            rims.add(pixels(frame(ingot, k), true));
        }
        float[] range = range(ball ? withoutRim(base) : base);
        BufferedImage result = new BufferedImage(size, size * frames, BufferedImage.TYPE_INT_ARGB);
        int index = 0;
        for (int i = 0; i < size * size; i++) {
            int x = ball ? i / size : i % size;
            int y = ball ? i % size : i / size;
            int argb = base.getRGB(x, y);
            if (!opaque(argb)) {
                continue;
            }
            boolean rim = bottomRim ? y + 1 >= size || !opaque(base.getRGB(x, y + 1)) : isEdge(base, x, y);
            if (rim) {
                for (int k = 0; k < frames; k++) {
                    List<Integer> colors = rims.get(k);
                    result.setRGB(x, y + k * size, colors.get((index * 7 + 3) % colors.size()));
                }
                index++;
            } else {
                float t = normalize(argb, range);
                int color = ball
                        ? inner.get(Math.min(inner.size() - 1, (int) (Math.pow(t, 1.5) * inner.size())))
                        : inner.get(Math.min(inner.size() - 1, (int) (Math.pow(t, 2.2) * (inner.size() - 1))));
                for (int k = 0; k < frames; k++) {
                    result.setRGB(x, y + k * size, color);
                }
            }
        }
        return result;
    }

    private static BufferedImage infinity(BufferedImage base, BufferedImage ingot) {
        int size = base.getWidth();
        int frames = ingot.getHeight() / ingot.getWidth();
        BufferedImage first = frame(ingot, 0);
        Rectangle bounds = bounds(base);
        float centerX = bounds.x + bounds.width / 2.0F;
        float centerY = bounds.y + bounds.height / 2.0F;
        float[] range = range(base);
        BufferedImage rainbow = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = base.getRGB(x, y);
                if (!opaque(argb)) {
                    continue;
                }
                float t = normalize(argb, range);
                float hue = (float) (Math.atan2(y - centerY, x - centerX) / (2 * Math.PI) + 1.0);
                rainbow.setRGB(x, y, Color.HSBtoRGB(hue, 0.95F - 0.35F * t, 0.5F + 0.5F * t));
            }
        }
        BufferedImage result = new BufferedImage(size, size * frames, BufferedImage.TYPE_INT_ARGB);
        for (int k = 0; k < frames; k++) {
            float[][] fit = fit(first, frame(ingot, k));
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int argb = rainbow.getRGB(x, y);
                    if (opaque(argb)) {
                        result.setRGB(x, y + k * size, apply(argb, fit));
                    }
                }
            }
        }
        return result;
    }

    private static BufferedImage blazeCube(BufferedImage base, BufferedImage ingot) {
        int size = base.getWidth();
        int frames = ingot.getHeight() / ingot.getWidth();
        BufferedImage first = frame(ingot, 0);
        List<int[]> positions = new ArrayList<>();
        for (int y = 0; y < first.getHeight(); y++) {
            for (int x = 0; x < first.getWidth(); x++) {
                if (opaque(first.getRGB(x, y))) {
                    positions.add(new int[]{x, y});
                }
            }
        }
        positions.sort(Comparator.comparingDouble(p -> luminance(first.getRGB(p[0], p[1]))));
        float[] range = range(base);
        BufferedImage result = new BufferedImage(size, size * frames, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = base.getRGB(x, y);
                if (!opaque(argb)) {
                    continue;
                }
                int[] position = positions.get(Math.min(positions.size() - 1, (int) (normalize(argb, range) * positions.size())));
                for (int k = 0; k < frames; k++) {
                    result.setRGB(x, y + k * size, ingot.getRGB(position[0], position[1] + k * ingot.getWidth()));
                }
            }
        }
        return result;
    }

    private static BufferedImage withoutRim(BufferedImage ball) {
        int size = ball.getWidth();
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int argb = ball.getRGB(x, y);
                if (opaque(argb) && !isEdge(ball, x, y)) {
                    result.setRGB(x, y, argb);
                }
            }
        }
        return result;
    }

    private static int[][] star(int vertical, int horizontal) {
        List<int[]> offsets = new ArrayList<>();
        offsets.add(new int[]{0, 0});
        for (int d = -vertical; d <= vertical; d++) {
            if (d != 0) {
                offsets.add(new int[]{0, d});
            }
        }
        for (int d = -horizontal; d <= horizontal; d++) {
            if (d != 0) {
                offsets.add(new int[]{d, 0});
            }
        }
        return offsets.toArray(int[][]::new);
    }

    private static void stamp(BufferedImage image, BufferedImage ingot, int[][] star, int sourceX, int sourceY, int x, int y) {
        for (int[] offset : star) {
            int targetX = x + offset[0];
            int targetY = y + offset[1];
            if (targetX >= 0 && targetY >= 0 && targetX < image.getWidth() && targetY < image.getHeight()) {
                image.setRGB(targetX, targetY, ingot.getRGB(sourceX + offset[0], sourceY + offset[1]));
            }
        }
    }

    private static float[][] fit(BufferedImage from, BufferedImage to) {
        float[][] result = new float[3][2];
        for (int channel = 0; channel < 3; channel++) {
            int shift = 16 - channel * 8;
            double sumX = 0, sumY = 0, sumXX = 0, sumXY = 0;
            int count = 0;
            for (int y = 0; y < from.getHeight(); y++) {
                for (int x = 0; x < from.getWidth(); x++) {
                    int argb = from.getRGB(x, y);
                    if (!opaque(argb)) {
                        continue;
                    }
                    double a = (argb >> shift) & 0xFF;
                    double b = (to.getRGB(x, y) >> shift) & 0xFF;
                    sumX += a;
                    sumY += b;
                    sumXX += a * a;
                    sumXY += a * b;
                    count++;
                }
            }
            double variance = count * sumXX - sumX * sumX;
            double slope = variance == 0 ? 1 : (count * sumXY - sumX * sumY) / variance;
            result[channel][0] = (float) slope;
            result[channel][1] = (float) ((sumY - slope * sumX) / Math.max(1, count));
        }
        return result;
    }

    private static int apply(int argb, float[][] fit) {
        int result = argb & 0xFF000000;
        for (int channel = 0; channel < 3; channel++) {
            int shift = 16 - channel * 8;
            float value = fit[channel][0] * ((argb >> shift) & 0xFF) + fit[channel][1];
            result |= clamp(Math.round(value), 0, 255) << shift;
        }
        return result;
    }

    private static List<Integer> pixels(BufferedImage image, boolean bright) {
        List<Integer> result = new ArrayList<>();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                if (opaque(argb) && luminance(argb) >= NEUTRONIUM_RIM == bright) {
                    result.add(argb);
                }
            }
        }
        return result;
    }

    private static BufferedImage frame(BufferedImage image, int index) {
        int size = image.getWidth();
        return image.getSubimage(0, index * size, size, size);
    }

    private static Rectangle bounds(BufferedImage image) {
        int minX = image.getWidth(), minY = image.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        return maxX < 0 ? new Rectangle() : new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private static float[] range(BufferedImage image) {
        float min = 1, max = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                if (opaque(argb)) {
                    float l = luminance(argb);
                    min = Math.min(min, l);
                    max = Math.max(max, l);
                }
            }
        }
        return new float[]{min, max};
    }

    private static float normalize(int argb, float[] range) {
        return range[1] > range[0] ? (luminance(argb) - range[0]) / (range[1] - range[0]) : 0.5F;
    }

    private static boolean isEdge(BufferedImage image, int x, int y) {
        for (int[] offset : FOUR) {
            int nx = x + offset[0];
            int ny = y + offset[1];
            if (nx < 0 || ny < 0 || nx >= image.getWidth() || ny >= image.getHeight() || (image.getRGB(nx, ny) >>> 24) == 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean opaque(int argb) {
        return (argb >>> 24) == 0xFF;
    }

    private static float luminance(int argb) {
        return (0.299F * ((argb >> 16) & 0xFF) + 0.587F * ((argb >> 8) & 0xFF) + 0.114F * (argb & 0xFF)) / 255.0F;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
