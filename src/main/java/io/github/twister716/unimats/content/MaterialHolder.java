package io.github.twister716.unimats.content;

import io.github.twister716.unimats.api.material.Material;
import io.github.twister716.unimats.api.tag.TagPrefix;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public interface MaterialHolder {
    Material getMaterial();

    TagPrefix getPrefix();

    /**
     * Uses "tagprefix.&lt;namespace&gt;.&lt;prefix&gt;.&lt;material&gt;" when the current language has it,
     * so a language can name a single material and form freely (e.g. "残響のプレート").
     */
    default MutableComponent getMaterialName() {
        Component material = Component.translatable(getMaterial().getTranslationKey());
        String specific = getPrefix().getTranslationKey() + "." + getMaterial().getName();
        MutableComponent name = Language.getInstance().has(specific)
                ? Component.translatable(specific, material)
                : Component.translatable(getPrefix().getTranslationKey(), material);
        NameStyles.of(getMaterial()).ifPresent(name::withStyle);
        return name;
    }
}
