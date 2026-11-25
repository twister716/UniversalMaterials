package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.texture.BaseTextures;
import io.github.twister716.unimats.client.texture.TextureColorizer;
import io.github.twister716.unimats.content.UniMatsContent;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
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

        if (prefix.isBlock()) {
            String texture = UniMats.MOD_ID + ":block/material/" + name;
            json("blockstates/" + name, "{\"variants\":{\"\":{\"model\":\"" + UniMats.MOD_ID + ":block/" + name + "\"}}}");
            json("models/block/" + name, "{\"parent\":\"minecraft:block/cube_all\",\"textures\":{\"all\":\"" + texture + "\"}}");
            json("models/item/" + name, "{\"parent\":\"" + UniMats.MOD_ID + ":block/" + name + "\"}");
            texture("textures/block/material/" + name, material, prefix);
            return;
        }

        Optional<ResourceLocation> external = material.getExternalModel(prefix);
        if (external.isPresent()) {
            json("models/item/" + name, "{\"parent\":\"" + external.get() + "\"}");
            return;
        }

        String texture = UniMats.MOD_ID + ":item/material/" + name;
        json("models/item/" + name, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + texture + "\"}}");
        texture("textures/item/material/" + name, material, prefix);
    }

    private void json(String path, String content) {
        files.put(UniMats.id(path + ".json"), content.getBytes(StandardCharsets.UTF_8));
    }

    private void texture(String path, Material material, TagPrefix prefix) {
        Optional<BufferedImage> base = BaseTextures.get(material.getIconSet(), prefix);
        if (base.isEmpty()) {
            UniMats.LOGGER.warn("No base texture for {} {}", material, prefix);
            return;
        }

        BufferedImage colored = TextureColorizer.colorize(base.get(), material.getColor());
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(colored, "png", output);
            files.put(UniMats.id(path + ".png"), output.toByteArray());
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write texture {}", path, e);
        }
    }
}
