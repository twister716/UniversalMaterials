package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;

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

    @Override
    public Material getMaterial() {
        return material;
    }

    @Override
    public TagPrefix getPrefix() {
        return prefix;
    }
}
