package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Materials;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.texture.BaseTextures;
import io.github.twister716.unimats.client.texture.TextureColorizer;
import io.github.twister716.unimats.compat.oritech.OritechRecipes;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public final class OreOutlines {
    public static final String OUTLINE_PACK = UniMats.MOD_ID + "_ore_outlines";
    public static final String GLOW_PACK = UniMats.MOD_ID + "_ore_glow";

    private static final ResourceLocation STONE = vanillaTexture("stone");
    private static final ResourceLocation DEEPSLATE = vanillaTexture("deepslate");
    private static final ResourceLocation NETHERRACK = vanillaTexture("netherrack");
    private static final ResourceLocation BEDROCK = vanillaTexture("bedrock");
    private static final List<String> VANILLA_ORES = List.of("coal", "iron", "copper", "gold", "redstone", "lapis", "diamond", "emerald");
    private static final String ORITECH_NODE = "resource_node_";
    private static final Map<String, Set<Integer>> VANILLA_RIMS = Map.of(
            "emerald", Set.of(0x375B3E),
            "redstone", Set.of(0x845959),
            "nether_quartz", Set.of(0x6F5843, 0xAC716A),
            "nether_gold", Set.of(0xB34316));

    private static final int TOP = 1;
    private static final int RIGHT = 2;
    private static final int BOTTOM = 4;
    private static final int LEFT = 8;
    private static final int TOP_LEFT = 16;
    private static final int TOP_RIGHT = 32;
    private static final int BOTTOM_RIGHT = 64;
    private static final int BOTTOM_LEFT = 128;
    private static final int[][] TILES = {
            {BOTTOM_RIGHT, RIGHT | TOP_RIGHT | BOTTOM_RIGHT, TOP_RIGHT},
            {BOTTOM | BOTTOM_LEFT | BOTTOM_RIGHT, 0, TOP | TOP_LEFT | TOP_RIGHT},
            {BOTTOM_LEFT, LEFT | TOP_LEFT | BOTTOM_LEFT, TOP_LEFT},
            {BOTTOM | RIGHT | TOP_RIGHT | BOTTOM_RIGHT | BOTTOM_LEFT, 0xFF & ~LEFT, TOP | RIGHT | TOP_LEFT | TOP_RIGHT | BOTTOM_RIGHT},
            {0xFF & ~TOP, 0xFF, 0xFF & ~BOTTOM},
            {BOTTOM | LEFT | TOP_LEFT | BOTTOM_LEFT | BOTTOM_RIGHT, 0xFF & ~RIGHT, TOP | LEFT | TOP_LEFT | TOP_RIGHT | BOTTOM_LEFT}
    };
    private static final int[] PATTERN = {3, 2, 2, 3, 4, 3, 2, 1, 2, 3, 3, 2, 2, 3, 4, 3};
    private static final int SHADES = 5;
    private static final int EMISSION = 0xC8;
    private static final int NO_EMISSION = 0xFF000000;
    private static final int ICON_SIZE = 64;
    private static final int ICON_DARKNESS = 0x333333;
    private static final int GRAY_CHROMA = 12;
    private static final int TINT_SATURATION = 30;
    private static final int RIM_BELOW = 15;
    private static final int RIM_ABOVE = 25;

    @Nullable
    private static List<Entry> cachedEntries;

    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();

    private record Entry(ResourceLocation block, BufferedImage spots, List<Integer> shades, Set<ResourceLocation> members) {
        String name() {
            return block.getNamespace() + "_" + block.getPath();
        }
    }

    private OreOutlines() {
    }

    public static Map<ResourceLocation, byte[]> outlines() {
        boolean glow = Minecraft.getInstance().getResourcePackRepository().getSelectedIds().contains(GLOW_PACK);
        OreOutlines outlines = new OreOutlines();
        entries().forEach(entry -> outlines.outline(entry, glow));
        return outlines.files;
    }

    public static Map<ResourceLocation, byte[]> glow() {
        OreOutlines outlines = new OreOutlines();
        entries().forEach(outlines::glow);
        return outlines.files;
    }

    public static byte[] outlineIcon() {
        return icon((ore, spots) -> {
            List<Integer> shades = shades(spots);
            if (!shades.isEmpty()) {
                BufferedImage tile = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                drawTile(tile, 0, 0, 0xFF, shades);
                ore.getGraphics().drawImage(tile, 0, 0, null);
            }
            return ore;
        });
    }

    public static byte[] glowIcon() {
        return icon((ore, spots) -> {
            BufferedImage dark = TextureColorizer.multiply(ore, ICON_DARKNESS);
            dark.getGraphics().drawImage(spots, 0, 0, null);
            return dark;
        });
    }

    private static byte[] icon(BiFunction<BufferedImage, BufferedImage, BufferedImage> draw) {
        Optional<BufferedImage> ore = GeneratedAssets.oreTexture(Materials.TIN, STONE);
        Optional<BufferedImage> spots = GeneratedAssets.oreOverlay(Materials.TIN).map(OreOutlines::opaqueOnly);
        if (ore.isEmpty() || spots.isEmpty()) {
            return new byte[0];
        }
        BufferedImage image = draw.apply(ore.get(), spots.get());
        BufferedImage scaled = new BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
        scaled.getGraphics().drawImage(image, 0, 0, ICON_SIZE, ICON_SIZE, null);
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(scaled, "png", output);
            return output.toByteArray();
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write pack icon", e);
            return new byte[0];
        }
    }

    private static synchronized List<Entry> entries() {
        if (cachedEntries == null) {
            List<Entry> entries = new ArrayList<>();
            addUniMatsOres(entries);
            addVanillaOres(entries);
            addOritechNodes(entries);
            cachedEntries = List.copyOf(entries);
        }
        return cachedEntries;
    }

    private static void addUniMatsOres(List<Entry> entries) {
        Map<String, Set<ResourceLocation>> groups = new LinkedHashMap<>();
        Map<String, Optional<BufferedImage>> spots = new LinkedHashMap<>();
        UniMatsContent.forEachRegistered((material, prefix) -> {
            if (prefix.getOreGround().isEmpty()) {
                return;
            }
            UniMatsContent.getItem(material, prefix).ifPresent(item -> {
                String group = material.getName() + (prefix == TagPrefix.RESOURCE_NODE ? "/node" : "/ore");
                groups.computeIfAbsent(group, key -> new LinkedHashSet<>()).add(BuiltInRegistries.ITEM.getKey(item));
                spots.computeIfAbsent(material.getName(), key -> GeneratedAssets.oreOverlay(material).map(OreOutlines::opaqueOnly));
            });
        });
        groups.forEach((group, members) -> spots.get(group.substring(0, group.indexOf('/')))
                .ifPresent(image -> members.forEach(block -> add(entries, block, image, members))));
    }

    private static void addVanillaOres(List<Entry> entries) {
        Optional<BufferedImage> stone = BaseTextures.readVanilla(STONE);
        Optional<BufferedImage> deepslate = BaseTextures.readVanilla(DEEPSLATE);
        Optional<BufferedImage> netherrack = BaseTextures.readVanilla(NETHERRACK);
        for (String ore : VANILLA_ORES) {
            ResourceLocation stoneOre = vanilla(ore + "_ore");
            ResourceLocation deepslateOre = vanilla("deepslate_" + ore + "_ore");
            Set<ResourceLocation> members = new LinkedHashSet<>(List.of(stoneOre, deepslateOre));
            Set<Integer> rims = VANILLA_RIMS.getOrDefault(ore, Set.of());
            addFromTexture(entries, stoneOre, BaseTextures.readVanilla(vanillaTexture(stoneOre.getPath())), stone, members, rims);
            addFromTexture(entries, deepslateOre, BaseTextures.readVanilla(vanillaTexture(deepslateOre.getPath())), deepslate, members, rims);
        }
        for (String ore : List.of("nether_gold", "nether_quartz")) {
            ResourceLocation block = vanilla(ore + "_ore");
            addFromTexture(entries, block, BaseTextures.readVanilla(vanillaTexture(block.getPath())), netherrack, Set.of(block), VANILLA_RIMS.get(ore));
        }
    }

    private static void addOritechNodes(List<Entry> entries) {
        Optional<BufferedImage> bedrock = BaseTextures.readVanilla(BEDROCK);
        BuiltInRegistries.BLOCK.keySet().stream()
                .filter(id -> id.getNamespace().equals(OritechRecipes.MOD_ID) && id.getPath().startsWith(ORITECH_NODE))
                .sorted()
                .forEach(id -> addFromTexture(entries, id, BaseTextures.readModTextureFrames(UniMats.id(OritechRecipes.MOD_ID, "block/" + id.getPath())),
                        bedrock, Set.of(id), Set.of()));
    }

    private static void addFromTexture(List<Entry> entries, ResourceLocation block, Optional<BufferedImage> ore,
                                       Optional<BufferedImage> ground, Set<ResourceLocation> members, Set<Integer> rims) {
        if (ore.isPresent() && ground.isPresent()) {
            add(entries, block, spotsOf(ore.get(), ground.get(), rims), members);
        }
    }

    private static void add(List<Entry> entries, ResourceLocation block, BufferedImage spots, Set<ResourceLocation> members) {
        List<Integer> shades = shades(spots);
        if (!shades.isEmpty()) {
            entries.add(new Entry(block, spots, shades, members));
        }
    }

    private void outline(Entry entry, boolean glow) {
        String texture = "block/outline/" + entry.name();
        BufferedImage edges = edges(entry.shades());
        png("textures/" + texture, edges);
        if (glow) {
            png("textures/" + texture + "_s", emission(edges));
        }
        meta("textures/" + texture, "{\"fusion\":{\"type\":\"connecting\",\"layout\":\"overlay\",\"emissive\":" + glow + ",\"render_type\":\"cutout\","
                + "\"connections\":{\"type\":\"not\",\"predicate\":{\"type\":\"match_block\",\"blocks\":" + quoted(entry.members()) + ",\"ignore_missing\":true}}}}");
        append(entry, texture);
    }

    private void glow(Entry entry) {
        String texture = "block/glow/" + entry.name();
        png("textures/" + texture, entry.spots());
        png("textures/" + texture + "_s", emission(entry.spots()));
        meta("textures/" + texture, "{\"fusion\":{\"type\":\"base\",\"emissive\":true,\"render_type\":\"cutout\"}}");
        append(entry, texture);
    }

    private void append(Entry entry, String texture) {
        String model = UniMats.MOD_ID + ":" + texture;
        json("models/" + texture, model(model));
        json("fusion/model_modifiers/blocks/" + texture.replace('/', '_'),
                "{\"targets\":[\"" + entry.block() + "\"],\"append_models\":[\"" + model + "\"]}");
    }

    private static BufferedImage spotsOf(BufferedImage ore, BufferedImage ground, Set<Integer> rims) {
        Set<Integer> groundColors = new LinkedHashSet<>();
        for (int y = 0; y < ground.getHeight(); y++) {
            for (int x = 0; x < ground.getWidth(); x++) {
                groundColors.add(ground.getRGB(x, y) & 0xFFFFFF);
            }
        }
        int darkest = groundColors.stream().mapToInt(OreOutlines::luminance).min().orElse(0) / 1000;
        int lightest = groundColors.stream().mapToInt(OreOutlines::luminance).max().orElse(0) / 1000;
        BufferedImage result = new BufferedImage(ore.getWidth(), ore.getHeight(), BufferedImage.TYPE_INT_ARGB);
        boolean found = false;
        for (int y = 0; y < Math.min(ore.getHeight(), ground.getHeight()); y++) {
            for (int x = 0; x < Math.min(ore.getWidth(), ground.getWidth()); x++) {
                int argb = ore.getRGB(x, y);
                int rgb = argb & 0xFFFFFF;
                if ((argb >>> 24) != 0xFF || groundColors.contains(rgb) || rims.contains(rgb) || isRim(rgb, darkest, lightest)) {
                    continue;
                }
                result.setRGB(x, y, argb);
                found = true;
            }
        }
        return found ? result : opaqueOnly(TextureColorizer.subtract(ore, ground));
    }

    private static boolean isRim(int rgb, int darkest, int lightest) {
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        int max = Math.max(red, Math.max(green, blue));
        int chroma = max - Math.min(red, Math.min(green, blue));
        int luminance = luminance(rgb) / 1000;
        boolean grayish = chroma <= GRAY_CHROMA || chroma * 100 < TINT_SATURATION * max;
        return grayish && luminance >= darkest - RIM_BELOW && luminance <= lightest + RIM_ABOVE;
    }

    private static String model(String texture) {
        String faces = List.of("down", "up", "north", "south", "west", "east").stream()
                .map(face -> "\"" + face + "\":{\"uv\":[0,0,16,16],\"texture\":\"#layer\",\"cullface\":\"" + face + "\"}")
                .collect(Collectors.joining(","));
        return "{\"render_type\":\"minecraft:cutout\",\"textures\":{\"particle\":\"" + texture + "\",\"layer\":\"" + texture
                + "\"},\"elements\":[{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{" + faces + "}}]}";
    }

    private static BufferedImage opaqueOnly(BufferedImage image) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                if ((argb >>> 24) == 0xFF) {
                    result.setRGB(x, y, argb);
                }
            }
        }
        return result;
    }

    private static List<Integer> shades(BufferedImage spots) {
        Set<Integer> colors = new LinkedHashSet<>();
        for (int y = 0; y < spots.getHeight(); y++) {
            for (int x = 0; x < spots.getWidth(); x++) {
                int argb = spots.getRGB(x, y);
                if ((argb >>> 24) == 0xFF) {
                    colors.add(argb);
                }
            }
        }
        if (colors.isEmpty()) {
            return List.of();
        }
        List<Integer> sorted = colors.stream().sorted(Comparator.comparingInt(OreOutlines::luminance)).toList();
        List<Integer> shades = new ArrayList<>(SHADES);
        for (int i = 0; i < SHADES; i++) {
            shades.add(sorted.get(i * (sorted.size() - 1) / (SHADES - 1)));
        }
        return shades;
    }

    private static int luminance(int argb) {
        return ((argb >> 16) & 0xFF) * 299 + ((argb >> 8) & 0xFF) * 587 + (argb & 0xFF) * 114;
    }

    private static BufferedImage edges(List<Integer> shades) {
        BufferedImage sheet = new BufferedImage(96, 48, BufferedImage.TYPE_INT_ARGB);
        for (int column = 0; column < TILES.length; column++) {
            for (int row = 0; row < TILES[column].length; row++) {
                drawTile(sheet, column * 16, row * 16, TILES[column][row], shades);
            }
        }
        return sheet;
    }

    private static void drawTile(BufferedImage sheet, int left, int top, int parts, List<Integer> shades) {
        if (parts == 0) {
            return;
        }
        for (int i = 0; i < 16; i++) {
            int color = shades.get(PATTERN[i]);
            if ((parts & TOP) != 0) {
                sheet.setRGB(left + i, top, color);
            }
            if ((parts & BOTTOM) != 0) {
                sheet.setRGB(left + 15 - i, top + 15, color);
            }
            if ((parts & LEFT) != 0) {
                sheet.setRGB(left, top + 15 - i, color);
            }
            if ((parts & RIGHT) != 0) {
                sheet.setRGB(left + 15, top + i, color);
            }
        }
        int corner = shades.get(SHADES - 1);
        if ((parts & TOP_LEFT) != 0) {
            sheet.setRGB(left, top, corner);
        }
        if ((parts & TOP_RIGHT) != 0) {
            sheet.setRGB(left + 15, top, corner);
        }
        if ((parts & BOTTOM_RIGHT) != 0) {
            sheet.setRGB(left + 15, top + 15, corner);
        }
        if ((parts & BOTTOM_LEFT) != 0) {
            sheet.setRGB(left, top + 15, corner);
        }
    }

    private static BufferedImage emission(BufferedImage image) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                result.setRGB(x, y, (image.getRGB(x, y) >>> 24) == 0xFF ? EMISSION << 24 : NO_EMISSION);
            }
        }
        return result;
    }

    private static String quoted(Set<ResourceLocation> blocks) {
        return blocks.stream().map(ResourceLocation::toString).map(id -> "\"" + id + "\"").collect(Collectors.joining(",", "[", "]"));
    }

    private static ResourceLocation vanilla(String path) {
        return UniMats.id("minecraft", path);
    }

    private static ResourceLocation vanillaTexture(String name) {
        return UniMats.id("minecraft", "textures/block/" + name + ".png");
    }

    private void png(String path, BufferedImage image) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            files.put(UniMats.id(path + ".png"), output.toByteArray());
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write texture {}", path, e);
        }
    }

    private void json(String path, String content) {
        files.put(UniMats.id(path + ".json"), content.getBytes(StandardCharsets.UTF_8));
    }

    private void meta(String texture, String content) {
        files.put(UniMats.id(texture + ".png.mcmeta"), content.getBytes(StandardCharsets.UTF_8));
    }
}
