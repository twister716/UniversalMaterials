package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.texture.BaseTextures;
import io.github.twister716.unimats.client.texture.TextureColorizer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class RestyledTextures {
    private final Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();

    private RestyledTextures() {
    }

    public static Map<ResourceLocation, byte[]> generate() {
        RestyledTextures textures = new RestyledTextures();
        for (Material material : Material.all()) {
            for (TagPrefix prefix : material.getRestyledPrefixes()) {
                material.getExistingItem(prefix)
                        .filter(BuiltInRegistries.ITEM::containsKey)
                        .ifPresent(item -> textures.restyle(material, prefix, item));
            }
        }
        UniMats.LOGGER.debug("Restyled {} textures of other mods", textures.files.size());
        return textures.files;
    }

    private void restyle(Material material, TagPrefix prefix, ResourceLocation item) {
        Optional<ResourceLocation> texture = BaseTextures.readModItemTexture(item);
        Optional<BufferedImage> base = BaseTextures.get(material.getIconSet(), prefix);
        Optional<BufferedImage> original = texture.flatMap(BaseTextures::readModTextureFrames);
        if (texture.isEmpty() || base.isEmpty() || original.isEmpty()) {
            UniMats.LOGGER.warn("Could not restyle {}", item);
            return;
        }
        ResourceLocation path = UniMats.id(texture.get().getNamespace(), "textures/" + texture.get().getPath());
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(TextureColorizer.colorizePalette(base.get(), original.get(), false), "png", output);
            files.put(path.withSuffix(".png"), output.toByteArray());
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to restyle {}", item, e);
            return;
        }
        BaseTextures.readModTextureMeta(texture.get()).ifPresent(meta -> files.put(path.withSuffix(".png.mcmeta"), meta));
    }
}
