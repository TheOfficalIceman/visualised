package com.topplugins.visualisedpvp.mixin;

import com.topplugins.visualisedpvp.VisualisedPvp;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    private static final ResourceLocation CRYVUX_CAPE =
            ResourceLocation.fromNamespaceAndPath("visualised_pvp", "textures/cape/cryvux.png");

    @Inject(method = "getCloakTextureLocation", at = @At("RETURN"), cancellable = true)
    private void visualisedPvp$cryvuxCape(CallbackInfoReturnable<ResourceLocation> cir) {
        if (VisualisedPvp.config != null && VisualisedPvp.config.cryvuxCape) {
            cir.setReturnValue(CRYVUX_CAPE);
        }
    }
}
