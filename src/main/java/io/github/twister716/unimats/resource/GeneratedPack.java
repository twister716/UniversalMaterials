package io.github.twister716.unimats.resource;

import io.github.twister716.unimats.UniMats;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class GeneratedPack {
    private GeneratedPack() {
    }

    @Nullable
    public static Pack create(PackType type, Supplier<Map<ResourceLocation, byte[]>> generator) {
        return create(type, generator, type == PackType.CLIENT_RESOURCES ? "_resources" : "_data", Pack.Position.BOTTOM);
    }

    /**
     * Creates a generated pack. A pack at the top overrides data from every mod.
     */
    @Nullable
    public static Pack create(PackType type, Supplier<Map<ResourceLocation, byte[]>> generator, String suffix, Pack.Position position) {
        Component title = Component.literal("Universal Materials");
        return create(UniMats.MOD_ID + suffix, type, generator, title, title, null, new PackSelectionConfig(true, position, false));
    }

    /**
     * Creates a generated pack that players can turn on in the pack screen. It starts turned off.
     */
    @Nullable
    public static Pack createOptional(PackType type, Supplier<Map<ResourceLocation, byte[]>> generator, String id,
                                      Component title, Component description, Supplier<byte[]> icon) {
        return create(id, type, generator, title, description, icon, new PackSelectionConfig(false, Pack.Position.TOP, false));
    }

    @Nullable
    private static Pack create(String id, PackType type, Supplier<Map<ResourceLocation, byte[]>> generator,
                               Component title, Component description, @Nullable Supplier<byte[]> icon, PackSelectionConfig selection) {
        PackLocationInfo location = new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.empty());

        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo info) {
                return new GeneratedPackResources(info, type, generator, description, icon);
            }

            @Override
            public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                return openPrimary(info);
            }
        };
        return Pack.readMetaAndCreate(location, supplier, type, selection);
    }
}
