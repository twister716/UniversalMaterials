package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;

public final class MaterialGroups {
    public static final MaterialGroup VANILLA = MaterialGroup.create(UniMats.id("vanilla")).withGradient(0xFFFFFF, 0x87CEEB);
    public static final MaterialGroup GENERAL = MaterialGroup.create(UniMats.id("general")).withGradient(0xFFFFFF, 0xFFD84A);
    public static final MaterialGroup MEKANISM = MaterialGroup.ofMod("mekanism")
            .withIcon("mekanism:basic_control_circuit")
            .withTextColor(0x3CB43C, 0x145018)
            .withGradient(0xFFFFFF, 0x4CC24C);

    private MaterialGroups() {
    }

    public static void init() {
    }
}
