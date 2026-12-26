package com.topplugins.visualisedpvp;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class VisualisedPvp implements ClientModInitializer {
    public static final String CREDIT = "By TopPlugins - CryVux";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("visualised_pvp").resolve("config.json");
    public static Config config = Config.defaults();
    private static boolean sprintHeld;

    public static void save() {
        config.save(FILE);
    }

    @Override
    public void onInitializeClient() {
        config = Config.load(FILE);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("visualised_pvp", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.visualised_pvp.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        Zoom.key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.visualised_pvp.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
            boolean sprint = client.player != null && Modules.SPRINT.enabled() && !client.options.toggleSprint().get();
            if (sprint) client.options.keySprint.setDown(true);
            else if (sprintHeld) client.options.keySprint.setDown(false);
            sprintHeld = sprint;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visualised_pvp", "hud"),
                (graphics, delta) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!(client.screen instanceof HudEditorScreen)) Hud.render(graphics, client);
                });
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
            if (Modules.CROSSHAIR.enabled() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                Hud.crosshair(graphics);
            } else {
                vanilla.render(graphics, delta);
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) ->
                        graphics.drawString(client.font, CREDIT, 2, height - 20, 0xFF36C5CE, true));
            }
        });
    }
}
