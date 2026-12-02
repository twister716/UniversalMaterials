package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.world.item.DyeColor;

public final class Materials {
    public static final Material IRON = metal("iron", 0xD8D8D8)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:iron_ingot")
            .existingItem(TagPrefix.NUGGET, "minecraft:iron_nugget")
            .existingItem(TagPrefix.BLOCK, "minecraft:iron_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_ferro_wire")
            .byproducts("nickel", "tin")
            .grindingBall(1.2F, 1.2F, 50000, 0.85F)
            .alias(TagPrefix.DUST, "actuallyadditions:dust_iron")
            .build();
    public static final Material GOLD = metal("gold", 0xFFE650)
            .group(MaterialGroups.VANILLA)
            .iconSet(IconSet.SHINY)
            .existingItem(TagPrefix.INGOT, "minecraft:gold_ingot")
            .existingItem(TagPrefix.NUGGET, "minecraft:gold_nugget")
            .existingItem(TagPrefix.BLOCK, "minecraft:gold_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_gold_wire")
            .byproducts("copper", "silver")
            .grindingBall(1.5F, 1.0F, 20000, 0.8F)
            .alias(TagPrefix.DUST, "actuallyadditions:dust_gold")
            .build();
    public static final Material COPPER = metal("copper", 0xE0784A)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:copper_ingot")
            .existingItem(TagPrefix.BLOCK, "minecraft:copper_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_copper_wire")
            .byproducts("gold", "iron")
            .grindingBall(1.25F, 1.05F, 30000, 0.7F)
            .lensColor(DyeColor.ORANGE)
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
            .alias(TagPrefix.DUST, "actuallyadditions:dust_diamond")
            .build();
    public static final Material EMERALD = gem("emerald", 0x17DD62)
            .existingItem(TagPrefix.GEM, "minecraft:emerald")
            .existingItem(TagPrefix.BLOCK, "minecraft:emerald_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_emerald_wire")
            .alias(TagPrefix.DUST, "actuallyadditions:dust_emerald")
            .build();
    public static final Material LAPIS = gem("lapis", 0x2F5FC9)
            .existingItem(TagPrefix.GEM, "minecraft:lapis_lazuli")
            .existingItem(TagPrefix.BLOCK, "minecraft:lapis_block")
            .alias(TagPrefix.DUST, "actuallyadditions:dust_lapis")
            .build();
    public static final Material QUARTZ = gem("quartz", 0xE8E0D4)
            .existingItem(TagPrefix.GEM, "minecraft:quartz")
            .alias(TagPrefix.DUST, "actuallyadditions:dust_quartz")
            .build();
    public static final Material AMETHYST = gem("amethyst", 0xA77FD7)
            .existingItem(TagPrefix.GEM, "minecraft:amethyst_shard")
            .displayItem("minecraft:amethyst_block")
            .build();
    public static final Material ECHO = gem("echo", 0x0A5060)
            .existingItem(TagPrefix.GEM, "minecraft:echo_shard")
            .build();
    public static final Material ENDER_PEARL = gem("ender_pearl", 0x258474)
            .existingItem(TagPrefix.GEM, "minecraft:ender_pearl")
            .alias(TagPrefix.DUST, "enderio:powdered_ender_pearl")
            .paletteTexture("minecraft:item/ender_pearl")
            .infusion("diamond", 0x147A68)
            .noSingularity()
            .build();
    public static final Material COAL = Material.builder("coal")
            .color(0x2E2E2E)
            .iconSet(IconSet.METALLIC)
            .group(MaterialGroups.VANILLA)
            .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST)
            .existingItem(TagPrefix.GEM, "minecraft:coal")
            .paletteTexture("minecraft:item/coal")
            .flags(MaterialFlags.HAS_DESCRIPTION)
            .alias(TagPrefix.DUST, "actuallyadditions:dust_coal")
            .build();
    public static final Material OBSIDIAN = Material.builder("obsidian")
            .color(0x2A1D3C)
            .iconSet(IconSet.METALLIC)
            .group(MaterialGroups.VANILLA)
            .prefixes(TagPrefix.DUST)
            .existingItem(TagPrefix.BLOCK, "minecraft:obsidian")
            .build();
    public static final Material BLUE_ICE = Material.builder("blue_ice")
            .color(0x74A8FD)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.BLOCK, "minecraft:blue_ice")
            .build();
    public static final Material CHARCOAL = Material.builder("charcoal")
            .color(0x3A3226)
            .iconSet(IconSet.METALLIC)
            .group(MaterialGroups.VANILLA)
            .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST)
            .existingItem(TagPrefix.GEM, "minecraft:charcoal")
            .paletteTexture("minecraft:item/charcoal")
            .flags(MaterialFlags.HAS_DESCRIPTION)
            .noSingularity()
            .build();
    public static final Material NETHERITE = metal("netherite", 0x4A3F40)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:netherite_ingot")
            .existingItem(TagPrefix.BLOCK, "minecraft:netherite_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_netherite_wire")
            .grindingBall(2.1F, 2.15F, 170000, 2.0F)
            .build();

    public static final Material TIN = metal("tin", 0xC8D2DC)
            .ore("ore_2")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(9, 8, -16, 96)
            .rawColor(0xD0E0DC)
            .byproducts("iron", "zinc")
            .grindingBall(1.1F, 1.0F, 20000, 0.5F)
            .lensColor(DyeColor.CYAN)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:tin_ore_pebbles")
            .build();
    public static final Material NICKEL = metal("nickel", 0xC8C8A0)
            .ore("ore_1")
            .oreGeneration(8, 5, -48, 48)
            .byproducts("iron", "platinum")
            .grindingBall(1.15F, 1.35F, 60000, 0.85F)
            .lensColor(DyeColor.LIME)
            .infusion("gold", 0xC4D088)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:nickel_ore_pebbles")
            .build();
    public static final Material LEAD = metal("lead", 0x6E6E8C)
            .ore("ore_5")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(8, 6, -48, 48)
            .byproducts("silver")
            .grindingBall(1.1F, 1.1F, 35000, 0.55F)
            .lensColor(DyeColor.PURPLE)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:lead_ore_pebbles")
            .build();
    public static final Material SILVER = metal("silver", 0xDCE6F0)
            .ore("ore_4")
            .oreGeneration(8, 4, -64, 32)
            .rawColor(0xE4E6EC)
            .iconSet(IconSet.SHINY)
            .byproducts("lead")
            .grindingBall(1.4F, 1.1F, 25000, 0.8F)
            .lensColor(DyeColor.LIGHT_GRAY)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:silver_ore_pebbles")
            .build();
    public static final Material ALUMINUM = metal("aluminum", 0xB4C8DC)
            .ore("ore_5")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(9, 7, 0, 96)
            .rawColor(0xD0A890)
            .byproducts("titanium")
            .grindingBall(1.15F, 1.0F, 30000, 0.55F)
            .lensColor(DyeColor.BROWN)
            .build();
    public static final Material ZINC = metal("zinc", 0xB4B4A0)
            .ore("ore_1")
            .oreGeneration(8, 6, -16, 80)
            .rawColor(0xC8B890)
            .byproducts("tin")
            .grindingBall(1.1F, 1.05F, 25000, 0.6F)
            .lensColor(DyeColor.YELLOW)
            .infusion("tin", 0x9AA8B8)
            .build();
    public static final Material PLATINUM = metal("platinum", 0xE6F0FF)
            .ore("ore_6")
            .oreGeneration(6, 2, -64, 0)
            .rawColor(0xA0D0E0)
            .iconSet(IconSet.SHINY)
            .byproducts("nickel")
            .grindingBall(1.7F, 1.45F, 80000, 1.3F)
            .lensColor(DyeColor.LIGHT_BLUE)
            .build();
    public static final Material URANIUM = metal("uranium", 0x5A8C3C)
            .ore("ore_3")
            .oreGeneration(6, 3, -64, 16)
            .iconSet(IconSet.DULL)
            .byproducts("lead")
            .lensColor(DyeColor.GREEN)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:uranium_ore_pebbles")
            .grindingBall(1.3F, 1.9F, 120000, 1.4F)
            .build();
    public static final Material OSMIUM = metal("osmium", 0x8CA0C8)
            .ore("ore_4")
            .oreGeneration(8, 6, -32, 64)
            .rawColor(0x98A8C8)
            .byproducts("iron")
            .grindingBall(1.4F, 1.85F, 110000, 1.2F)
            .lensColor(DyeColor.BLUE)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:osmium_ore_pebbles")
            .build();
    public static final Material TUNGSTEN = metal("tungsten", 0x50505A)
            .ore("ore_6")
            .oreGeneration(6, 2, -64, -16)
            .rawColor(0x707888)
            .iconSet(IconSet.DULL)
            .byproducts("iron")
            .grindingBall(1.3F, 2.1F, 150000, 1.35F)
            .lensColor(DyeColor.GRAY)
            .build();
    public static final Material TITANIUM = metal("titanium", 0xC8B4DC)
            .ore("ore_2")
            .oreGeneration(6, 3, -64, 16)
            .byproducts("iron", "aluminum")
            .grindingBall(1.45F, 1.8F, 130000, 1.25F)
            .lensColor(DyeColor.PINK)
            .alias(TagPrefix.GEAR, "ltxi:titanium_gear")
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:titanium_ore_pebbles")
            .build();
    public static final Material NIOBIUM = metal("niobium", 0x8C86E0)
            .ore("ore_4")
            .oreGeneration(7, 3, -48, 32)
            .rawColor(0x8A84C8)
            .byproducts("titanium")
            .grindingBall(1.35F, 1.55F, 95000, 1.05F)
            .lensColor(DyeColor.PURPLE)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:niobium_ore_pebbles")
            .build();
    public static final Material LITHIUM = metal("lithium", 0xE6E6D2)
            .ore("ore_1")
            .oreGeneration(7, 4, -32, 48)
            .rawColor(0xD8B0D0)
            .iconSet(IconSet.DULL)
            .byproducts("aluminum")
            .alias(TagPrefix.INGOT, "industrial_core:lithium")
            .lensColor(DyeColor.MAGENTA)
            .grindingBall(1.1F, 1.0F, 15000, 0.45F)
            .build();
    public static final Material IRIDIUM = metal("iridium", 0xFFFFFF)
            .ore("ore_5")
            .oreGeneration(6, 2, -64, 0)
            .rawColor(0xF2F2F2)
            .iconSet(IconSet.SHINY)
            .byproducts("platinum")
            .grindingBall(2.05F, 2.05F, 160000, 1.95F)
            .lensColor(DyeColor.WHITE)
            .build();
    public static final Material THORIUM = metal("thorium", 0x5A4434)
            .ore("ore_2")
            .oreGeneration(6, 2, -64, 0)
            .rawColor(0x5E4838)
            .iconSet(IconSet.DULL)
            .byproducts("uranium")
            .lensColor(DyeColor.BLACK)
            .grindingBall(1.25F, 1.85F, 115000, 1.3F)
            .build();

    public static final Material BRONZE = metal("bronze", 0xCD7F32).grindingBall(1.3F, 1.25F, 55000, 0.85F)
            .build();
    public static final Material STEEL = metal("steel", 0x787882).grindingBall(1.3F, 1.6F, 100000, 0.9F)
            .build();
    public static final Material INVAR = metal("invar", 0xA0A88C).grindingBall(1.25F, 1.6F, 90000, 0.85F)
            .build();
    public static final Material ELECTRUM = metal("electrum", 0xF0DC64).iconSet(IconSet.SHINY).grindingBall(1.6F, 1.15F, 35000, 1.0F)
            .build();
    public static final Material CONSTANTAN = metal("constantan", 0xC8966E).grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material BRASS = metal("brass", 0xDCB450).grindingBall(1.3F, 1.15F, 45000, 0.8F)
            .build();
    public static final Material SIGNALUM = metal("signalum", 0xFF6E14)
            .iconSet(IconSet.SHINY)
            .flags(MaterialFlags.REDSTONE_SOURCE, MaterialFlags.NETHERITE_SOUND)
            .grindingBall(1.75F, 1.4F, 80000, 1.35F)
            .build();
    public static final Material LUMIUM = metal("lumium", 0xF0F096)
            .iconSet(IconSet.SHINY)
            .flags(MaterialFlags.LIGHT_SOURCE, MaterialFlags.NETHERITE_SOUND)
            .grindingBall(1.5F, 1.75F, 80000, 1.35F)
            .build();
    public static final Material ENDERIUM = metal("enderium", 0x14646E)
            .iconSet(IconSet.SHINY)
            .flags(MaterialFlags.NETHERITE_SOUND)
            .grindingBall(2.0F, 1.95F, 140000, 1.9F)
            .build();

    public static final Material REFINED_OBSIDIAN = metal("refined_obsidian", 0x5A3C78)
            .group(MaterialGroups.MEKANISM)
            .existingItem(TagPrefix.INGOT, "mekanism:ingot_refined_obsidian")
            .existingItem(TagPrefix.NUGGET, "mekanism:nugget_refined_obsidian")
            .existingItem(TagPrefix.DUST, "mekanism:dust_refined_obsidian")
            .existingItem(TagPrefix.BLOCK, "mekanism:block_refined_obsidian")
            .grindingBall(1.4F, 2.2F, 180000, 1.5F)
            .build();
    public static final Material REFINED_GLOWSTONE = metal("refined_glowstone", 0xFFDC50)
            .group(MaterialGroups.MEKANISM)
            .iconSet(IconSet.SHINY)
            .existingItem(TagPrefix.INGOT, "mekanism:ingot_refined_glowstone")
            .existingItem(TagPrefix.NUGGET, "mekanism:nugget_refined_glowstone")
            .existingItem(TagPrefix.BLOCK, "mekanism:block_refined_glowstone")
            .grindingBall(1.85F, 1.55F, 70000, 1.5F)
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
            .grindingBall(2.4F, 2.4F, 190000, 2.4F)
            .singularityCost(500)
            .build();
    public static final Material HARDENED_STEEL = voltex("hardened_steel", 0xC2D6C6)
            .existingItem(TagPrefix.ROD, "industrial_core:hardened_steel_rod")
            .grindingBall(1.35F, 2.0F, 140000, 1.3F)
            .build();
    public static final Material CRYSTAL = voltex("crystal", 0x8D64A4)
            .existingItem(TagPrefix.PLATE, "industrial_core:crystal_plate")
            .grindingBall(1.8F, 1.3F, 40000, 1.2F)
            .build();
    public static final Material CARBON_COMPOSITE = voltex("carbon_composite", 0x31302E)
            .grindingBall(1.4F, 1.6F, 85000, 1.0F)
            .singularityCost(750)
            .build();

    public static final Material CONDUCTIVE_ALLOY = enderIO("conductive_alloy", 0xE8A993)
            .build();
    public static final Material DARK_STEEL = enderIO("dark_steel", 0x575359)
            .existingItem(TagPrefix.GEAR, "enderio:dark_bimetal_gear")
            .build();
    public static final Material END_STEEL = enderIO("end_steel", 0xC4C78B)
            .build();
    public static final Material ENERGETIC_ALLOY = enderIO("energetic_alloy", 0xF2A853)
            .existingItem(TagPrefix.GEAR, "enderio:energized_gear")
            .build();
    public static final Material PULSATING_ALLOY = enderIO("pulsating_alloy", 0x63D39B)
            .build();
    public static final Material REDSTONE_ALLOY = enderIO("redstone_alloy", 0xDE4C40)
            .build();
    public static final Material SOULARIUM = enderIO("soularium", 0x6D5C45)
            .build();
    public static final Material VIBRANT_ALLOY = enderIO("vibrant_alloy", 0xEBFB9B)
            .existingItem(TagPrefix.GEAR, "enderio:vibrant_gear")
            .paletteGlow()
            .build();
    public static final Material CONSTRUCTION_ALLOY = enderIOEvolution("construction_alloy", 0x505050, "alloy_ball_construction_alloy")
            .build();
    public static final Material CRUDE_STEEL = enderIOEvolution("crude_steel", 0xA79E9A, "crude_steel_ball")
            .build();
    public static final Material CRYSTALLINE_ALLOY = enderIOEvolution("crystalline_alloy", 0x92DFDF, "alloy_ball_crystalline_alloy")
            .build();
    public static final Material CRYSTALLINE_PINK_SLIME = enderIOEvolution("crystalline_pink_slime", 0xC88EB9, "alloy_ball_crystalline_pink_slime")
            .build();
    public static final Material ENERGETIC_SILVER = enderIOEvolution("energetic_silver", 0xA8C3D7, "alloy_ball_energetic_silver")
            .build();
    public static final Material MELODIC_ALLOY = enderIOEvolution("melodic_alloy", 0xA07AA0, "alloy_ball_melodic_alloy")
            .paletteGlow()
            .build();
    public static final Material STELLAR_ALLOY = enderIOEvolution("stellar_alloy", 0xCED8C0, "alloy_ball_stellar_alloy")
            .paletteGlow()
            .singularityCost(750)
            .build();
    public static final Material VIVID_ALLOY = enderIOEvolution("vivid_alloy", 0x75C4D4, "alloy_ball_vivid_alloy")
            .build();

    public static final Material SLATESTEEL = alloyFromMod("slatesteel", 0x4F4F4F, MaterialGroups.LTX_INDUSTRIES, "ltxi", "item/slatesteel_ingot")
            .existingItem(TagPrefix.BLOCK, "ltxi:slatesteel_block")
            .existingItem(TagPrefix.GEAR, "ltxi:slatesteel_gear")
            .grindingBall(1.35F, 1.75F, 125000, 1.05F)
            .build();
    public static final Material CRIMSON_IRON = silentGear("crimson_iron", 0xF15081)
            .oreFrom("silentgear:block/blackstone_crimson_iron_ore", "blackstone")
            .rawColor(0xC83C5A)
            .harvestLevel(HarvestLevel.IRON)
            .byproducts("iron", "gold")
            .existingItem(TagPrefix.RAW, "silentgear:raw_crimson_iron")
            .existingItem(TagPrefix.RAW_BLOCK, "silentgear:raw_crimson_iron_block")
            .existingItem(TagPrefix.NETHERRACK_ORE, "silentgear:crimson_iron_ore")
            .grindingBall(1.35F, 1.5F, 70000, 1.0F)
            .lensColor(DyeColor.RED)
            .build();
    public static final Material CRIMSON_STEEL = silentGear("crimson_steel", 0xDC143C)
            .grindingBall(1.5F, 1.9F, 150000, 1.4F)
            .build();
    public static final Material AZURE_SILVER = silentGear("azure_silver", 0x8C5CE0)
            .oreFrom("silentgear:block/azure_silver_ore", "end_stone")
            .rawColor(0xB070D8)
            .harvestLevel(HarvestLevel.IRON)
            .byproducts("silver")
            .existingItem(TagPrefix.RAW, "silentgear:raw_azure_silver")
            .existingItem(TagPrefix.RAW_BLOCK, "silentgear:raw_azure_silver_block")
            .existingItem(TagPrefix.END_STONE_ORE, "silentgear:azure_silver_ore")
            .grindingBall(1.55F, 1.3F, 40000, 1.0F)
            .lensColor(DyeColor.MAGENTA)
            .build();
    public static final Material AZURE_ELECTRUM = silentGear("azure_electrum", 0x4575E3)
            .grindingBall(1.8F, 1.5F, 70000, 1.4F)
            .build();
    public static final Material BLAZE_GOLD = silentGear("blaze_gold", 0xE3A645)
            .grindingBall(1.75F, 1.2F, 30000, 1.2F)
            .build();
    public static final Material TYRIAN_STEEL = silentGear("tyrian_steel", 0xB01080)
            .grindingBall(1.9F, 2.2F, 200000, 1.9F)
            .singularityCost(750)
            .build();
    public static final Material BORT = Material.builder("bort")
            .color(0x5E788F)
            .group(MaterialGroups.SILENT_GEAR)
            .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                    TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
            .existingItem(TagPrefix.GEM, "silentgear:bort")
            .existingItem(TagPrefix.BLOCK, "silentgear:bort_block")
            .paletteTexture("silentgear:item/bort")
            .build();

    public static final Material BLACK_QUARTZ = actuallyAdditions("black_quartz", 0x222A32)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:black_quartz_block")
            .alias(TagPrefix.DUST, "actuallyadditions:dust_quartz_black")
            .build();
    public static final Material RESTONIA_CRYSTAL = actuallyAdditions("restonia_crystal", 0x89171A)
            .prefixes(TagPrefix.NUGGET)
            .existingItem(TagPrefix.NUGGET, "actuallyadditions:restonia_crystal_shard")
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:restonia_crystal_block")
            .build();
    public static final Material PALIS_CRYSTAL = actuallyAdditions("palis_crystal", 0x3E5AAF)
            .prefixes(TagPrefix.NUGGET)
            .existingItem(TagPrefix.NUGGET, "actuallyadditions:palis_crystal_shard")
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:palis_crystal_block")
            .build();
    public static final Material DIAMATINE_CRYSTAL = actuallyAdditions("diamatine_crystal", 0x59ACA0)
            .prefixes(TagPrefix.NUGGET)
            .existingItem(TagPrefix.NUGGET, "actuallyadditions:diamatine_crystal_shard")
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:diamatine_crystal_block")
            .build();
    public static final Material VOID_CRYSTAL = actuallyAdditions("void_crystal", 0x354047)
            .prefixes(TagPrefix.NUGGET)
            .existingItem(TagPrefix.NUGGET, "actuallyadditions:void_crystal_shard")
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:void_crystal_block")
            .build();
    public static final Material EMERADIC_CRYSTAL = actuallyAdditions("emeradic_crystal", 0x64C762)
            .prefixes(TagPrefix.NUGGET)
            .existingItem(TagPrefix.NUGGET, "actuallyadditions:emeradic_crystal_shard")
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:emeradic_crystal_block")
            .build();
    public static final Material ENORI_CRYSTAL = actuallyAdditions("enori_crystal", 0x6C6F74)
            .prefixes(TagPrefix.NUGGET)
            .existingItem(TagPrefix.NUGGET, "actuallyadditions:enori_crystal_shard")
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:enori_crystal_block")
            .build();
    public static final Material EMPOWERED_RESTONIA_CRYSTAL = actuallyAdditions("empowered_restonia_crystal", 0x89171A)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:empowered_restonia_crystal_block")
            .flags(MaterialFlags.GLINT)
            .build();
    public static final Material EMPOWERED_PALIS_CRYSTAL = actuallyAdditions("empowered_palis_crystal", 0x3E5AAF)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:empowered_palis_crystal_block")
            .flags(MaterialFlags.GLINT)
            .build();
    public static final Material EMPOWERED_DIAMATINE_CRYSTAL = actuallyAdditions("empowered_diamatine_crystal", 0x59ACA0)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:empowered_diamatine_crystal_block")
            .flags(MaterialFlags.GLINT)
            .build();
    public static final Material EMPOWERED_VOID_CRYSTAL = actuallyAdditions("empowered_void_crystal", 0x354047)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:empowered_void_crystal_block")
            .flags(MaterialFlags.GLINT)
            .build();
    public static final Material EMPOWERED_EMERADIC_CRYSTAL = actuallyAdditions("empowered_emeradic_crystal", 0x64C762)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:empowered_emeradic_crystal_block")
            .flags(MaterialFlags.GLINT)
            .build();
    public static final Material EMPOWERED_ENORI_CRYSTAL = actuallyAdditions("empowered_enori_crystal", 0x6C6F74)
            .existingItem(TagPrefix.BLOCK, "actuallyadditions:empowered_enori_crystal_block")
            .flags(MaterialFlags.GLINT)
            .build();

    public static final Material BLAZE_CUBE = avaritiaIntegration(avaritia("blaze_cube", 0xFFC247, "item/resource/blaze/blaze_cube"),
            "blaze_cube", TagPrefix.DUST, TagPrefix.NUGGET, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
            .nameStyleFrom("avaritia:blaze_cube")
            .existingItem(TagPrefix.INGOT, "avaritia:blaze_cube")
            .existingItem(TagPrefix.BLOCK, "avaritia:blaze_cube_block")
            .grindingBall(2.0F, 2.0F, 300000, 1.0F)
            .build();
    public static final Material CRYSTAL_MATRIX = avaritiaIntegration(avaritia("crystal_matrix", 0x80D8D3, "item/resource/crystal/crystal_matrix_ingot"),
            "crystal_matrix", TagPrefix.DUST, TagPrefix.NUGGET, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
            .nameStyleFrom("avaritia:crystal_matrix_ingot")
            .existingItem(TagPrefix.INGOT, "avaritia:crystal_matrix_ingot")
            .existingItem(TagPrefix.BLOCK, "avaritia:crystal_matrix")
            .grindingBall(2.5F, 2.5F, 500000, 0.5F)
            .build();
    public static final Material NEUTRONIUM = avaritiaIntegration(avaritia("neutronium", 0x393B3B, "item/resource/neutron/neutron_ingot"),
            "neutron", TagPrefix.DUST, TagPrefix.PLATE, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.GRINDING_BALL)
            .nameStyleFrom("avaritia:neutron_ingot")
            .existingItem(TagPrefix.INGOT, "avaritia:neutron_ingot")
            .existingItem(TagPrefix.NUGGET, "avaritia:neutron_nugget")
            .existingItem(TagPrefix.BLOCK, "avaritia:neutron")
            .existingItem(TagPrefix.GEAR, "avaritia:neutron_gear")
            .grindingBall(5.0F, 2.5F, 4000000, 0.05F)
            .build();
    public static final Material INFINITY = avaritiaIntegration(avaritia("infinity", 0xFF85FF, "item/resource/infinity/infinity_ingot"),
            "infinity", TagPrefix.DUST, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.GRINDING_BALL)
            .nameStyleFrom("avaritia:infinity_ingot")
            .existingItem(TagPrefix.INGOT, "avaritia:infinity_ingot")
            .existingItem(TagPrefix.NUGGET, "avaritia:infinity_nugget")
            .existingItem(TagPrefix.BLOCK, "avaritia:infinity")
            .grindingBall(5.0F, 5.0F, Integer.MAX_VALUE, 0.01F)
            .build();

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
                .paletteTexture("envirocore:item/powder/" + name)
                .nameStyleFrom("envirocore:" + name + "_crystal");
    }

    private static Material.Builder enderIO(String name, int color) {
        return alloyFromMod(name, color, MaterialGroups.ENDER_IO, "enderio", "item/" + name + "_ingot")
                .existingItem(TagPrefix.BLOCK, "enderio:" + name + "_block")
                .existingItem(TagPrefix.GRINDING_BALL, "enderio:" + name + "_grinding_ball");
    }

    private static Material.Builder enderIOEvolution(String name, int color, String grindingBall) {
        return alloyFromMod(name, color, MaterialGroups.ENDER_IO_EVOLUTION, "enderio_evolution", "item/ingot/" + name + "_ingot")
                .existingItem(TagPrefix.BLOCK, "enderio_evolution:" + name + "_block")
                .existingItem(TagPrefix.GRINDING_BALL, "enderio_evolution:" + grindingBall);
    }

    private static Material.Builder silentGear(String name, int color) {
        return alloyFromMod(name, color, MaterialGroups.SILENT_GEAR, "silentgear", "item/" + name + "_ingot")
                .existingItem(TagPrefix.DUST, "silentgear:" + name + "_dust")
                .existingItem(TagPrefix.BLOCK, "silentgear:" + name + "_block");
    }

    private static Material.Builder alloyFromMod(String name, int color, MaterialGroup group, String modId, String ingotTexture) {
        return Material.builder(name)
                .color(color)
                .group(group)
                .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.BLOCK)
                .existingItem(TagPrefix.INGOT, modId + ":" + name + "_ingot")
                .existingItem(TagPrefix.NUGGET, modId + ":" + name + "_nugget")
                .paletteTexture(modId + ":" + ingotTexture);
    }

    private static Material.Builder actuallyAdditions(String name, int color) {
        return Material.builder(name)
                .color(color)
                .group(MaterialGroups.ACTUALLY_ADDITIONS)
                .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
                .existingItem(TagPrefix.GEM, "actuallyadditions:" + name)
                .nameStyleFrom("actuallyadditions:" + name)
                .paletteTexture("actuallyadditions:item/" + name);
    }

    private static Material.Builder avaritia(String name, int color, String texture) {
        return Material.builder(name)
                .color(color)
                .group(MaterialGroups.AVARITIA)
                .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.BLOCK)
                .paletteTexture("avaritia:" + texture);
    }

    private static Material.Builder avaritiaIntegration(Material.Builder builder, String name, TagPrefix... prefixes) {
        for (TagPrefix prefix : prefixes) {
            builder.alias(prefix, "avaritia_integration:" + name + "_" + prefix.getId().getPath());
        }
        return builder;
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
