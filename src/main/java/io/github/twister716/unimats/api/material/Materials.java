package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.world.item.DyeColor;

import java.util.List;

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
            .alias(TagPrefix.TINY_DUST, "oritech:small_iron_dust")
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
            .alias(TagPrefix.TINY_DUST, "oritech:small_gold_dust")
            .build();
    public static final Material COPPER = metal("copper", 0xE0784A)
            .group(MaterialGroups.VANILLA)
            .existingItem(TagPrefix.INGOT, "minecraft:copper_ingot")
            .existingItem(TagPrefix.BLOCK, "minecraft:copper_block")
            .existingItem(TagPrefix.BARE_WIRE, "industrial_core:bare_copper_wire")
            .byproducts("gold", "iron")
            .grindingBall(1.25F, 1.05F, 30000, 0.7F)
            .lensColor(DyeColor.ORANGE)
            .alias(TagPrefix.TINY_DUST, "oritech:small_copper_dust")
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
            .keepItem(TagPrefix.GEM, "ae2cs:purified_nether_quartz_crystal")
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
    public static final Material STONE = vanillaDust("stone", 0x7F7F7F)
            .build();
    public static final Material DEEPSLATE = vanillaDust("deepslate", 0x505055)
            .build();
    public static final Material NETHERRACK = vanillaDust("netherrack", 0x723232)
            .build();
    public static final Material END_STONE = vanillaDust("end_stone", 0xDBDEA2)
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
            .alias(TagPrefix.TINY_DUST, "oritech:small_nickel_dust")
            .alias(TagPrefix.RESOURCE_NODE, "oritech:resource_node_nickel")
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
            .alias(TagPrefix.TINY_DUST, "oritech:small_platinum_dust")
            .alias(TagPrefix.RESOURCE_NODE, "oritech:resource_node_platinum")
            .build();
    public static final Material URANIUM = metal("uranium", 0x5A8C3C)
            .ore("ore_3")
            .oreGeneration(6, 3, -64, 16)
            .iconSet(IconSet.DULL)
            .byproducts("lead")
            .lensColor(DyeColor.GREEN)
            .existingItem(TagPrefix.ORE_PEBBLES, "ltxi:uranium_ore_pebbles")
            .grindingBall(1.3F, 1.9F, 120000, 1.4F)
            .alias(TagPrefix.TINY_DUST, "oritech:small_uranium_dust")
            .alias(TagPrefix.RESOURCE_NODE, "oritech:resource_node_uranium")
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
    public static final Material MAGNESIUM = metal("magnesium", 0xF2CADC)
            .ore("ore_3")
            .harvestLevel(HarvestLevel.STONE)
            .oreGeneration(8, 5, -32, 64)
            .rawColor(0xE6B4CC)
            .byproducts("aluminum")
            .grindingBall(1.1F, 1.0F, 20000, 0.5F)
            .lensColor(DyeColor.PINK)
            .build();
    public static final Material COBALT = metal("cobalt", 0x2F62D6)
            .ore("ore_6")
            .oreGeneration(7, 3, -48, 32)
            .rawColor(0x3456B8)
            .byproducts("nickel", "iron")
            .grindingBall(1.4F, 1.5F, 90000, 1.1F)
            .lensColor(DyeColor.BLUE)
            .build();
    public static final Material PLUTONIUM = metal("plutonium", 0xC8282D)
            .iconSet(IconSet.DULL)
            .alias(TagPrefix.TINY_DUST, "oritech:small_plutonium_dust")
            .build();

    public static final Material BRONZE = metal("bronze", 0xCD7F32).grindingBall(1.3F, 1.25F, 55000, 0.85F)
            .build();
    public static final Material STEEL = metal("steel", 0x787882).grindingBall(1.3F, 1.6F, 100000, 0.9F)
            .keepItem(TagPrefix.INGOT, "oritech:biosteel_ingot")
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

    public static final Material SULFUR = chemical("sulfur", 0xE0D050)
            .build();
    public static final Material SALT = chemical("salt", 0xE9E8E8)
            .singularityCost(750)
            .build();
    public static final Material SALTPETER = chemical("saltpeter", 0xDFDDD7)
            .noSingularity()
            .build();
    public static final Material SILICON = Material.builder("silicon")
            .color(0x9AA2AE)
            .iconSet(IconSet.METALLIC)
            .prefixes(TagPrefix.GEM, TagPrefix.BLOCK, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                    TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
            .textureShape(TagPrefix.BLOCK, TagPrefix.RAW_BLOCK)
            .paletteTexture("unimats:item/custom/silicon/gem")
            .alias(TagPrefix.GEM, "nuclearcraftneohaul:silicon_gem")
            .alias(TagPrefix.GEM, "enderio:silicon")
            .alias(TagPrefix.GEM, "industrial_core:silicon")
            .alias(TagPrefix.GEM, "ae2:silicon")
            .alias(TagPrefix.GEM, "oritech:silicon")
            .extraTag(TagPrefix.GEM, "c:silicon")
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

    public static final Material BERYLLIUM = nuclearMetal("beryllium", 0xD2DCC1, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/beryllium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:beryllium_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:beryllium_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:beryllium_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material BORON = nuclearMetal("boron", 0x656565, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/boron")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:boron_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:boron_dust")
            .existingItem(TagPrefix.NUGGET, "nuclearcraftneohaul:boron_nugget")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:boron_block")
            .oreFrom("nuclearcraftneohaul:block/ore/boron", "stone")
            .existingItem(TagPrefix.ORE, "nuclearcraftneohaul:boron_ore")
            .existingItem(TagPrefix.DEEPSLATE_ORE, "nuclearcraftneohaul:boron_deepslate_ore")
            .existingItem(TagPrefix.RAW, "nuclearcraftneohaul:boron_raw")
            .existingItem(TagPrefix.RAW_BLOCK, "nuclearcraftneohaul:raw_boron_block")
            .infusion("redstone", 0x6E6E6E)
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material DYSPROSIUM = nuclearMetal("dysprosium", 0xD7A1EF, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/dysprosium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:dysprosium_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:dysprosium_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:dysprosium_block")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material GADOLINIUM = nuclearMetal("gadolinium", 0xA7CCF5, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/gadolinium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:gadolinium_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:gadolinium_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:gadolinium_block")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material HOLMIUM = nuclearMetal("holmium", 0xE1BA9D, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/holmium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:holmium_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:holmium_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:holmium_block")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material MANGANESE = nuclearMetal("manganese", 0x909DCC, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/manganese")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:manganese_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:manganese_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:manganese_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material PALLADIUM = nuclearMetal("palladium", 0x6C6C6C, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/palladium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:palladium_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:palladium_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:palladium_block")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material ZIRCONIUM = nuclearMetal("zirconium", 0xDFE0B5, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/zirconium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:zirconium_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:zirconium_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:zirconium_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material SAMARIUM = nuclearMetal("samarium", 0x7BAA3E, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/samarium")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:samarium_alloy")
            .existingItem(TagPrefix.DUST, "qmd:dust_samarium")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material EXTREME = nuclearMetal("extreme", 0x511C3A, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/extreme")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:extreme_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material FERROBORON = nuclearMetal("ferroboron", 0x383838, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/ferroboron")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:ferroboron_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material HARD_CARBON = nuclearMetal("hard_carbon", 0x0D2D50, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/hard_carbon")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:hard_carbon_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material HASTELLOY = nuclearMetal("hastelloy", 0x7D868A, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/hastelloy")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:hastelloy_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material HSLA_STEEL = nuclearMetal("hsla_steel", 0x746BA0, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/hsla_steel")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:hsla_steel_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material LEAD_PLATINUM = nuclearMetal("lead_platinum", 0x3F5B60, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/lead_platinum")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:lead_platinum_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material LITHIUM_MANGANESE_DIOXIDE = nuclearMetal("lithium_manganese_dioxide", 0x5B5B5B, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/lithium_manganese_dioxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:lithium_manganese_dioxide_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material MAGNESIUM_DIBORIDE = nuclearMetal("magnesium_diboride", 0x110F08, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/magnesium_diboride")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:magnesium_diboride_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material SHIBUICHI = nuclearMetal("shibuichi", 0x9D9894, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/shibuichi")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:shibuichi_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material SIC_SIC_CMC = nuclearMetal("sic_sic_cmc", 0x575349, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/sic_sic_cmc")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:sic_sic_cmc_alloy")
            .singularityCost(250)
            .grindingBall(2.0F, 2.0F, 180000, 1.8F)
            .build();
    public static final Material SILICON_CARBIDE = nuclearMetal("silicon_carbide", 0x555147, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/silicon_carbide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:silicon_carbide_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material THERMOCONDUCTING = nuclearMetal("thermoconducting", 0x434C2F, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/thermoconducting")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:thermoconducting_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material TIN_SILVER = nuclearMetal("tin_silver", 0xCACAE2, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/tin_silver")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:tin_silver_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material TOUGH = nuclearMetal("tough", 0x130D1C, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/tough")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:tough_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material ZIRCALOY = nuclearMetal("zircaloy", 0xB9B9AF, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/zircaloy")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:zircaloy_alloy")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material ZIRCONIUM_MOLYBDENUM = nuclearMetal("zirconium_molybdenum", 0xC2C6D2, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/alloy/zirconium_molybdenum")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:zirconium_molybdenum_alloy")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material COBALT_OXIDE = nuclearMetal("cobalt_oxide", 0x487EA3, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/cobalt_oxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:cobalt_oxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:cobalt_oxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:cobalt_oxide_block")
            .noSingularity()
            .build();
    public static final Material IRIDIUM_OXIDE = nuclearMetal("iridium_oxide", 0x372B3E, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/iridium_oxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:iridium_oxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:iridium_oxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:iridium_oxide_block")
            .noSingularity()
            .build();
    public static final Material MANGANESE_OXIDE = nuclearMetal("manganese_oxide", 0x577256, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/manganese_oxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:manganese_oxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:manganese_oxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:manganese_oxide_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material MANGANESE_DIOXIDE = nuclearMetal("manganese_dioxide", 0x221C19, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/manganese_dioxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:manganese_dioxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:manganese_dioxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:manganese_dioxide_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material NICKEL_OXIDE = nuclearMetal("nickel_oxide", 0x39503F, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/nickel_oxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:nickel_oxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:nickel_oxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:nickel_oxide_block")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material RUTHENIUM_OXIDE = nuclearMetal("ruthenium_oxide", 0x273835, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/ruthenium_oxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:ruthenium_oxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:ruthenium_oxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:ruthenium_oxide_block")
            .noSingularity()
            .build();
    public static final Material TIN_OXIDE = nuclearMetal("tin_oxide", 0xC0B099, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/tin_oxide")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:tin_oxide_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:tin_oxide_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:tin_oxide_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material ZIRCONIA = nuclearMetal("zirconia", 0xF48181, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/zirconia")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:zirconia_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:zirconia_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:zirconia_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material GRAPHITE = nuclearMetal("graphite", 0x222222, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/ingot/graphite")
            .existingItem(TagPrefix.INGOT, "nuclearcraftneohaul:graphite_ingot")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:graphite_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:graphite_block")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material BORON_ARSENIDE = nuclearGem("boron_arsenide", 0x9E9D89, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem/boron_arsenide")
            .existingItem(TagPrefix.GEM, "nuclearcraftneohaul:boron_arsenide_gem")
            .singularityCost(750)
            .build();
    public static final Material BORON_NITRIDE = nuclearGem("boron_nitride", 0x7D9D75, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem/boron_nitride")
            .existingItem(TagPrefix.GEM, "nuclearcraftneohaul:boron_nitride_gem")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:boron_nitride_gem_dust")
            .singularityCost(750)
            .build();
    public static final Material CAROBBIITE = nuclearGem("carobbiite", 0xA4AC57, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem/carobbiite")
            .existingItem(TagPrefix.GEM, "nuclearcraftneohaul:carobbiite_gem")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:carobbiite_gem_dust")
            .noSingularity()
            .build();
    public static final Material FLUORITE = nuclearGem("fluorite", 0x83A28B, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem/fluorite")
            .existingItem(TagPrefix.GEM, "nuclearcraftneohaul:fluorite_gem")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:fluorite_gem_dust")
            .noSingularity()
            .build();
    public static final Material RHODOCHROSITE = nuclearGem("rhodochrosite", 0xC04F59, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem/rhodochrosite")
            .existingItem(TagPrefix.GEM, "nuclearcraftneohaul:rhodochrosite_gem")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:rhodochrosite_gem_dust")
            .noSingularity()
            .build();
    public static final Material VILLIAUMITE = nuclearGem("villiaumite", 0xAB6E5C, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem/villiaumite")
            .existingItem(TagPrefix.GEM, "nuclearcraftneohaul:villiaumite_gem")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:villiaumite_gem_dust")
            .noSingularity()
            .build();
    public static final Material ARSENIC = nuclearDust("arsenic", 0x808374, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem_dust/arsenic")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:arsenic_gem_dust")
            .noSingularity()
            .build();
    public static final Material BARITE = nuclearDust("barite", 0xC3B28E, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem_dust/barite")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:barite_gem_dust")
            .noSingularity()
            .build();
    public static final Material BISMUTH = nuclearDust("bismuth", 0xA29E9E, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/fission_dust/bismuth")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:bismuth_dust")
            .singularityCost(500)
            .build();
    public static final Material DYSPRHOLMINITE = nuclearDust("dysprholminite", 0x443413, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem_dust/dysprholminite")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:dysprholminite_gem_dust")
            .noSingularity()
            .build();
    public static final Material MOLYBDENUM = nuclearDust("molybdenum", 0xBBC4E4, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/fission_dust/molybdenum")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:molybdenum_dust")
            .existingItem(TagPrefix.BLOCK, "nuclearcraftneohaul:molybdenum_block")
            .singularityCost(500)
            .build();
    public static final Material NICHROMITE = nuclearDust("nichromite", 0x141F11, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/gem_dust/nichromite")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:nichromite_gem_dust")
            .noSingularity()
            .build();
    public static final Material POLONIUM = nuclearDust("polonium", 0x668782, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/fission_dust/polonium")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:polonium_dust")
            .singularityCost(500)
            .build();
    public static final Material RADIUM = nuclearDust("radium", 0x786985, MaterialGroups.NUCLEARCRAFT, "nuclearcraftneohaul:item/fission_dust/radium")
            .existingItem(TagPrefix.DUST, "nuclearcraftneohaul:radium_dust")
            .singularityCost(500)
            .build();

    public static final Material BARIUM = nuclearMetal("barium", 0x393939, MaterialGroups.QMD, "qmd:item/materials/ingot/barium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_barium")
            .existingItem(TagPrefix.DUST, "qmd:dust_barium")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material CALCIUM = nuclearMetal("calcium", 0xE4E1C8, MaterialGroups.QMD, "qmd:item/materials/ingot/calcium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_calcium")
            .existingItem(TagPrefix.DUST, "qmd:dust_calcium")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material CHROMIUM = nuclearMetal("chromium", 0xB6B6B6, MaterialGroups.QMD, "qmd:item/materials/ingot/chromium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_chromium")
            .existingItem(TagPrefix.DUST, "qmd:dust_chromium")
            .singularityCost(750)
            .infusion("gold", 0xC8CDD2)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material HAFNIUM = nuclearMetal("hafnium", 0x867575, MaterialGroups.QMD, "qmd:item/materials/ingot/hafnium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_hafnium")
            .existingItem(TagPrefix.DUST, "qmd:dust_hafnium")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material NEODYMIUM = nuclearMetal("neodymium", 0x8B919C, MaterialGroups.QMD, "qmd:item/materials/ingot/neodymium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_neodymium")
            .existingItem(TagPrefix.DUST, "qmd:dust_neodymium")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material POTASSIUM = nuclearMetal("potassium", 0xBAC603, MaterialGroups.QMD, "qmd:item/materials/ingot/potassium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_potassium")
            .existingItem(TagPrefix.DUST, "qmd:dust_potassium")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material SODIUM = nuclearMetal("sodium", 0xBA7D80, MaterialGroups.QMD, "qmd:item/materials/ingot/sodium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_sodium")
            .existingItem(TagPrefix.DUST, "qmd:dust_sodium")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material STRONTIUM = nuclearMetal("strontium", 0xB7BF81, MaterialGroups.QMD, "qmd:item/materials/ingot/strontium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_strontium")
            .existingItem(TagPrefix.DUST, "qmd:dust_strontium")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material YTTRIUM = nuclearMetal("yttrium", 0xA89D5E, MaterialGroups.QMD, "qmd:item/materials/ingot/yttrium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_yttrium")
            .existingItem(TagPrefix.DUST, "qmd:dust_yttrium")
            .singularityCost(500)
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material NICHROME = nuclearMetal("nichrome", 0x4F544A, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_nichrome")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_nichrome")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material NIOBIUM_TIN = nuclearMetal("niobium_tin", 0xB9B9BD, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_niobium_tin")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_niobium_tin")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material NIOBIUM_TITANIUM = nuclearMetal("niobium_titanium", 0x6A5164, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_niobium_titanium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_niobium_titanium")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material OSMIRIDIUM = nuclearMetal("osmiridium", 0xABBCE4, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_osmiridium")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_osmiridium")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material STAINLESS_STEEL = nuclearMetal("stainless_steel", 0xADBABB, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_stainless_steel")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_stainless_steel")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material SUPER_ALLOY = nuclearMetal("super_alloy", 0x60575A, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_super_alloy")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_super_alloy")
            .singularityCost(750)
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material TUNGSTEN_CARBIDE = nuclearMetal("tungsten_carbide", 0x212622, MaterialGroups.QMD, "qmd:item/materials/alloy/ingot_tungsten_carbide")
            .existingItem(TagPrefix.INGOT, "qmd:ingot_tungsten_carbide")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material ERBIUM = nuclearDust("erbium", 0x8AA975, MaterialGroups.QMD, "qmd:item/materials/dust/erbium")
            .existingItem(TagPrefix.DUST, "qmd:dust_erbium")
            .singularityCost(500)
            .build();
    public static final Material IODINE = nuclearDust("iodine", 0x6D00A6, MaterialGroups.QMD, "qmd:item/materials/dust/iodine")
            .existingItem(TagPrefix.DUST, "qmd:dust_iodine")
            .singularityCost(750)
            .build();
    public static final Material TERBIUM = nuclearDust("terbium", 0x7CB7A9, MaterialGroups.QMD, "qmd:item/materials/dust/terbium")
            .existingItem(TagPrefix.DUST, "qmd:dust_terbium")
            .noSingularity()
            .build();
    public static final Material YTTERBIUM = nuclearDust("ytterbium", 0x6E3E49, MaterialGroups.QMD, "qmd:item/materials/dust/ytterbium")
            .existingItem(TagPrefix.DUST, "qmd:dust_ytterbium")
            .singularityCost(500)
            .build();

    public static final Material ADAMANT = oritechMetal("adamant", 0x4D80B1)
            .existingItem(TagPrefix.DUST, "oritech:adamant_dust")
            .existingItem(TagPrefix.BLOCK, "oritech:adamant_block")
            .grindingBall(1.9F, 1.9F, 160000, 1.6F)
            .build();
    public static final Material BIOSTEEL = oritechMetal("biosteel", 0x608661)
            .existingItem(TagPrefix.DUST, "oritech:biosteel_dust")
            .existingItem(TagPrefix.BLOCK, "oritech:biosteel_block")
            .grindingBall(1.4F, 1.6F, 110000, 1.0F)
            .build();
    public static final Material DURATIUM = oritechMetal("duratium", 0x322346)
            .existingItem(TagPrefix.DUST, "oritech:duratium_dust")
            .existingItem(TagPrefix.BLOCK, "oritech:duratium_block")
            .grindingBall(1.8F, 1.8F, 320000, 1.3F)
            .build();
    public static final Material ENERGITE = oritechMetal("energite", 0xD64AFC)
            .existingItem(TagPrefix.DUST, "oritech:energite_dust")
            .existingItem(TagPrefix.BLOCK, "oritech:energite_block")
            .grindingBall(1.6F, 1.3F, 70000, 0.7F)
            .build();
    public static final Material FLUXITE = modGem("fluxite", 0x562686, MaterialGroups.ORITECH, "oritech:item/fluxite")
            .existingItem(TagPrefix.GEM, "oritech:fluxite")
            .existingItem(TagPrefix.BLOCK, "oritech:fluxite_block")
            .build();

    public static final Material BEDROCKIUM = exuMetal("bedrockium", 0x5A5A5A)
            .textureStyle(TextureStyle.patterned("minecraft:block/bedrock"))
            .existingItem(TagPrefix.BLOCK, "excessive_utilities:block_of_bedrockium")
            .grindingBall(2.0F, 2.0F, 180000, 1.8F)
            .singularityCost(250)
            .build();
    public static final Material DEMON_METAL = exuMetal("demon_metal", 0xC83C28, "excessive_utilities:demon_ingot")
            .existingItem(TagPrefix.NUGGET, "excessive_utilities:demon_nugget")
            .textureStyle(TextureStyle.framed())
            .existingItem(TagPrefix.BLOCK, "excessive_utilities:block_of_demon_metal")
            .grindingBall(1.7F, 1.8F, 130000, 1.4F)
            .build();
    public static final Material ENCHANTED_METAL = exuMetal("enchanted_metal", 0x64D25A, "excessive_utilities:enchanted_ingot")
            .existingItem(TagPrefix.BLOCK, "excessive_utilities:block_of_enchanted_metal")
            .textureStyle(TextureStyle.outlined())
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material EVIL_INFUSED_IRON = exuMetal("evil_infused_iron", 0x3C2D46)
            .existingItem(TagPrefix.NUGGET, "excessive_utilities:evil_infused_iron_nugget")
            .textureStyle(TextureStyle.softFramed())
            .existingItem(TagPrefix.BLOCK, "excessive_utilities:block_of_evil_infused_iron")
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .singularityCost(500)
            .build();
    public static final Material SEMISTABLE = modMetal("semistable", 0xC8C8D2, MaterialGroups.EXCESSIVE_UTILITIES, "excessive_utilities:item/unstable_ingot")
            .existingItem(TagPrefix.INGOT, "excessive_utilities:unstable_ingot")
            .existingItem(TagPrefix.NUGGET, "excessive_utilities:semi_unstable_nugget")
            .existingItem(TagPrefix.BLOCK, "excessive_utilities:block_of_unstable_ingot")
            .flags(MaterialFlags.NO_COMPRESSION_RECIPES)
            .textureStyle(TextureStyle.glitch())
            .grindingBall(2.0F, 2.0F, 180000, 1.8F)
            .singularityCost(250)
            .build();

    public static final Material CERTUS_QUARTZ = modGem("certus_quartz", 0xC4DCF0, MaterialGroups.AE2, "ae2:item/certus_quartz_crystal")
            .existingItem(TagPrefix.GEM, "ae2:certus_quartz_crystal")
            .existingItem(TagPrefix.DUST, "ae2:certus_quartz_dust")
            .keepItem(TagPrefix.GEM, "ae2:charged_certus_quartz_crystal")
            .keepItem(TagPrefix.GEM, "ae2cs:purified_certus_quartz_crystal")
            .grindingBall(1.3F, 1.3F, 60000, 0.9F)
            .build();
    public static final Material FLUIX = modGem("fluix", 0x8A5AC8, MaterialGroups.AE2, "ae2:item/fluix_crystal")
            .existingItem(TagPrefix.GEM, "ae2:fluix_crystal")
            .existingItem(TagPrefix.DUST, "ae2:fluix_dust")
            .keepItem(TagPrefix.GEM, "ae2cs:purified_fluix_crystal")
            .grindingBall(1.5F, 1.5F, 90000, 1.1F)
            .build();
    public static final Material SKY_STONE = modDust("sky_stone", 0x2E3438, MaterialGroups.AE2, "ae2:item/sky_dust")
            .existingItem(TagPrefix.DUST, "ae2:sky_dust")
            .build();

    public static final Material CHLORIUM = kenergy("chlorium", 0x327B18)
            .existingItem(TagPrefix.BLOCK, "kenergyengineering:chlorium_block")
            .build();
    public static final Material MUSHRIUM = kenergy("mushrium", 0x8061BD).build();
    public static final Material POWERED_TIN = kenergy("powered_tin", 0x5E92C1)
            .existingItem(TagPrefix.BLOCK, "kenergyengineering:powered_tin_block")
            .build();
    public static final Material STARLIGHT = modDust("starlight", 0x8040BD, MaterialGroups.KENERGY_ENGINEERING, "kenergyengineering:item/material/dust/starlight_dust")
            .existingItem(TagPrefix.DUST, "kenergyengineering:starlight_dust")
            .build();

    public static final Material HELLFORGED = modMetal("hellforged", 0x71B7BB, MaterialGroups.NEO_VITAE, "neovitae:item/ingot_hellforged")
            .existingItem(TagPrefix.INGOT, "neovitae:ingot_hellforged")
            .existingItem(TagPrefix.DUST, "neovitae:hellforged_dust")
            .existingItem(TagPrefix.BLOCK, "neovitae:hellforged_block")
            .existingItem(TagPrefix.RAW, "neovitae:raw_demonite")
            .existingItem(TagPrefix.RAW_BLOCK, "neovitae:raw_demonite_block")
            .textureStyle(TextureStyle.crystal())
            .build();

    public static final Material THAUMIUM = thaumaturgeMetal("thaumium", 0x4B3E74, "thaumium", "thaumium")
            .grindingBall(1.6F, 1.6F, 120000, 1.3F)
            .build();
    public static final Material VOID_METAL = thaumaturgeMetal("void_metal", 0x1B112B, "void", "void")
            .grindingBall(1.9F, 1.9F, 200000, 1.5F)
            .build();
    public static final Material AMBER = modGem("amber", 0xD26F02, MaterialGroups.THAUMATURGE, "thaumaturge:item/amber")
            .existingItem(TagPrefix.GEM, "thaumaturge:amber")
            .existingItem(TagPrefix.BLOCK, "thaumaturge:amber_block")
            .oreBlocksFrom("thaumaturge:block/ore_amber_overlay")
            .existingItem(TagPrefix.ORE, "thaumaturge:ore_amber")
            .existingItem(TagPrefix.DEEPSLATE_ORE, "thaumaturge:deepslate_ore_amber")
            .build();
    public static final Material CINNABAR = modDust("cinnabar", 0x8E3235, MaterialGroups.THAUMATURGE, "thaumaturge:item/raw_cinnabar")
            .existingItem(TagPrefix.RAW, "thaumaturge:raw_cinnabar")
            .prefixes(TagPrefix.RAW_BLOCK)
            .oreBlocksFrom("thaumaturge:block/ore_cinnabar_overlay")
            .existingItem(TagPrefix.ORE, "thaumaturge:ore_cinnabar")
            .existingItem(TagPrefix.DEEPSLATE_ORE, "thaumaturge:deepslate_ore_cinnabar")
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

    private static Material.Builder thaumaturgeMetal(String name, int color, String item, String block) {
        return modMetal(name, color, MaterialGroups.THAUMATURGE, "thaumaturge:item/ingot_" + item)
                .existingItem(TagPrefix.INGOT, "thaumaturge:ingot_" + item)
                .existingItem(TagPrefix.NUGGET, "thaumaturge:nugget_" + item)
                .existingItem(TagPrefix.PLATE, "thaumaturge:plate_" + item)
                .existingItem(TagPrefix.BLOCK, "thaumaturge:metal_" + block)
                .machineMade(TagPrefix.PLATE);
    }

    private static Material.Builder kenergy(String name, int color) {
        Material.Builder builder = modMetal(name, color, MaterialGroups.KENERGY_ENGINEERING, "kenergyengineering:item/material/ingot/" + name + "_ingot");
        for (TagPrefix prefix : List.of(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)) {
            builder.existingItem(prefix, "kenergyengineering:" + name + "_" + prefix.getId().getPath());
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

    private static Material.Builder oritechMetal(String name, int color) {
        return modMetal(name, color, MaterialGroups.ORITECH, "oritech:item/" + name + "_ingot")
                .existingItem(TagPrefix.INGOT, "oritech:" + name + "_ingot");
    }

    private static Material.Builder exuMetal(String name, int color) {
        return exuMetal(name, color, "excessive_utilities:" + name + "_ingot");
    }

    private static Material.Builder exuMetal(String name, int color, String ingot) {
        return modMetal(name, color, MaterialGroups.EXCESSIVE_UTILITIES, ingot.replace(":", ":item/"))
                .existingItem(TagPrefix.INGOT, ingot);
    }

    private static Material.Builder chemical(String name, int color) {
        return Material.builder(name)
                .color(color)
                .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST);
    }

    private static Material.Builder vanillaDust(String name, int color) {
        return Material.builder(name)
                .color(color)
                .group(MaterialGroups.VANILLA)
                .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST)
                .displayItem("minecraft:" + name)
                .paletteTexture("minecraft:block/" + name)
                .noSingularity();
    }

    private static Material.Builder nuclearMetal(String name, int color, MaterialGroup group, String texture) {
        return modMetal(name, color, group, texture)
                .restyleExisting(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST);
    }

    private static Material.Builder modMetal(String name, int color, MaterialGroup group, String texture) {
        return Material.builder(name)
                .color(color)
                .iconSet(IconSet.METALLIC)
                .group(group)
                .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE, TagPrefix.BLOCK)
                .paletteTexture(texture);
    }

    private static Material.Builder nuclearGem(String name, int color, MaterialGroup group, String texture) {
        return modGem(name, color, group, texture)
                .restyleExisting(TagPrefix.DUST);
    }

    private static Material.Builder modGem(String name, int color, MaterialGroup group, String texture) {
        return Material.builder(name)
                .color(color)
                .iconSet(IconSet.METALLIC)
                .group(group)
                .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST,
                        TagPrefix.PLATE, TagPrefix.GEAR, TagPrefix.ROD, TagPrefix.WIRE)
                .paletteTexture(texture);
    }

    private static Material.Builder nuclearDust(String name, int color, MaterialGroup group, String texture) {
        return modDust(name, color, group, texture)
                .restyleExisting(TagPrefix.DUST);
    }

    private static Material.Builder modDust(String name, int color, MaterialGroup group, String texture) {
        return Material.builder(name)
                .color(color)
                .group(group)
                .prefixes(TagPrefix.DUST, TagPrefix.SMALL_DUST, TagPrefix.TINY_DUST)
                .paletteTexture(texture);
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
