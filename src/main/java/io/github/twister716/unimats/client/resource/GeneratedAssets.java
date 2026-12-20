package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Infusion;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialGroup;
import io.github.twister716.unimats.api.material.OreOverlay;
import io.github.twister716.unimats.api.material.TextureStyle;
import io.github.twister716.unimats.api.tag.ExternalTexture;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.texture.AvaritiaTextures;
import io.github.twister716.unimats.client.texture.BaseTextures;
import io.github.twister716.unimats.client.texture.StyledTextures;
import io.github.twister716.unimats.client.texture.TextureColorizer;
import io.github.twister716.unimats.compat.avaritia.AvaritiaSingularities;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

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
    private static final ResourceLocation SINGULARITY_BASE = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/singularity/singularity");
    private static final ResourceLocation SINGULARITY_OVERLAY = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/singularity/singularity_overlay");
    private static final ResourceLocation INFINITY_INGOT = UniMats.id(AvaritiaSingularities.MOD_ID, "item/resource/infinity/infinity_ingot");
    private static final float SINGULARITY_UNDERLAY = 0.55F;
    private static final float COSMIC_THRESHOLD = 0.45F;

    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();

    private GeneratedAssets() {
    }

    public static Map<ResourceLocation, byte[]> generate() {
        GeneratedAssets assets = new GeneratedAssets();
        UniMatsContent.forEachRegistered(assets::add);
        UniMatsContent.getGroupSingularities().forEach(assets::groupSingularity);
        if (BuiltInRegistries.ITEM.containsKey(UniMatsContent.AVARITIA_ICON)) {
            assets.json("models/item/" + UniMatsContent.AVARITIA_ICON.getPath(),
                    "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + INFINITY_INGOT + "\"}}");
        }
        UniMats.LOGGER.debug("Generated {} client resources", assets.files.size());
        return assets.files;
    }

    private void add(Material material, TagPrefix prefix) {
        String name = UniMatsContent.id(material, prefix).getPath();
        if (prefix == TagPrefix.SINGULARITY) {
            singularity(name, material);
            return;
        }

        Optional<AvaritiaTextures.Result> avaritia = AvaritiaTextures.create(material, prefix);
        if (avaritia.isPresent()) {
            avaritiaItem(name, avaritia.get());
            return;
        }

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

    private void avaritiaItem(String name, AvaritiaTextures.Result result) {
        String texture = UniMats.MOD_ID + ":item/material/" + name;
        animated("textures/item/material/" + name, result.image(), result.metaSource());
        if (result.halo() == null) {
            json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + texture + "\"}}");
            return;
        }
        json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{"
                + "\"layer0\":\"" + texture + "\",\"halo\":\"" + result.haloTexture() + "\"},"
                + "\"loader\":\"avaritia:halo\",\"halo\":" + result.halo() + "}");
    }

    private void singularity(String name, Material material) {
        int color = material.getColor();
        Optional<BufferedImage> base = BaseTextures.readModTextureFrames(SINGULARITY_BASE);
        Optional<BufferedImage> overlay = BaseTextures.readModTextureFrames(SINGULARITY_OVERLAY);
        if (base.isEmpty() || overlay.isEmpty()) {
            UniMats.LOGGER.warn("Avaritia singularity textures not found for {}", name);
            return;
        }
        animated("textures/item/singularity/" + name + "_base", TextureColorizer.multiply(base.get(), TextureColorizer.scale(color, SINGULARITY_UNDERLAY)), SINGULARITY_BASE);
        animated("textures/item/singularity/" + name + "_overlay", TextureColorizer.multiply(overlay.get(), color), SINGULARITY_OVERLAY);
        json("models/item/singularity/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{"
                + "\"layer0\":\"" + UniMats.MOD_ID + ":item/singularity/" + name + "_base\","
                + "\"layer1\":\"" + UniMats.MOD_ID + ":item/singularity/" + name + "_overlay\","
                + "\"halo\":\"avaritia:misc/halo\"},"
                + "\"loader\":\"avaritia:halo\",\"halo\":{\"texture\":\"#halo\",\"color\":-16777216,\"size\":4,\"pulse\":false}}");
        String display = UniMats.MOD_ID + ":item/singularity/" + name;
        String source = AvaritiaSingularities.getSourceItem(material)
                .map(item -> item.getNamespace() + ":item/" + item.getPath())
                .orElse(display);
        json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{"
                + "\"layer0\":\"" + UniMats.MOD_ID + ":item/singularity/" + name + "_base\"},"
                + "\"overrides\":[{\"predicate\":{\"" + UniMats.MOD_ID + ":shift\":0},\"model\":\"" + display + "\"},"
                + "{\"predicate\":{\"" + UniMats.MOD_ID + ":shift\":1},\"model\":\"" + source + "\"}]}");
    }

    private void groupSingularity(MaterialGroup group, Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        Optional<BufferedImage> base = BaseTextures.readModTextureFrames(SINGULARITY_BASE);
        Optional<BufferedImage> overlay = BaseTextures.readModTextureFrames(SINGULARITY_OVERLAY);
        Optional<BufferedImage> rainbow = BaseTextures.readModTextureFrames(INFINITY_INGOT);
        if (base.isEmpty() || overlay.isEmpty() || rainbow.isEmpty()) {
            UniMats.LOGGER.warn("Avaritia textures not found for {}", name);
            return;
        }
        int color = group.getGradientEnd();
        int size = overlay.get().getWidth();
        BufferedImage shape = overlay.get().getSubimage(0, 0, size, size);
        animated("textures/item/singularity/" + name + "_base", TextureColorizer.multiply(base.get(), color), SINGULARITY_BASE);
        animated("textures/item/singularity/" + name + "_overlay", TextureColorizer.colorizePalette(shape, rainbow.get(), false), INFINITY_INGOT);
        png("textures/item/singularity/" + name + "_mask", TextureColorizer.darkMask(shape, COSMIC_THRESHOLD));
        int halo = 0xFF000000 | color;
        json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{"
                + "\"layer0\":\"" + UniMats.MOD_ID + ":item/singularity/" + name + "_base\","
                + "\"layer1\":\"" + UniMats.MOD_ID + ":item/singularity/" + name + "_overlay\","
                + "\"halo\":\"avaritia:misc/halo\"},"
                + "\"loader\":\"avaritia:halo_cosmic\",\"halo\":{\"texture\":\"#halo\",\"color\":" + halo + ",\"size\":6,\"pulse\":true},"
                + "\"cosmic\":{\"mask\":\"" + UniMats.MOD_ID + ":item/singularity/" + name + "_mask\"}}");
    }

    private void animated(String path, BufferedImage image, ResourceLocation metaSource) {
        png(path, image);
        BaseTextures.readModTextureMeta(metaSource).ifPresent(meta -> files.put(UniMats.id(path + ".png.mcmeta"), meta));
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

    static Optional<BufferedImage> oreOverlay(Material material) {
        return material.getOreOverlay().isPresent()
                ? material.getOreOverlay().flatMap(GeneratedAssets::modOreOverlay)
                : material.getOreStyle().flatMap(BaseTextures::getOreOverlay)
                .map(image -> TextureColorizer.colorizeOre(image, material.getRawColor()));
    }

    static Optional<BufferedImage> oreTexture(Material material, ResourceLocation ground) {
        Optional<BufferedImage> background = BaseTextures.readVanilla(ground);
        Optional<BufferedImage> overlay = oreOverlay(material);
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
        Optional<BufferedImage> ore = BaseTextures.readModTextureFrames(source.texture());
        if (source.ground() == null) {
            return ore.map(TextureColorizer::withoutGrey);
        }
        return ore.flatMap(image -> BaseTextures.readVanilla(source.ground()).map(ground -> TextureColorizer.subtract(image, ground)));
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
        TagPrefix shape = material.getTextureShape(prefix);
        if (shape != prefix) {
            BaseTextures.get(material.getIconSet(), shape)
                    .map(base -> TextureColorizer.colorizeRaw(base, material.getColor()))
                    .ifPresentOrElse(image -> png(path, image), () -> UniMats.LOGGER.warn("No base texture for {} {}", material, prefix));
            return;
        }
        Optional<TextureStyle> style = material.getTextureStyle();
        if (style.isPresent() && prefix.getOreGround().isEmpty()) {
            Optional<BufferedImage> image = styled(material, prefix, style.get());
            if (image.isPresent()) {
                png(path, image.get());
                if (style.get().type() == TextureStyle.Type.GLITCH) {
                    files.put(UniMats.id(path + ".png.mcmeta"), StyledTextures.glitchMeta());
                }
                return;
            }
        }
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

    private Optional<BufferedImage> styled(Material material, TagPrefix prefix, TextureStyle style) {
        Optional<BufferedImage> base = BaseTextures.get(material.getIconSet(), prefix);
        if (base.isEmpty()) {
            return Optional.empty();
        }
        if (style.type() == TextureStyle.Type.GLITCH) {
            return Optional.of(StyledTextures.glitch(base.get(), prefix.getId().getPath().hashCode()));
        }
        Optional<BufferedImage> palette = material.getPaletteTexture().flatMap(BaseTextures::readModTextureFrames);
        if (palette.isEmpty()) {
            return Optional.empty();
        }
        if (style.type() == TextureStyle.Type.PATTERNED) {
            return Optional.ofNullable(style.pattern())
                    .flatMap(BaseTextures::readModTextureFrames)
                    .map(pattern -> StyledTextures.patterned(base.get(), pattern, palette.get()));
        }
        if (style.type() == TextureStyle.Type.CRYSTAL) {
            return Optional.of(StyledTextures.crystal(base.get(), palette.get(), prefix == TagPrefix.WIRE || prefix == TagPrefix.BARE_WIRE));
        }
        return Optional.of(StyledTextures.framed(base.get(), palette.get(), style.type()));
    }
}
