package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public interface MaterialHolder {
    Material getMaterial();

    TagPrefix getPrefix();

    default MutableComponent getMaterialName() {
        return Component.translatable(getPrefix().getTranslationKey(), Component.translatable(getMaterial().getTranslationKey()));
    }
}
