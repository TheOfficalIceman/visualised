package com.topplugins.visualisedpvp.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.topplugins.visualisedpvp.ItemTweaks;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void visualisedPvp$size(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose,
            SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.pushPose();
        if (context.firstPerson()) {
            ItemTweaks.apply(pose, stack);
            ItemTweaks.animate(pose, stack, entity, context);
        }
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void visualisedPvp$sizeEnd(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose,
            SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
