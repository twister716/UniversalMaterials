package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class MaterialItem extends Item implements MaterialHolder {
    private final Material material;
    private final TagPrefix prefix;

    public MaterialItem(Material material, TagPrefix prefix, Properties properties) {
        super(properties);
        this.material = material;
        this.prefix = prefix;
    }

    @Override
    public Component getName(ItemStack stack) {
        return getMaterialName();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return material.hasFlag(MaterialFlags.GLINT) || super.isFoil(stack);
    }

    @Override
    public Material getMaterial() {
        return material;
    }

    @Override
    public TagPrefix getPrefix() {
        return prefix;
    }
}
