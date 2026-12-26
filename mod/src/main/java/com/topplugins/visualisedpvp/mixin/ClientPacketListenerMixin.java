package com.topplugins.visualisedpvp.mixin;

import com.topplugins.visualisedpvp.Combat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    /** Only reads the packet, to count totem pops. */
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void visualisedPvp$countPop(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        // The first call is on the network thread; count only the main thread one.
        if (client.isSameThread() && client.level != null && packet.getEventId() == 35) {
            Combat.totemPopped(client, packet.getEntity(client.level));
        }
    }
}
