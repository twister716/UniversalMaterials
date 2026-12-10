package io.github.twister716.unimats.client.texture;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.IconSet;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.platform.ModSource;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

import javax.imageio.ImageIO;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class BaseTextures {
    private static final String BASE_DIR = "assets/" + UniMats.MOD_ID + "/textures/base/";
    private static final String CUSTOM_DIR = "assets/" + UniMats.MOD_ID + "/textures/item/custom/";
    private static final int VANILLA_FALLBACK_LEVELS = 8;
    private static final int RECESS_SHADOW = 0x4D000000;
    private static final Map<String, ResourceLocation> VANILLA_FALLBACKS = Map.of(
            "raw_block", UniMats.id("minecraft", "textures/block/raw_iron_block.png")
    );

    @Nullable
    private static Path root;

    private BaseTextures() {
    }

    public static Optional<String> getCustomTexture(Material material, TagPrefix prefix) {
        Path modRoot = root();
        if (modRoot == null) {
            return Optional.empty();
        }
        String path = material.getName() + "/" + prefix.getId().getPath();
        if (!Files.exists(modRoot.resolve(CUSTOM_DIR + path + ".png"))) {
            return Optional.empty();
        }
        return Optional.of(UniMats.MOD_ID + ":item/custom/" + path);
    }

    public static Optional<BufferedImage> readCustom(String material, String prefix) {
        Path modRoot = root();
        if (modRoot == null) {
            return Optional.empty();
        }
        Path path = modRoot.resolve(CUSTOM_DIR + material + "/" + prefix + ".png");
        return Files.exists(path) ? read(path) : Optional.empty();
    }

    public static Optional<BufferedImage> get(IconSet iconSet, TagPrefix prefix) {
        Path modRoot = root();
        if (modRoot == null) {
            return Optional.empty();
        }

        for (IconSet set = iconSet; set != null; set = set.getParent()) {
            Optional<Path> path = find(modRoot, set, prefix);
            if (path.isPresent()) {
                return read(path.get());
            }
        }
        for (IconSet set : IconSet.all()) {
            Optional<Path> path = find(modRoot, set, prefix);
            if (path.isPresent()) {
                return read(path.get());
            }
        }

        ResourceLocation fallback = VANILLA_FALLBACKS.get(prefix.getId().getPath());
        return fallback == null ? Optional.empty() : readVanilla(fallback).map(BaseTextures::posterize);
    }

    public static Optional<BufferedImage> getOreOverlay(String style) {
        Path modRoot = root();
        if (modRoot == null) {
            return Optional.empty();
        }
        Path path = modRoot.resolve(BASE_DIR + "ore/" + style + ".png");
        return Files.exists(path) ? read(path).map(BaseTextures::addRecessShadow) : Optional.empty();
    }

    /**
     * Adds a translucent shadow below and right of the ore pieces, unless the overlay already has one.
     */
    private static BufferedImage addRecessShadow(BufferedImage overlay) {
        int width = overlay.getWidth();
        int height = overlay.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int alpha = overlay.getRGB(x, y) >>> 24;
                if (alpha != 0 && alpha != 0xFF) {
                    return overlay;
                }
            }
        }
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = overlay.getRGB(x, y);
                if ((argb >>> 24) != 0) {
                    result.setRGB(x, y, argb);
                } else if (isSolid(overlay, x, y - 1) || isSolid(overlay, x - 1, y)) {
                    result.setRGB(x, y, RECESS_SHADOW);
                }
            }
        }
        return result;
    }

    private static boolean isSolid(BufferedImage image, int x, int y) {
        return x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight() && (image.getRGB(x, y) >>> 24) == 0xFF;
    }

    public static boolean modTextureExists(String modId, String path) {
        return modTexturePath(modId, path).filter(Files::exists).isPresent();
    }

    public static Optional<BufferedImage> readModTexture(String modId, String path) {
        return modTexturePath(modId, path).filter(Files::exists).flatMap(BaseTextures::read).map(image -> {
            BufferedImage frame = new BufferedImage(image.getWidth(), image.getWidth(), BufferedImage.TYPE_INT_ARGB);
            frame.getGraphics().drawImage(image, 0, 0, null);
            return frame;
        });
    }

    /**
     * Reads a texture of another mod with all its animation frames, e.g. "envirocore:item/powder/litherite".
     */
    public static Optional<BufferedImage> readModTextureFrames(ResourceLocation texture) {
        if (texture.getNamespace().equals("minecraft")) {
            return readVanilla(UniMats.id("minecraft", "textures/" + texture.getPath() + ".png"));
        }
        return modTexturePath(texture.getNamespace(), texture.getPath()).filter(Files::exists).flatMap(BaseTextures::read);
    }

    public static Optional<byte[]> readModTextureMeta(ResourceLocation texture) {
        Optional<Path> path = modTexturePath(texture.getNamespace(), texture.getPath())
                .map(png -> png.resolveSibling(png.getFileName() + ".mcmeta"))
                .filter(Files::exists);
        try {
            return path.isPresent() ? Optional.of(Files.readAllBytes(path.get())) : Optional.empty();
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to read texture metadata {}", path.get(), e);
            return Optional.empty();
        }
    }

    /**
     * Reads the first layer texture of another mod's item model, e.g. "nuclearcraftneohaul:item/ingot/boron".
     */
    public static Optional<ResourceLocation> readModItemTexture(ResourceLocation item) {
        Optional<Path> model = Platform.INSTANCE.getModSources().stream()
                .filter(source -> source.modId().equals(item.getNamespace()))
                .findFirst()
                .map(source -> source.root().resolve("assets/" + item.getNamespace() + "/models/item/" + item.getPath() + ".json"))
                .filter(Files::exists);
        if (model.isEmpty()) {
            return Optional.empty();
        }
        try (Reader reader = Files.newBufferedReader(model.get(), StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.get("textures") instanceof JsonObject textures && textures.has("layer0")) {
                return Optional.ofNullable(ResourceLocation.tryParse(textures.get("layer0").getAsString()));
            }
        } catch (IOException | RuntimeException e) {
            UniMats.LOGGER.error("Failed to read item model {}", model.get(), e);
        }
        return Optional.empty();
    }

    private static Optional<Path> modTexturePath(String modId, String path) {
        return Platform.INSTANCE.getModSources().stream()
                .filter(source -> source.modId().equals(modId))
                .findFirst()
                .map(source -> source.root().resolve("assets/" + modId + "/textures/" + path + ".png"));
    }

    public static Optional<BufferedImage> readVanilla(ResourceLocation location) {
        return readVanillaImage(location).map(image -> {
            int size = image.getWidth();
            BufferedImage frame = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            frame.getGraphics().drawImage(image, 0, 0, null);
            return frame;
        });
    }

    /**
     * Reads a texture with its stored colors. Grayscale PNGs are not brightened by the gray color space.
     */
    public static Optional<BufferedImage> readExactColors(ResourceLocation texture) {
        Optional<BufferedImage> image = texture.getNamespace().equals("minecraft")
                ? readVanillaImage(UniMats.id("minecraft", "textures/" + texture.getPath() + ".png"))
                : modTexturePath(texture.getNamespace(), texture.getPath()).filter(Files::exists).flatMap(BaseTextures::read);
        return image.map(BaseTextures::exactColors);
    }

    private static Optional<BufferedImage> readVanillaImage(ResourceLocation location) {
        IoSupplier<InputStream> supplier = Minecraft.getInstance().getVanillaPackResources()
                .getResource(PackType.CLIENT_RESOURCES, location);
        if (supplier == null) {
            return Optional.empty();
        }
        try (InputStream stream = supplier.get()) {
            return Optional.ofNullable(ImageIO.read(stream));
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to read vanilla texture {}", location, e);
            return Optional.empty();
        }
    }

    private static BufferedImage exactColors(BufferedImage image) {
        if (image.getColorModel().getColorSpace().getType() != ColorSpace.TYPE_GRAY) {
            return image;
        }
        Raster raster = image.getRaster();
        boolean alpha = raster.getNumBands() > 1;
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int gray = raster.getSample(x, y, 0) * 255 / ((1 << raster.getSampleModel().getSampleSize(0)) - 1);
                int a = alpha ? raster.getSample(x, y, 1) * 255 / ((1 << raster.getSampleModel().getSampleSize(1)) - 1) : 0xFF;
                result.setRGB(x, y, (a << 24) | (gray << 16) | (gray << 8) | gray);
            }
        }
        return result;
    }

    private static BufferedImage posterize(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        List<Integer> values = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                values.add(gray(image.getRGB(x, y)));
            }
        }
        List<Integer> sorted = new ArrayList<>(values);
        Collections.sort(sorted);

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int value = values.get(y * width + x);
                int rank = sorted.indexOf(value);
                int level = Math.min(VANILLA_FALLBACK_LEVELS - 1, rank * VANILLA_FALLBACK_LEVELS / sorted.size());
                int shade = 40 + level * 200 / (VANILLA_FALLBACK_LEVELS - 1);
                result.setRGB(x, y, 0xFF000000 | (shade << 16) | (shade << 8) | shade);
            }
        }
        return result;
    }

    private static int gray(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return Math.round(0.299F * r + 0.587F * g + 0.114F * b);
    }

    private static Optional<Path> find(Path modRoot, IconSet set, TagPrefix prefix) {
        Path path = modRoot.resolve(BASE_DIR + set.getId().getPath() + "/" + prefix.getId().getPath() + ".png");
        return Files.exists(path) ? Optional.of(path) : Optional.empty();
    }

    private static Optional<BufferedImage> read(Path path) {
        try (InputStream stream = Files.newInputStream(path)) {
            return Optional.ofNullable(ImageIO.read(stream));
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to read base texture {}", path, e);
            return Optional.empty();
        }
    }

    @Nullable
    private static Path root() {
        if (root == null) {
            root = Platform.INSTANCE.getModSources().stream()
                    .filter(source -> source.modId().equals(UniMats.MOD_ID))
                    .map(ModSource::root)
                    .findFirst()
                    .orElse(null);
        }
        return root;
    }
}
