package io.github.twister716.unimats.api.material;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * An ore pattern taken from another mod's ore texture.
 *
 * @param texture the other mod's ore block texture, e.g. "silentgear:block/crimson_iron_ore"
 * @param ground  the vanilla texture file it was drawn on, e.g. "minecraft:textures/block/netherrack.png",
 *                or null if the texture is already a transparent overlay
 */
public record OreOverlay(ResourceLocation texture, @Nullable ResourceLocation ground) {
}
