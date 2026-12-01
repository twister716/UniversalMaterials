package io.github.twister716.unimats.api.material;

import net.minecraft.resources.ResourceLocation;

/**
 * An ore pattern taken from another mod's ore texture.
 *
 * @param texture the other mod's ore block texture, e.g. "silentgear:block/crimson_iron_ore"
 * @param ground  the vanilla texture file it was drawn on, e.g. "minecraft:textures/block/netherrack.png"
 */
public record OreOverlay(ResourceLocation texture, ResourceLocation ground) {
}
