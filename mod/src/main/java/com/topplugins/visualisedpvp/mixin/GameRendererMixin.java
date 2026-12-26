package com.topplugins.visualisedpvp.mixin;

import com.topplugins.visualisedpvp.Modules;
import com.topplugins.visualisedpvp.Zoom;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void visualisedPvp$noHurt(CallbackInfo ci) {
        if (Modules.NO_HURT.enabled()) ci.cancel();
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void visualisedPvp$noBob(CallbackInfo ci) {
        if (Modules.NO_BOB.enabled()) ci.cancel();
    }

    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void visualisedPvp$noTotem(ItemStack stack, CallbackInfo ci) {
        if (Modules.NO_TOTEM.enabled() && stack.is(Items.TOTEM_OF_UNDYING)) ci.cancel();
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void visualisedPvp$zoom(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(Zoom.apply(cir.getReturnValue()));
    }
}
