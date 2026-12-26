package com.topplugins.visualisedpvp.test;

import com.topplugins.visualisedpvp.HudEditorScreen;
import com.topplugins.visualisedpvp.MenuScreen;
import com.topplugins.visualisedpvp.Modules;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Starts a world, turns features on and takes screenshots of each screen. */
public class PreviewTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("item replace entity @a armor.head with netherite_helmet");
            world.getServer().runCommand("item replace entity @a armor.chest with netherite_chestplate");
            world.getServer().runCommand("item replace entity @a weapon.mainhand with totem_of_undying");
            world.getServer().runCommand("item replace entity @a weapon.offhand with shield");
            world.getServer().runCommand("effect give @a speed 90 1");
            context.runOnClient(client -> {
                Modules.ITEMS.setEnabled(true);
                Modules.SHIELD.setEnabled(true);
                Modules.CROSSHAIR.setEnabled(true);
                Modules.FIRE.setEnabled(true);
            });
            context.waitTicks(40);
            context.takeScreenshot("1-hud");
            context.setScreen(MenuScreen::new);
            context.waitTicks(5);
            context.takeScreenshot("2-menu");
            context.setScreen(() -> new MenuScreen().show(Modules.KEYS));
            context.waitTicks(5);
            context.takeScreenshot("3-settings");
            context.setScreen(HudEditorScreen::new);
            context.waitTicks(5);
            context.takeScreenshot("4-hud-editor");
            context.setScreen(() -> null);
            world.getServer().runCommand("gamemode survival @a");
            world.getServer().runCommand("setblock ~ ~ ~ fire");
            context.waitTicks(10);
            context.takeScreenshot("5-fire");
        }
    }
}
