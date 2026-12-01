package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Infusion;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.OreOverlay;
import io.github.twister716.unimats.api.tag.ExternalTexture;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.texture.BaseTextures;
import io.github.twister716.unimats.client.texture.TextureColorizer;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class GeneratedAssets {
    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();

    private GeneratedAssets() {
    }

    public static Map<ResourceLocation, byte[]> generate() {
        GeneratedAssets assets = new GeneratedAssets();
        UniMatsContent.forEachRegistered(assets::add);
        UniMats.LOGGER.debug("Generated {} client resources", assets.files.size());
        return assets.files;
    }

    private void add(Material material, TagPrefix prefix) {
        String name = UniMatsContent.id(material, prefix).getPath();

        Optional<String> custom = BaseTextures.getCustomTexture(material, prefix);
        Optional<ResourceLocation> external = material.getExternalModel(prefix);

        if (prefix.isBlock() && external.isPresent()) {
            json("blockstates/" + name, "{\"variants\":{\"\":{\"model\":\"" + external.get() + "\"}}}");
            json("models/item/" + name, "{\"parent\":\"" + external.get() + "\"}");
            return;
        }

        if (prefix.isBlock()) {
            String texture = custom.orElse(UniMats.MOD_ID + ":block/material/" + name);
            json("blockstates/" + name, "{\"variants\":{\"\":{\"model\":\"" + UniMats.MOD_ID + ":block/" + name + "\"}}}");
            json("models/block/" + name, "{\"parent\":\"minecraft:block/cube_all\",\"textures\":{\"all\":\"" + texture + "\"}}");
            json("models/item/" + name, "{\"parent\":\"" + UniMats.MOD_ID + ":block/" + name + "\"}");
            if (custom.isEmpty()) {
                texture("textures/block/material/" + name, material, prefix);
            }
            return;
        }

        if (external.isPresent()) {
            json("models/item/" + name, "{\"parent\":\"" + external.get() + "\"}");
            return;
        }

        Optional<ExternalTexture> externalTexture = prefix.getExternalTexture();
        if (custom.isEmpty() && externalTexture.isPresent()) {
            ExternalTexture source = externalTexture.get();
            String own = String.format(source.materialPattern(), material.getName());
            if (BaseTextures.modTextureExists(source.modId(), own)) {
                json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + source.modId() + ":" + own + "\"}}");
            } else {
                json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + UniMats.MOD_ID + ":item/material/" + name + "\"}}");
                externalTexture(source, material, prefix).ifPresentOrElse(
                        image -> png("textures/item/material/" + name, image),
                        () -> UniMats.LOGGER.warn("No base texture for {} {}", material, prefix));
            }
            return;
        }

        String texture = custom.orElse(UniMats.MOD_ID + ":item/material/" + name);
        json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + texture + "\"}}");
        if (custom.isEmpty()) {
            texture("textures/item/material/" + name, material, prefix);
        }
    }

    private static BufferedImage colorize(BufferedImage base, Material material, TagPrefix prefix) {
        if (prefix == TagPrefix.RAW) {
            return TextureColorizer.colorizeRaw(base, material.getRawColor());
        }
        if (prefix.isOreRelated()) {
            return TextureColorizer.colorizeOre(base, material.getRawColor());
        }
        return TextureColorizer.colorize(base, material.getColor());
    }

    private static Optional<BufferedImage> externalTexture(ExternalTexture source, Material material, TagPrefix prefix) {
        Optional<Infusion> infusion = prefix == TagPrefix.ENRICHED ? material.getInfusion() : Optional.empty();
        String template = String.format(source.materialPattern(), infusion.map(Infusion::enrichedTemplate).orElse(source.templateMaterial()));
        int color = infusion.map(Infusion::color).orElse(material.getColor());
        Optional<BufferedImage> palette = infusion.flatMap(present -> material.getPaletteTexture()).flatMap(BaseTextures::readModTextureFrames);
        return BaseTextures.readModTexture(source.modId(), template).map(image -> palette.isPresent()
                ? TextureColorizer.colorizePalette(image, palette.get(), material.hasPaletteGlow())
                : TextureColorizer.recolor(image, color, source.keepGrayPixels()));
    }

    private static Optional<BufferedImage> oreTexture(Material material, ResourceLocation ground) {
        Optional<BufferedImage> background = BaseTextures.readVanilla(ground);
        Optional<BufferedImage> overlay = material.getOreOverlay().isPresent()
                ? material.getOreOverlay().flatMap(GeneratedAssets::modOreOverlay)
                : material.getOreStyle().flatMap(BaseTextures::getOreOverlay)
                .map(image -> TextureColorizer.colorizeOre(image, material.getRawColor()));
        if (background.isEmpty() || overlay.isEmpty()) {
            return Optional.empty();
        }
        BufferedImage result = background.get();
        Graphics2D graphics = result.createGraphics();
        graphics.drawImage(overlay.get(), 0, 0, result.getWidth(), result.getHeight(), null);
        graphics.dispose();
        return Optional.of(result);
    }

    private static Optional<BufferedImage> modOreOverlay(OreOverlay source) {
        return BaseTextures.readModTextureFrames(source.texture())
                .flatMap(ore -> BaseTextures.readVanilla(source.ground()).map(ground -> TextureColorizer.subtract(ore, ground)));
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

    private void texture(String path, Material material, TagPrefix prefix) {
        Optional<ResourceLocation> palette = material.getPaletteTexture();
        if (palette.isPresent() && prefix.getOreGround().isEmpty()) {
            Optional<BufferedImage> base = BaseTextures.get(material.getIconSet(), prefix);
            Optional<BufferedImage> colors = BaseTextures.readModTextureFrames(palette.get());
            if (base.isPresent() && colors.isPresent()) {
                png(path, TextureColorizer.colorizePalette(base.get(), colors.get(), material.hasPaletteGlow()));
                BaseTextures.readModTextureMeta(palette.get()).ifPresent(meta -> files.put(UniMats.id(path + ".png.mcmeta"), meta));
                return;
            }
        }
        Optional<BufferedImage> image = prefix.getOreGround().isPresent()
                ? oreTexture(material, prefix.getOreGround().get())
                : BaseTextures.get(material.getIconSet(), prefix).map(base -> colorize(base, material, prefix));
        if (image.isEmpty()) {
            UniMats.LOGGER.warn("No base texture for {} {}", material, prefix);
            return;
        }

        png(path, image.get());
    }
}
