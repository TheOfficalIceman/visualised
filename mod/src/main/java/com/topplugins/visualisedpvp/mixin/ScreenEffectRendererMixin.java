package com.topplugins.visualisedpvp.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.topplugins.visualisedpvp.Modules;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void visualisedPvp$fire(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite,
            CallbackInfo ci) {
        if (Modules.FIRE.enabled() && Modules.FIRE.flag("hide")) {
            ci.cancel();
            return;
        }
        pose.pushPose();
        if (Modules.FIRE.enabled()) pose.translate(0, -(float) Modules.FIRE.get("lower"), 0);
    }

    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void visualisedPvp$fireEnd(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite,
            CallbackInfo ci) {
        pose.popPose();
    }
}
