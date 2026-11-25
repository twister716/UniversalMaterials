package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;

public final class MaterialFlags {
    public static final MaterialFlag HAS_DESCRIPTION = MaterialFlag.create(UniMats.id("has_description"));
    public static final MaterialFlag PORTAL_FRAME = MaterialFlag.create(UniMats.id("portal_frame"));

    private MaterialFlags() {
    }

    public static void init() {
    }
}
