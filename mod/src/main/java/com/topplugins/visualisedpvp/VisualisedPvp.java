package com.topplugins.visualisedpvp;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public final class VisualisedPvp implements ClientModInitializer {
    public static final String CREDIT = "By TopPlugins - CryVux";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("visualised_pvp").resolve("config.json");
    public static Config config = Config.defaults();
    private static boolean sprintHeld;
    private static boolean sneakHeld;
    private static boolean wasDead;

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

        KeyMapping copy = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.visualised_pvp.copy", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) Combat.attack(Minecraft.getInstance(), entity);
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tickExtras(client);
            while (copy.consumeClick()) {
                if (client.player != null && Modules.COPY_COORDS.enabled()) {
                    String at = client.player.getBlockX() + " " + client.player.getBlockY() + " " + client.player.getBlockZ();
                    client.keyboardHandler.setClipboard(at);
                    client.player.displayClientMessage(Component.literal("Copied " + at), true);
                }
            }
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

        hideable(VanillaHudElements.MISC_OVERLAYS, Modules.NO_OVERLAYS);
        hideable(VanillaHudElements.BOSS_BAR, Modules.NO_BOSSBAR);
        hideable(VanillaHudElements.SCOREBOARD, Modules.NO_SCOREBOARD);
        hideable(VanillaHudElements.STATUS_EFFECTS, Modules.NO_EFFECT_ICONS);
        hideable(VanillaHudElements.TITLE_AND_SUBTITLE, Modules.NO_TITLES);
        hideable(VanillaHudElements.OVERLAY_MESSAGE, Modules.NO_ACTIONBAR);
        hideable(VanillaHudElements.HELD_ITEM_TOOLTIP, Modules.NO_HELD_NAME);
        hideable(VanillaHudElements.SUBTITLES, Modules.NO_SUBTITLES);

        // HUD frames use the theme colour before any menu has been opened.
        ClientTickEvents.END_CLIENT_TICK.register(client -> Draw.theme());

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                long shown = System.currentTimeMillis();
                ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> {
                    boolean moving = Anim.on(Modules.ANIM_GUI) && Modules.ANIM_GUI.flag("title");
                    float in = moving ? Anim.back(Anim.since(shown, .6f)) : 1;
                    graphics.pose().pushMatrix();
                    graphics.pose().translate((1 - in) * -140, 0);
                    Draw.logo(graphics, 4, 4, 24);
                    Draw.text(graphics, client.font, "Visualised PvP", 32, 7, Draw.TEXT, true);
                    Draw.text(graphics, client.font, CREDIT, 32, 18,
                            moving ? Anim.mix(Draw.ACCENT, Draw.BRIGHT, Anim.wave(3) * .5f + .5f) : Draw.ACCENT, true);
                    graphics.pose().popMatrix();
                });
            }
        });
    }

    private static void hideable(Identifier element, Module module) {
        HudElementRegistry.replaceElement(element, vanilla -> (graphics, delta) -> {
            if (!module.enabled()) vanilla.render(graphics, delta);
        });
    }

    private static void tickExtras(Minecraft client) {
        Combat.tick(client);
        boolean sneak = client.player != null && Modules.SNEAK.enabled() && !client.options.toggleCrouch().get()
                && client.screen == null;
        if (sneak) client.options.keyShift.setDown(true);
        else if (sneakHeld) client.options.keyShift.setDown(false);
        sneakHeld = sneak;

        if (client.level != null && Modules.CLEAR_WEATHER.enabled()) {
            client.level.setRainLevel(0);
            client.level.setThunderLevel(0);
        }

        boolean dead = client.player != null && client.player.isDeadOrDying();
        if (dead && !wasDead && Modules.DEATH_MESSAGE.enabled()) {
            client.player.displayClientMessage(Component.literal("You died at " + client.player.getBlockX() + " "
                    + client.player.getBlockY() + " " + client.player.getBlockZ()), false);
        }
        wasDead = dead;
    }
}
