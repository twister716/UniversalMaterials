package io.github.twister716.unimats.client.texture;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.api.material.IconSet;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

public final class BaseTextures {
    private static final Map<TagPrefix, ResourceLocation> PLACEHOLDERS = Map.of(
            TagPrefix.INGOT, UniMats.id("minecraft", "textures/item/iron_ingot.png"),
            TagPrefix.NUGGET, UniMats.id("minecraft", "textures/item/iron_nugget.png"),
            TagPrefix.DUST, UniMats.id("minecraft", "textures/item/redstone.png"),
            TagPrefix.BLOCK, UniMats.id("minecraft", "textures/block/iron_block.png")
    );

    private BaseTextures() {
    }

    public static Optional<BufferedImage> get(IconSet iconSet, TagPrefix prefix) {
        ResourceLocation location = PLACEHOLDERS.get(prefix);
        if (location == null) {
            return Optional.empty();
        }

        IoSupplier<InputStream> supplier = Minecraft.getInstance().getVanillaPackResources()
                .getResource(PackType.CLIENT_RESOURCES, location);
        if (supplier == null) {
            return Optional.empty();
        }

        try (InputStream stream = supplier.get()) {
            return Optional.ofNullable(ImageIO.read(stream));
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to read base texture {}", location, e);
            return Optional.empty();
        }
    }
}
