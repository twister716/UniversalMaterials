package io.github.twister716.unimats.mixin;

import io.github.twister716.unimats.api.tag.CommonTags;
import io.github.twister716.unimats.unification.LoadedItemTags;
import io.github.twister716.unimats.unification.TagCopier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(TagLoader.class)
public abstract class TagLoaderMixin {
    @Shadow
    @Final
    private String directory;

    @Inject(method = "load", at = @At("RETURN"))
    private void unimats$copyTags(ResourceManager resourceManager, CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> cir) {
        TagCopier.copy(directory, cir.getReturnValue());
        if (directory.equals(CommonTags.ITEM_TAG_DIR)) {
            LoadedItemTags.capture(cir.getReturnValue());
        }
    }
}
