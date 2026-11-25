package io.github.twister716.unimats;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.material.MaterialGroups;
import io.github.twister716.unimats.api.material.Materials;
import io.github.twister716.unimats.config.UniMatsConfig;
import io.github.twister716.unimats.config.UniMatsWorldgenConfig;
import io.github.twister716.unimats.detection.MaterialDetector;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UniMats {
    public static final String MOD_ID = "unimats";
    public static final String VERSION = /*$ mod_version*/ "0.1.0";
    public static final Logger LOGGER = LoggerFactory.getLogger("Universal Materials");

    private UniMats() {
    }

    public static void init() {
        LOGGER.info("Universal Materials {} is loading", VERSION);

        UniMatsConfig.load();
        MaterialFlags.init();
        MaterialGroups.init();
        Materials.init();
        UniMatsWorldgenConfig.load();

        LOGGER.info("Prefix registration mode: {}", UniMatsConfig.get().getPrefixRegistration());
        if (UniMatsConfig.get().isDebugRegisterAll()) {
            LOGGER.warn("Debug mode: registering every material and prefix regardless of installed mods");
        }
        LOGGER.info("Defined {} materials", Material.all().size());

        MaterialDetector.detect();
    }

    public static ResourceLocation id(String path) {
        return id(MOD_ID, path);
    }

    public static ResourceLocation parse(String id) {
        return id.contains(":") ? parseFull(id) : id(id);
    }

    private static ResourceLocation parseFull(String id) {
        //? if <1.21 {
        /*return new ResourceLocation(id);
        *///?} else
        return ResourceLocation.parse(id);
    }

    public static ResourceLocation id(String namespace, String path) {
        //? if <1.21 {
        /*return new ResourceLocation(namespace, path);
        *///?} else
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
