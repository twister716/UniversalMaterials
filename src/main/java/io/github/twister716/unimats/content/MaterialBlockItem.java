package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.MaterialTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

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
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        MaterialTooltip.append(getMaterial(), lines);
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
