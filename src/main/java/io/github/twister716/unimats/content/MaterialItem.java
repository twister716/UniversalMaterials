package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import io.github.twister716.unimats.client.MaterialTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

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
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        MaterialTooltip.append(getMaterial(), lines);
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
