package io.github.twister716.unimats.mixin.client;

import io.github.twister716.unimats.client.SectionHeaderRenderer;
import io.github.twister716.unimats.content.SectionMarkers;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;

    @Inject(method = "renderTooltip", at = @At("HEAD"))
    private void unimats$renderSectionTooltip(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        SectionHeaderRenderer.renderTooltip(graphics, screen.getMenu().slots, leftPos, topPos, mouseX, mouseY);
    }

    @Inject(method = "renderSlot", at = @At("HEAD"), cancellable = true)
    private void unimats$renderSectionMarker(GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        if (SectionHeaderRenderer.renderSlot(graphics, slot)) {
            ci.cancel();
        }
    }

    @Inject(method = "isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z", at = @At("HEAD"), cancellable = true)
    private void unimats$ignoreSectionMarker(Slot slot, double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (SectionMarkers.isMarker(slot.getItem())) {
            cir.setReturnValue(false);
        }
    }
}
