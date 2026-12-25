package com.topplugins.visualisedpvp;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visualised_pvp", "hud"),
                (graphics, delta) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!(client.screen instanceof MenuScreen)) Hud.render(graphics, client);
                });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) ->
                        graphics.drawString(client.font, CREDIT, 2, height - 20, 0xFF36C5CE, true));
            }
        });
    }
}
