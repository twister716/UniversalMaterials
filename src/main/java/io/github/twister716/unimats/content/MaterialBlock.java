package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MaterialBlock extends Block implements MaterialHolder {
    private final Material material;
    private final TagPrefix prefix;

    public MaterialBlock(Material material, TagPrefix prefix, Properties properties) {
        super(properties);
        this.material = material;
        this.prefix = prefix;
    }

    @Override
    public MutableComponent getName() {
        return getMaterialName();
    }

    //? if neoforge {
    @Override
    public boolean isPortalFrame(BlockState state, BlockGetter level, BlockPos pos) {
        return material.hasFlag(MaterialFlags.PORTAL_FRAME) || super.isPortalFrame(state, level, pos);
    }
    //?}

    @Override
    public Material getMaterial() {
        return material;
    }

    @Override
    public TagPrefix getPrefix() {
        return prefix;
    }
}
