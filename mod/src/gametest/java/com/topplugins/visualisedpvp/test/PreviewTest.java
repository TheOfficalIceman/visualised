package com.topplugins.visualisedpvp.test;

import com.topplugins.visualisedpvp.HudEditorScreen;
import com.topplugins.visualisedpvp.MenuScreen;
import com.topplugins.visualisedpvp.Modules;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Starts the game and screenshots the menus. It does not enter a world, which times out on
 * GitHub's runners, so the HUD and in-world features need checking by hand.
 */
public class PreviewTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitTicks(20);
        // This mixin target normally loads on joining a world; load it now so a bad hook fails the run.
        try {
            Class.forName("net.minecraft.client.multiplayer.ClientPacketListener");
        } catch (ClassNotFoundException ex) {
            throw new AssertionError(ex);
        }
        context.takeScreenshot("1-title");
        context.setScreen(MenuScreen::new);
        context.waitTicks(10);
        context.takeScreenshot("2-menu");
        context.setScreen(() -> new MenuScreen().show(Modules.KEYS));
        context.waitTicks(10);
        context.takeScreenshot("3-settings");
        context.setScreen(() -> new MenuScreen().show(Modules.ITEMS));
        context.waitTicks(10);
        context.takeScreenshot("4-item-size");
        context.setScreen(HudEditorScreen::new);
        context.waitTicks(10);
        context.takeScreenshot("5-hud-editor");
        context.setScreen(() -> new MenuScreen().show(Modules.THEME));
        context.waitTicks(10);
        context.takeScreenshot("6-menu-style");
        context.runOnClient(client -> {
            Modules.THEME.set("accent", 1);
            Modules.THEME.set("columns", 3);
        });
        context.setScreen(MenuScreen::new);
        context.waitTicks(10);
        context.takeScreenshot("7-ominous-theme");
        context.setScreen(() -> new MenuScreen().show(Modules.ANIM_TOTEM));
        context.waitTicks(20);
        context.takeScreenshot("8-animations");
        context.setScreen(TitleScreen::new);
    }
}
