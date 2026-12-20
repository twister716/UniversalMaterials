package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.texture.BaseTextures;
import io.github.twister716.unimats.client.texture.TextureColorizer;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class RestyledTextures {
    private static final String NEO_VITAE = "neovitae";
    private static final List<String> NEO_VITAE_STAGES = List.of("fragment", "gravel");
    private static final ResourceLocation EMPTY_TEXTURE = UniMats.id("textures/item/empty.png");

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
        if (Platform.INSTANCE.isModLoaded(NEO_VITAE)) {
            Material.all().forEach(textures::neoVitaeStages);
        }
        UniMats.LOGGER.debug("Restyled {} textures of other mods", textures.files.size());
        return textures.files;
    }

    private void neoVitaeStages(Material material) {
        for (String stage : NEO_VITAE_STAGES) {
            String name = material.getName() + "_" + stage;
            if (!BuiltInRegistries.ITEM.containsKey(UniMats.id(NEO_VITAE, name)) || BaseTextures.modTextureExists(NEO_VITAE, "item/" + name)) {
                continue;
            }
            Optional<BufferedImage> base = BaseTextures.readModTexture(NEO_VITAE, "item/base_" + stage);
            if (base.isEmpty()) {
                continue;
            }
            if (!files.containsKey(EMPTY_TEXTURE)) {
                png(EMPTY_TEXTURE, new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB));
            }
            String texture = "item/" + NEO_VITAE + "/" + name;
            png(UniMats.id("textures/" + texture + ".png"), TextureColorizer.colorizeRaw(base.get(), material.getRawColor()));
            String model = "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"" + UniMats.MOD_ID + ":item/empty\",\"layer1\":\""
                    + UniMats.MOD_ID + ":" + texture + "\"}}";
            files.put(UniMats.id(NEO_VITAE, "models/item/" + name + ".json"), model.getBytes(StandardCharsets.UTF_8));
        }
    }

    private void png(ResourceLocation path, BufferedImage image) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            files.put(path, output.toByteArray());
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write texture {}", path, e);
        }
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
