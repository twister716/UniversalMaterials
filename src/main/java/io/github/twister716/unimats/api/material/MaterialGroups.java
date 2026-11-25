package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;

public final class MaterialGroups {
    public static final MaterialGroup VANILLA = MaterialGroup.create(UniMats.id("vanilla"));
    public static final MaterialGroup GENERAL = MaterialGroup.create(UniMats.id("general"));
    public static final MaterialGroup MEKANISM = MaterialGroup.ofMod("mekanism");

    private MaterialGroups() {
    }

    public static void init() {
    }
}
