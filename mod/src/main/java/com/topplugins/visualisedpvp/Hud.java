package com.topplugins.visualisedpvp;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class Hud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    private Hud() {}

    static void render(GuiGraphics graphics, Minecraft client) {
        if (client.player == null || client.options.hideGui) return;
        trackClicks(client);
        for (Map.Entry<String, Config.Element> entry : VisualisedPvp.config.hud.entrySet()) {
            Config.Element e = entry.getValue();
            if (!e.enabled) continue;
            graphics.drawString(client.font, text(entry.getKey(), client), e.x, e.y, 0xFFF1F3F7, true);
        }
    }

    /** Sampled once per frame, so clicks shorter than a frame can be missed. */
    private static void trackClicks(Minecraft client) {
        long now = System.currentTimeMillis();
        boolean down = client.screen == null && client.mouseHandler.isLeftPressed();
        if (down && !wasDown) CLICKS.addLast(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.removeFirst();
    }

    static String text(String id, Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return id;
        return switch (id) {
            case "fps" -> "FPS " + client.getFps();
            case "cps" -> "CPS " + CLICKS.size();
            case "ping" -> {
                PlayerInfo info = client.getConnection() == null ? null
                        : client.getConnection().getPlayerInfo(player.getUUID());
                yield info == null ? "Ping -" : "Ping " + info.getLatency() + " ms";
            }
            case "coords" -> "XYZ " + player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ();
            case "direction" -> "Facing " + player.getDirection().getName();
            case "clock" -> LocalTime.now().format(CLOCK);
            case "totems" -> {
                int count = 0;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack stack = player.getInventory().getItem(i);
                    if (stack.is(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
                }
                yield "Totems held " + count;
            }
            default -> id;
        };
    }
}
