package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;

public final class MaterialFlags {
    /**
     * Shows "material.&lt;namespace&gt;.&lt;name&gt;.description" in the tooltip when the language has it.
     */
    public static final MaterialFlag HAS_DESCRIPTION = MaterialFlag.create(UniMats.id("has_description"));
    /**
     * Storage blocks of this material can be used as a Nether portal frame.
     */
    public static final MaterialFlag PORTAL_FRAME = MaterialFlag.create(UniMats.id("portal_frame"));
    /**
     * The storage block emits a redstone signal of 15.
     */
    public static final MaterialFlag REDSTONE_SOURCE = MaterialFlag.create(UniMats.id("redstone_source"));
    /**
     * The storage block emits light level 15.
     */
    public static final MaterialFlag LIGHT_SOURCE = MaterialFlag.create(UniMats.id("light_source"));
    /**
     * The storage block uses the netherite block sounds.
     */
    public static final MaterialFlag NETHERITE_SOUND = MaterialFlag.create(UniMats.id("netherite_sound"));
    /**
     * Items made by Universal Materials have the enchantment glint.
     */
    public static final MaterialFlag GLINT = MaterialFlag.create(UniMats.id("glint"));
    /**
     * No nugget, ingot and storage block conversion recipes are made, e.g. for Excessive Utilities' unstable ingot.
     */
    public static final MaterialFlag NO_COMPRESSION_RECIPES = MaterialFlag.create(UniMats.id("no_compression_recipes"));

    private MaterialFlags() {
    }

    public static void init() {
    }
}
