package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.material.MaterialFlags;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
    protected boolean isSignalSource(BlockState state) {
        return emitsRedstone();
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return emitsRedstone() ? 15 : 0;
    }

    private boolean emitsRedstone() {
        return prefix == TagPrefix.BLOCK && material.hasFlag(MaterialFlags.REDSTONE_SOURCE);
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
