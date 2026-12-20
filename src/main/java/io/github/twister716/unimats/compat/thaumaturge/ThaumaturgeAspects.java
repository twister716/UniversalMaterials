package io.github.twister716.unimats.compat.thaumaturge;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

final class ThaumaturgeAspects {
    private static final Map<String, String> ASPECTS = new HashMap<>();

    static {
        put("=terra:5 perditio:1", "stone");
        put("=terra:5 tenebrae:2 ordo:1", "deepslate");
        put("=terra:5 ignis:2", "netherrack");
        put("=terra:5 tenebrae:5", "end_stone");
        put("=terra:5 ignis:5 tenebrae:5", "obsidian");
        put("=gelum:10 ordo:5", "blue_ice");
        put("=potentia:10 ignis:10", "coal", "charcoal");
        put("=potentia:10", "redstone");
        put("=sensus:5 lux:10", "glowstone");
        put("=alienis:10 motus:15", "ender_pearl");
        put("=sensus:10 alienis:5 tenebrae:5", "echo");

        put("vitreus", "tin");
        put("ordo", "nickel", "lead", "invar", "boron", "hafnium", "stainless_steel", "zirconium", "zircaloy", "constantan",
                "cobalt", "molybdenum", "yttrium", "zirconium_molybdenum", "zirconia");
        put("desiderium", "silver", "platinum", "palladium", "chromium", "iridium", "osmiridium", "lead_platinum", "tin_silver",
                "shibuichi", "energetic_silver");
        put("potentia", "uranium", "thorium", "lithium", "electrum", "signalum", "conductive_alloy", "redstone_alloy", "voltex",
                "powered_tin", "energite", "lithium_manganese_dioxide", "fluxite", "aluminum", "azure_electrum", "litherite",
                "ionite", "fluix", "restonia_crystal", "radium");
        put("praemunio", "steel", "titanium", "osmium", "hardened_steel", "hastelloy", "hsla_steel", "super_alloy", "extreme",
                "tough", "sic_sic_cmc", "silicon_carbide", "carbon_composite", "adamant", "duratium", "tyrian_steel",
                "crimson_steel", "crude_steel", "construction_alloy", "slatesteel", "refined_obsidian", "ferroboron",
                "bedrockium", "beryllium", "nichrome", "boron_nitride", "kyronite", "aethium");
        put("instrumentum", "bronze", "zinc", "tungsten_carbide", "brass", "manganese", "hard_carbon");
        put("ignis", "tungsten", "magnesium", "blaze_gold", "crimson_iron", "energetic_alloy", "hellforged", "demon_metal",
                "blaze_cube", "erodium", "thermoconducting", "potassium", "sodium");
        put("lux", "lumium", "refined_glowstone", "vivid_alloy", "palis_crystal", "starlight");
        put("alienis", "enderium", "end_steel", "pulsating_alloy", "azure_silver", "melodic_alloy", "xerothium");
        put("tenebrae", "dark_steel", "graphite", "black_quartz");
        put("spiritus", "soularium");
        put("praecantatio", "enchanted_metal", "stellar_alloy", "infinity", "crystal_matrix", "crystal", "nanorite");
        put("mortuus", "plutonium", "evil_infused_iron", "polonium");
        put("herba", "chlorium", "emeradic_crystal");
        put("victus", "mushrium", "biosteel", "crystalline_pink_slime");
        put("vacuos", "neutronium", "void_crystal");
        put("vitium", "semistable");
        put("motus", "neodymium", "samarium", "dysprosium", "gadolinium", "holmium", "terbium", "erbium", "ytterbium",
                "vibrant_alloy", "pladium");
        put("gelum", "magnesium_diboride", "niobium_tin", "niobium_titanium", "niobium");
        put("desiderium", "diamatine_crystal", "crystalline_alloy");
        put("terra", "enori_crystal", "certus_quartz", "carobbiite", "fluorite", "rhodochrosite", "villiaumite", "boron_arsenide",
                "strontium", "barium", "calcium", "bort", "silicon");
        put("permutatio", "cobalt_oxide", "iridium_oxide", "manganese_oxide", "manganese_dioxide", "nickel_oxide",
                "ruthenium_oxide", "tin_oxide");

        put("potentia praecantatio", "empowered_restonia_crystal");
        put("lux praecantatio", "empowered_palis_crystal");
        put("desiderium praecantatio", "empowered_diamatine_crystal");
        put("vacuos praecantatio", "empowered_void_crystal");
        put("herba praecantatio", "empowered_emeradic_crystal");
        put("terra praecantatio", "empowered_enori_crystal");

        put("=ignis:5 alkimia:5", "sulfur");
        put("=aqua:5 ordo:5", "salt");
        put("=ignis:5 potentia:5", "saltpeter");
        put("=terra:5 alienis:5", "sky_stone");
        put("=mortuus:5 alkimia:5", "arsenic");
        put("=terra:5 ordo:5", "barite");
        put("=metallum:5 permutatio:5", "bismuth");
        put("=terra:5 motus:5", "dysprholminite");
        put("=terra:5 desiderium:5", "nichromite");
        put("=aer:5 alkimia:5", "iodine");
        put("=metallum:10 mortuus:5 alkimia:5", "cinnabar");

        put("praecantatio", "thaumium");
        put("vacuos", "void_metal");
        put("=vinculum:10 vitreus:10", "amber");
    }

    private ThaumaturgeAspects() {
    }

    private static void put(String aspects, String... materials) {
        for (String material : materials) {
            ASPECTS.put(material, aspects);
        }
    }

    @Nullable
    static String of(String material) {
        return ASPECTS.get(material);
    }
}
