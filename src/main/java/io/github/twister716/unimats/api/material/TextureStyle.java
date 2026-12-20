package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Special ways to draw generated textures, used instead of the plain palette coloring.
 */
public record TextureStyle(Type type, @Nullable ResourceLocation pattern) {
    public enum Type {
        FRAMED,
        SOFT_FRAMED,
        OUTLINED,
        PATTERNED,
        GLITCH,
        CRYSTAL
    }

    /**
     * Copies the outline and inner frame of the palette texture ring by ring.
     */
    public static TextureStyle framed() {
        return new TextureStyle(Type.FRAMED, null);
    }

    /**
     * Like {@link #framed()}, with a quieter inside and thin parts drawn in the frame color.
     */
    public static TextureStyle softFramed() {
        return new TextureStyle(Type.SOFT_FRAMED, null);
    }

    /**
     * Adds the palette's outer outline outside the shape and keeps the inside flat with a soft shadow.
     */
    public static TextureStyle outlined() {
        return new TextureStyle(Type.OUTLINED, null);
    }

    /**
     * Fills the shape with another texture, e.g. "minecraft:block/bedrock", and takes the outline from the palette.
     */
    public static TextureStyle patterned(String texture) {
        return new TextureStyle(Type.PATTERNED, UniMats.parse(texture));
    }

    /**
     * Paints the shape with the palette's pale colors and puts its saturated colors on the lower-right edges, like ice or glass.
     */
    public static TextureStyle crystal() {
        return new TextureStyle(Type.CRYSTAL, null);
    }

    /**
     * Draws a white wireframe that glitches, like Excessive Utilities' unstable ingot.
     */
    public static TextureStyle glitch() {
        return new TextureStyle(Type.GLITCH, null);
    }
}
