package io.github.twister716.unimats.mixin.compat;

import io.github.twister716.unimats.UniMats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.jykito.industrialcore.item.custom.MinerLensItem", remap = false)
public abstract class VoltexMinerLensMixin {
    @Inject(method = "priorityRank", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void unimats$preferUniMatsOres(String namespace, CallbackInfoReturnable<Integer> cir) {
        if (UniMats.MOD_ID.equals(namespace)) {
            cir.setReturnValue(-1);
        }
    }
}
