package com.topplugins.visualisedpvp.test.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Test only: GitHub's runners need longer than the framework's 1200 ticks to load a world. */
@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.gametest.util.ClientGameTestImpl", remap = false)
public class LoadTimeoutMixin {
    @ModifyConstant(method = "waitForWorldLoad", constant = @Constant(intValue = 1200), remap = false)
    private static int visualisedPvp$longerLoad(int ticks) {
        return 24000;
    }
}
