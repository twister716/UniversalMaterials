package io.github.twister716.unimats;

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
    }

    public static ResourceLocation id(String path) {
        //? if <1.21 {
        /*return new ResourceLocation(MOD_ID, path);
        *///?} else
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
