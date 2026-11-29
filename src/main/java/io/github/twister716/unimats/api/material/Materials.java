package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.api.tag.TagPrefix;

public final class Materials {
    public static final Material IRON = metal("iron", 0xD8D8D8)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:iron_ingot")
            .existingItem(TagPrefix.NUGGET, "minecraft:iron_nugget")
            .existingItem(TagPrefix.BLOCK, "minecraft:iron_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_ferro_wire")
            .byproducts("nickel", "tin")
            .build();
    public static final Material GOLD = metal("gold", 0xFFE650)
            .group(MaterialGroups.VANILLA)
            .iconSet(IconSet.SHINY)
            .existingItem(TagPrefix.INGOT, "minecraft:gold_ingot")
            .existingItem(TagPrefix.NUGGET, "minecraft:gold_nugget")
            .existingItem(TagPrefix.BLOCK, "minecraft:gold_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_gold_wire")
            .byproducts("copper", "silver")
            .build();
    public static final Material COPPER = metal("copper", 0xE0784A)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:copper_ingot")
            .existingItem(TagPrefix.BLOCK, "minecraft:copper_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_copper_wire")
            .byproducts("gold", "iron")
            .build();
    public static final Material REDSTONE = metal("redstone", 0xC81E1E)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.DUST, "minecraft:redstone")
            .existingItem(TagPrefix.BLOCK, "minecraft:redstone_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_heavy_wire")
            .build();
    public static final Material GLOWSTONE = Material.builder("glowstone")
            .color(0xFFD35A)
            .iconSet(IconSet.METALLIC)
            .group(MaterialGroups.VANILLA)
            .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                    TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
            .existingItem(TagPrefix.DUST, "minecraft:glowstone_dust")
            .displayItem("minecraft:glowstone")
            .flags(MaterialFlags.HAS_DESCRIPTION)
            .build();
    public static final Material DIAMOND = gem("diamond", 0x5DECF5)
            .existingItem(TagPrefix.GEM, "minecraft:diamond")
            .existingItem(TagPrefix.BLOCK, "minecraft:diamond_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_crystalline_wire")
            .build();
    public static final Material EMERALD = gem("emerald", 0x17DD62)
            .existingItem(TagPrefix.GEM, "minecraft:emerald")
            .existingItem(TagPrefix.BLOCK, "minecraft:emerald_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_emerald_wire")
            .build();
    public static final Material LAPIS = gem("lapis", 0x2F5FC9)
            .existingItem(TagPrefix.GEM, "minecraft:lapis_lazuli")
            .existingItem(TagPrefix.BLOCK, "minecraft:lapis_block")
            .build();
    public static final Material QUARTZ = gem("quartz", 0xE8E0D4)
            .existingItem(TagPrefix.GEM, "minecraft:quartz")
            .build();
    public static final Material AMETHYST = gem("amethyst", 0xA77FD7)
            .existingItem(TagPrefix.GEM, "minecraft:amethyst_shard")
            .displayItem("minecraft:amethyst_block")
            .build();
    public static final Material ECHO = gem("echo", 0x0A5060)
            .existingItem(TagPrefix.GEM, "minecraft:echo_shard")
            .build();
    public static final Material NETHERITE = metal("netherite", 0x4A3F40)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:netherite_ingot")
            .existingItem(TagPrefix.BLOCK, "minecraft:netherite_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_netherite_wire")
            .build();

    public static final Material TIN = metal("tin", 0xC8D2DC)
            .ore("ore_2")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(9, 8, -16, 96)
            .rawColor(0xD0E0DC)
            .byproducts("iron", "zinc")
            .build();
    public static final Material NICKEL = metal("nickel", 0xC8C8A0)
            .ore("ore_1")
            .oreGeneration(8, 5, -48, 48)
            .byproducts("iron", "platinum")
            .build();
    public static final Material LEAD = metal("lead", 0x6E6E8C)
            .ore("ore_5")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(8, 6, -48, 48)
            .byproducts("silver")
            .build();
    public static final Material SILVER = metal("silver", 0xDCE6F0)
            .ore("ore_4")
            .oreGeneration(8, 4, -64, 32)
            .rawColor(0xE4E6EC)
            .iconSet(IconSet.SHINY)
            .byproducts("lead")
            .build();
    public static final Material ALUMINUM = metal("aluminum", 0xB4C8DC)
            .ore("ore_5")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(9, 7, 0, 96)
            .rawColor(0xD0A890)
            .byproducts("titanium")
            .build();
    public static final Material ZINC = metal("zinc", 0xB4B4A0)
            .ore("ore_1")
            .oreGeneration(8, 6, -16, 80)
            .rawColor(0xC8B890)
            .byproducts("tin")
            .build();
    public static final Material PLATINUM = metal("platinum", 0xE6F0FF)
            .ore("ore_6")
            .oreGeneration(6, 2, -64, 0)
            .rawColor(0xA0D0E0)
            .iconSet(IconSet.SHINY)
            .byproducts("nickel")
            .build();
    public static final Material URANIUM = metal("uranium", 0x5A8C3C)
            .ore("ore_3")
            .oreGeneration(6, 3, -64, 16)
            .iconSet(IconSet.DULL)
            .byproducts("lead")
            .build();
    public static final Material OSMIUM = metal("osmium", 0x8CA0C8)
            .ore("ore_4")
            .oreGeneration(8, 6, -32, 64)
            .rawColor(0x98A8C8)
            .byproducts("iron")
            .build();
    public static final Material TUNGSTEN = metal("tungsten", 0x50505A)
            .ore("ore_6")
            .oreGeneration(6, 2, -64, -16)
            .rawColor(0x707888)
            .iconSet(IconSet.DULL)
            .byproducts("iron")
            .build();
    public static final Material TITANIUM = metal("titanium", 0xC8B4DC)
            .ore("ore_2")
            .oreGeneration(6, 3, -64, 16)
            .byproducts("iron", "aluminum")
            .build();
    public static final Material LITHIUM = metal("lithium", 0xE6E6D2)
            .ore("ore_1")
            .oreGeneration(7, 4, -32, 48)
            .rawColor(0xD8B0D0)
            .iconSet(IconSet.DULL)
            .byproducts("aluminum")
            .alias(TagPrefix.INGOT, "industrial_core:lithium")
            .build();
    public static final Material IRIDIUM = metal("iridium", 0xFFFFFF)
            .ore("ore_5")
            .oreGeneration(6, 2, -64, 0)
            .rawColor(0xF2F2F2)
            .iconSet(IconSet.SHINY)
            .byproducts("platinum")
            .build();
    public static final Material THORIUM = metal("thorium", 0x5A4434)
            .ore("ore_2")
            .oreGeneration(6, 2, -64, 0)
            .rawColor(0x5E4838)
            .iconSet(IconSet.DULL)
            .byproducts("uranium")
            .build();

    public static final Material BRONZE = metal("bronze", 0xCD7F32).build();
    public static final Material STEEL = metal("steel", 0x787882).build();
    public static final Material INVAR = metal("invar", 0xA0A88C).build();
    public static final Material ELECTRUM = metal("electrum", 0xF0DC64).iconSet(IconSet.SHINY).build();
    public static final Material CONSTANTAN = metal("constantan", 0xC8966E).build();
    public static final Material BRASS = metal("brass", 0xDCB450).build();
    public static final Material SIGNALUM = metal("signalum", 0xFF6E14)
            .iconSet(IconSet.SHINY)
            .flags(MaterialFlags.REDSTONE_SOURCE, MaterialFlags.NETHERITE_SOUND)
            .build();
    public static final Material LUMIUM = metal("lumium", 0xF0F096)
            .iconSet(IconSet.SHINY)
            .flags(MaterialFlags.LIGHT_SOURCE, MaterialFlags.NETHERITE_SOUND)
            .build();
    public static final Material ENDERIUM = metal("enderium", 0x14646E)
            .iconSet(IconSet.SHINY)
            .flags(MaterialFlags.NETHERITE_SOUND)
            .build();

    public static final Material REFINED_OBSIDIAN = metal("refined_obsidian", 0x5A3C78)
            .group(MaterialGroups.MEKANISM)
            .existingItem(TagPrefix.INGOT, "mekanism:ingot_refined_obsidian")
            .existingItem(TagPrefix.NUGGET, "mekanism:nugget_refined_obsidian")
            .existingItem(TagPrefix.DUST, "mekanism:dust_refined_obsidian")
            .existingItem(TagPrefix.BLOCK, "mekanism:block_refined_obsidian")
            .build();
    public static final Material REFINED_GLOWSTONE = metal("refined_glowstone", 0xFFDC50)
            .group(MaterialGroups.MEKANISM)
            .iconSet(IconSet.SHINY)
            .existingItem(TagPrefix.INGOT, "mekanism:ingot_refined_glowstone")
            .existingItem(TagPrefix.NUGGET, "mekanism:nugget_refined_glowstone")
            .existingItem(TagPrefix.BLOCK, "mekanism:block_refined_glowstone")
            .build();

    public static final Material LITHERITE = envirocore("litherite", 0x00723D).build();
    public static final Material ERODIUM = envirocore("erodium", 0x53497D).build();
    public static final Material KYRONITE = envirocore("kyronite", 0x45163F).build();
    public static final Material PLADIUM = envirocore("pladium", 0x131C33).build();
    public static final Material IONITE = envirocore("ionite", 0x6FD1FB).build();
    public static final Material AETHIUM = envirocore("aethium", 0x272727).build();
    public static final Material NANORITE = envirocore("nanorite", 0x3D1C4E).flags(MaterialFlags.GLINT).build();
    public static final Material XEROTHIUM = envirocore("xerothium", 0xB5E8FE).flags(MaterialFlags.GLINT).build();

    public static final Material VOLTEX = voltex("voltex", 0x237872)
            .existingItem(TagPrefix.PLATE, "industrial_core:voltex_plate")
            .build();
    public static final Material HARDENED_STEEL = voltex("hardened_steel", 0xC2D6C6)
            .existingItem(TagPrefix.ROD, "industrial_core:hardened_steel_rod")
            .build();
    public static final Material CRYSTAL = voltex("crystal", 0x8D64A4)
            .existingItem(TagPrefix.PLATE, "industrial_core:crystal_plate")
            .build();
    public static final Material CARBON_COMPOSITE = voltex("carbon_composite", 0x31302E).build();

    private Materials() {
    }

    public static void init() {
    }

    private static Material.Builder gem(String name, int color) {
        return Material.builder(name)
                .color(color)
                .iconSet(IconSet.METALLIC)
                .group(MaterialGroups.VANILLA)
                .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
                .flags(MaterialFlags.HAS_DESCRIPTION);
    }

    private static Material.Builder envirocore(String name, int color) {
        return Material.builder(name)
                .color(color)
                .group(MaterialGroups.ENVIRONMENTAL)
                .prefixes(TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
                .existingItem(TagPrefix.GEM, "envirocore:" + name + "_crystal")
                .existingItem(TagPrefix.DUST, "envirocore:" + name + "_powder")
                .existingItem(TagPrefix.BLOCK, "envirocore:" + name)
                .paletteTexture("envirocore:item/powder/" + name);
    }

    private static Material.Builder voltex(String name, int color) {
        return Material.builder(name)
                .color(color)
                .group(MaterialGroups.VOLTEX)
                .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.BLOCK)
                .existingItem(TagPrefix.INGOT, "industrial_core:" + name + "_ingot")
                .paletteTexture("industrial_core:item/" + name + "_ingot");
    }

    private static Material.Builder metal(String name, int color) {
        return Material.builder(name)
                .color(color)
                .iconSet(IconSet.METALLIC)
                .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.BLOCK)
                .flags(MaterialFlags.HAS_DESCRIPTION);
    }
}
