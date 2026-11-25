package io.github.twister716.unimats.api.tag;

/**
 * Textures read from another mod at runtime. If the mod has its own texture for a material
 * (e.g. "item/clump_%s" for "item/clump_tin"), that texture is used as is. Otherwise the texture
 * of {@code templateMaterial} is desaturated and colored with the material color.
 * With {@code keepGrayPixels}, pixels that are already gray (like dirt) keep their original color.
 */
public record ExternalTexture(String modId, String materialPattern, String templateMaterial, boolean keepGrayPixels) {
}
