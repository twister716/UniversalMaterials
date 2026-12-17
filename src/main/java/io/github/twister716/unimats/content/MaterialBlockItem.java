package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class MaterialBlockItem extends BlockItem implements MaterialHolder {
    private final MaterialBlock block;

    public MaterialBlockItem(MaterialBlock block, Properties properties) {
        super(block, properties);
        this.block = block;
    }

    @Override
    public Component getName(ItemStack stack) {
        return getMaterialName();
    }

    @Override
    public Material getMaterial() {
        return block.getMaterial();
    }

    @Override
    public TagPrefix getPrefix() {
        return block.getPrefix();
    }
}
