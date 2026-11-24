package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.api.tag.TagPrefix;

public final class Materials {
    public static final Material TIN = Material.builder("tin")
            .color(0xDCDCE6)
            .iconSet(IconSet.METALLIC)
            .prefixes(TagPrefix.INGOT, TagPrefix.NUGGET, TagPrefix.DUST, TagPrefix.BLOCK)
            .flags(MaterialFlags.HAS_DESCRIPTION)
            .build();

    private Materials() {
    }

    public static void init() {
    }
}
