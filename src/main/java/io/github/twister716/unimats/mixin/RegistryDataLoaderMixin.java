package io.github.twister716.unimats.mixin;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.twister716.unimats.worldgen.OreFeatureRewriter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RegistryDataLoader.class)
public abstract class RegistryDataLoaderMixin {
    @ModifyExpressionValue(method = "loadElementFromResource",
            at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonParser;parseReader(Ljava/io/Reader;)Lcom/google/gson/JsonElement;"))
    private static JsonElement unimats$rewriteOreFeatures(JsonElement json, @Local(argsOnly = true) ResourceKey<?> key) {
        if (key.registry().equals(Registries.CONFIGURED_FEATURE.location())) {
            return OreFeatureRewriter.rewrite(key.location(), json);
        }
        if (key.registry().equals(Registries.PLACED_FEATURE.location())) {
            return OreFeatureRewriter.rewritePlaced(key.location(), json);
        }
        return json;
    }

    @Inject(method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/core/RegistryAccess;Ljava/util/List;)Lnet/minecraft/core/RegistryAccess$Frozen;",
            at = @At("RETURN"))
    private static void unimats$logRewrites(CallbackInfoReturnable<RegistryAccess.Frozen> cir) {
        OreFeatureRewriter.logResults();
    }
}
