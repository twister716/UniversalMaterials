package io.github.twister716.unimats.client.resource;

import io.github.twister716.unimats.UniMats;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class GeneratedPack {
    private static final PackLocationInfo LOCATION = new PackLocationInfo(
            UniMats.MOD_ID + "_generated",
            Component.literal("Universal Materials"),
            PackSource.BUILT_IN,
            Optional.empty()
    );

    private GeneratedPack() {
    }

    @Nullable
    public static Pack create() {
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo location) {
                return new GeneratedPackResources(location);
            }

            @Override
            public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return openPrimary(location);
            }
        };
        return Pack.readMetaAndCreate(LOCATION, supplier, PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.BOTTOM, false));
    }
}
