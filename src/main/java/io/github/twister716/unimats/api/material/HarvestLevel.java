package io.github.twister716.unimats.api.material;

/**
 * The tool tier needed to mine the blocks of a material (ores, raw blocks and storage blocks).
 */
public enum HarvestLevel {
    STONE("needs_stone_tool"),
    IRON("needs_iron_tool"),
    DIAMOND("needs_diamond_tool");

    private final String tag;

    HarvestLevel(String tag) {
        this.tag = tag;
    }

    public String getTag() {
        return tag;
    }
}
