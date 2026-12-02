package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.MaterialGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class GroupSingularityItem extends Item {
    private final MaterialGroup group;

    public GroupSingularityItem(MaterialGroup group, Properties properties) {
        super(properties);
        this.group = group;
    }

    public MaterialGroup getGroup() {
        return group;
    }

    @Override
    public Component getName(ItemStack stack) {
        return group.isModGroup()
                ? Component.translatable("item.unimats.mod_singularity", group.getDisplayName())
                : super.getName(stack);
    }
}
