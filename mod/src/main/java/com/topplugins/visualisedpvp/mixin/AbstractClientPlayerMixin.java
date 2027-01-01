package com.topplugins.visualisedpvp.mixin;

import com.topplugins.visualisedpvp.VisualisedPvp;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    private static final ClientAsset.Texture CRYVUX_CAPE =
            new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("visualised_pvp", "cape/cryvux"));

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void visualisedPvp$cryvuxCape(CallbackInfoReturnable<PlayerSkin> cir) {
        if (VisualisedPvp.config != null && VisualisedPvp.config.cryvuxCape
                && ((AbstractClientPlayer) (Object) this) instanceof LocalPlayer) {
            PlayerSkin original = cir.getReturnValue();
            if (original != null) {
                cir.setReturnValue(new PlayerSkin(original.body(), CRYVUX_CAPE, original.elytra(),
                        original.model(), original.secure()));
            }
        }
    }
}
