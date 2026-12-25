package com.topplugins.visualisedpvp;

import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Toggle panel plus drag-and-drop HUD editor. */
final class MenuScreen extends Screen {
    private static final int PANEL_W = 150;
    private static final int ROW = 18;
    private Config.Element dragged;
    private int grabX;
    private int grabY;

    MenuScreen() {
        super(Component.literal("Visualised PvP"));
    }

    private int left() {
        return width - PANEL_W - 10;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left();
        int rows = VisualisedPvp.config.hud.size() + 1;
        g.fill(x, 10, x + PANEL_W, 34 + rows * ROW + 14, 0xF0191D25);
        g.drawString(font, "Visualised PvP", x + 8, 18, 0xFF36C5CE, false);

        int y = 34;
        for (Map.Entry<String, Config.Element> entry : VisualisedPvp.config.hud.entrySet()) {
            row(g, entry.getKey(), entry.getValue().enabled, x, y, mouseX, mouseY);
            y += ROW;
        }
        row(g, "hide fire", VisualisedPvp.config.hideFire, x, y, mouseX, mouseY);
        g.drawString(font, VisualisedPvp.CREDIT, x + 8, y + ROW + 2, 0xFF929BAA, false);

        for (Map.Entry<String, Config.Element> entry : VisualisedPvp.config.hud.entrySet()) {
            Config.Element e = entry.getValue();
            if (e.enabled) g.drawString(font, Hud.text(entry.getKey(), minecraft), e.x, e.y, 0xFF548BFF, true);
        }
        super.render(g, mouseX, mouseY, delta);
    }

    private void row(GuiGraphics g, String label, boolean on, int x, int y, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX < x + PANEL_W && mouseY >= y && mouseY < y + ROW;
        g.fill(x + 4, y + 1, x + PANEL_W - 4, y + ROW - 1, hover ? 0xFF303846 : 0xFF202631);
        g.drawString(font, label, x + 10, y + 5, 0xFFF1F3F7, false);
        g.drawString(font, on ? "ON" : "OFF", x + PANEL_W - 28, y + 5, on ? 0xFF36C5CE : 0xFF555D69, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        if (mx >= left() && mx < left() + PANEL_W && my >= 34) {
            int index = (int) ((my - 34) / ROW);
            int i = 0;
            for (Config.Element e : VisualisedPvp.config.hud.values()) {
                if (i++ == index) {
                    e.enabled = !e.enabled;
                    return true;
                }
            }
            if (index == i) {
                VisualisedPvp.config.hideFire = !VisualisedPvp.config.hideFire;
                return true;
            }
        }
        for (Map.Entry<String, Config.Element> entry : VisualisedPvp.config.hud.entrySet()) {
            Config.Element e = entry.getValue();
            int w = font.width(Hud.text(entry.getKey(), minecraft));
            if (e.enabled && mx >= e.x && mx <= e.x + w && my >= e.y && my <= e.y + 9) {
                dragged = e;
                grabX = (int) mx - e.x;
                grabY = (int) my - e.y;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged == null) return super.mouseDragged(event, dragX, dragY);
        dragged.x = Math.max(0, Math.min(width - 20, (int) event.x() - grabX));
        dragged.y = Math.max(0, Math.min(height - 9, (int) event.y() - grabY));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        VisualisedPvp.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
