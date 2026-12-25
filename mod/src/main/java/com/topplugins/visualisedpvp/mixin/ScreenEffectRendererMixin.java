package com.topplugins.visualisedpvp.mixin;

import com.topplugins.visualisedpvp.VisualisedPvp;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void visualisedPvp$hideFire(CallbackInfo ci) {
        if (VisualisedPvp.config.hideFire) ci.cancel();
    }
}
