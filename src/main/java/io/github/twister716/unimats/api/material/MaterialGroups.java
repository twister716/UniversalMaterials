package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;

public final class MaterialGroups {
    public static final MaterialGroup VANILLA = MaterialGroup.create(UniMats.id("vanilla"))
            .withIcon("minecraft:iron_ingot")
            .withGradient(0xFFFFFF, 0x87CEEB);
    public static final MaterialGroup GENERAL = MaterialGroup.create(UniMats.id("general"))
            .withIcon("unimats:tin_ingot")
            .withGradient(0xFFFFFF, 0xFFD84A);
    public static final MaterialGroup INTEGRATION = MaterialGroup.create(UniMats.id("integration"))
            .withGradient(0xFFFFFF, 0xE85050);
    public static final MaterialGroup EXCESSIVE_UTILITIES = MaterialGroup.ofMod("excessive_utilities")
            .withIcon("excessive_utilities:angel_block")
            .withTextColor(0x000000)
            .withGradient(0xFFE680, 0x000000);
    public static final MaterialGroup MEKANISM = MaterialGroup.ofMod("mekanism")
            .withIcon("mekanism:basic_control_circuit")
            .withTextColor(0x3CB43C, 0x145018)
            .withGradient(0xFFFFFF, 0x4CC24C);
    public static final MaterialGroup VOLTEX = MaterialGroup.ofMod("industrial_core")
            .withIcon("industrial_core:heart_of_voltex")
            .withTextColor(0x1EB4A0, 0x0A3A34)
            .withGradient(0xFFFFFF, 0x237872);
    public static final MaterialGroup ENDER_IO = MaterialGroup.ofMod("enderio")
            .withIcon("enderio:vibrant_alloy_ingot")
            .withTextColor(0x149C8C, 0x063832)
            .withGradient(0xFFFFFF, 0x2BB5A5);
    public static final MaterialGroup ENDER_IO_EVOLUTION = MaterialGroup.ofMod("enderio_evolution")
            .withIcon("enderio_evolution:stellar_alloy_ingot")
            .withTextColor(0xE0E277, 0x6A5208)
            .withGradient(0xFFFFFF, 0xE6B422);
    public static final MaterialGroup ENVIRONMENTAL = MaterialGroup.ofMod("envirocore")
            .withIcon("envirocore:xerothium_interconnect")
            .withTextColor(0x24802C, 0x0A2E10)
            .withGradient(0xFFFFFF, 0x5AD2F0);
    public static final MaterialGroup SILENT_GEAR = MaterialGroup.ofMod("silentgear")
            .withIcon("silentgear:pickaxe_blueprint")
            .withTextColor(0x1E3CA0, 0x0A1440)
            .withGradient(0xFFFFFF, 0x3C6CF0);
    public static final MaterialGroup LTX_INDUSTRIES = MaterialGroup.ofMod("ltxi")
            .withIcon("ltxi:grenade_launcher")
            .withTextColor(0x8CD63A, 0x2A4410)
            .withGradient(0xFFFFFF, 0x9DF143);
    public static final MaterialGroup ACTUALLY_ADDITIONS = MaterialGroup.ofMod("actuallyadditions")
            .withIcon("actuallyadditions:atomic_reconstructor")
            .withTextColor(0xB41E1E, 0x400A0A)
            .withGradient(0xFFFFFF, 0xD23C3C);
    public static final MaterialGroup AE2 = MaterialGroup.ofMod("ae2")
            .withIcon("ae2:controller")
            .withTextColor(0x8C5AD2, 0x2A1840)
            .withGradient(0xFFFFFF, 0x9A6AE0);
    public static final MaterialGroup AVARITIA = MaterialGroup.ofMod("avaritia")
            .withIcon("unimats:avaritia_icon")
            .withGradient(0xFFFFFF, 0x1A3A4C)
            .withCosmicBanner()
            .withRainbowText();
    public static final MaterialGroup NUCLEARCRAFT = MaterialGroup.ofMod("nuclearcraftneohaul")
            .withIcon("nuclearcraftneohaul:geiger_counter")
            .withTextColor(0x5AC83C, 0x1A3A12)
            .withGradient(0xFFFFFF, 0x6CD24A);
    public static final MaterialGroup ORITECH = MaterialGroup.ofMod("oritech")
            .withIcon("oritech:pulverizer_block")
            .withTextColor(0xD2780A, 0x4A2A04)
            .withGradient(0xFFFFFF, 0xE8962E);
    public static final MaterialGroup KENERGY_ENGINEERING = MaterialGroup.ofMod("kenergyengineering")
            .withIcon("kenergyengineering:machine_pulverizer")
            .withTextColor(0x3C78B4, 0x0E2640)
            .withGradient(0xFFFFFF, 0x5E92C1);
    public static final MaterialGroup NEO_VITAE = MaterialGroup.ofMod("neovitae")
            .withIcon("neovitae:ingot_hellforged")
            .withTextColor(0xB41E28, 0x40080C)
            .withGradient(0xFFFFFF, 0xA01818);
    public static final MaterialGroup THAUMATURGE = MaterialGroup.ofMod("thaumaturge")
            .withIcon("thaumaturge:ingot_thaumium")
            .withTextColor(0x7A4CC8, 0x241440)
            .withGradient(0xFFFFFF, 0x6A48B0);
    public static final MaterialGroup QMD = MaterialGroup.ofMod("qmd")
            .withIcon("qmd:accelerator_ion_source_basic")
            .withTextColor(0x3C8CDC, 0x0E2A46)
            .withGradient(0xFFFFFF, 0x4A9AE8);

    private MaterialGroups() {
    }

    public static void init() {
    }
}
