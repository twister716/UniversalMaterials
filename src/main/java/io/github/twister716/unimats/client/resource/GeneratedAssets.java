package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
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
        UniMats.LOGGER.info("Generated {} client resources", assets.files.size());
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

    private static Optional<BufferedImage> oreTexture(Material material, ResourceLocation ground) {
        Optional<BufferedImage> background = BaseTextures.readVanilla(ground);
        Optional<BufferedImage> overlay = material.getOreStyle().flatMap(BaseTextures::getOreOverlay);
        if (background.isEmpty() || overlay.isEmpty()) {
            return Optional.empty();
        }
        BufferedImage result = background.get();
        Graphics2D graphics = result.createGraphics();
        graphics.drawImage(TextureColorizer.colorizeOre(overlay.get(), material.getRawColor()), 0, 0, result.getWidth(), result.getHeight(), null);
        graphics.dispose();
        return Optional.of(result);
    }

    private void json(String path, String content) {
        files.put(UniMats.id(path + ".json"), content.getBytes(StandardCharsets.UTF_8));
    }

    private void texture(String path, Material material, TagPrefix prefix) {
        Optional<BufferedImage> image = prefix.getOreGround().isPresent()
                ? oreTexture(material, prefix.getOreGround().get())
                : BaseTextures.get(material.getIconSet(), prefix).map(base -> colorize(base, material, prefix));
        if (image.isEmpty()) {
            UniMats.LOGGER.warn("No base texture for {} {}", material, prefix);
            return;
        }

        BufferedImage colored = image.get();
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(colored, "png", output);
            files.put(UniMats.id(path + ".png"), output.toByteArray());
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write texture {}", path, e);
        }
    }
}
