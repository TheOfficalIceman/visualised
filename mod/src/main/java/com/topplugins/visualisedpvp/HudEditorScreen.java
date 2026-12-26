package com.topplugins.visualisedpvp;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag HUD modules, scroll over one to resize it. */
public final class HudEditorScreen extends Screen {
    private final Map<Module, int[]> sizes = new LinkedHashMap<>();
    private Module dragged;
    private int grabX;
    private int grabY;

    public HudEditorScreen() {
        super(Component.literal("HUD editor"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Draw.theme();
        g.fill(width / 2, 0, width / 2 + 1, height, 0x40FFFFFF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x40FFFFFF);
        sizes.clear();
        for (Module m : Modules.ALL) {
            if (!m.hud || !m.enabled()) continue;
            Config.State s = VisualisedPvp.config.state(m);
            int[] size = Hud.draw(g, minecraft, m, true);
            sizes.put(m, size);
            boolean hover = m == dragged || Draw.inside(mouseX, mouseY, s.x, s.y, size[0], size[1]);
            outline(g, s.x - 1, s.y - 1, size[0] + 2, size[1] + 2, hover ? Draw.ACCENT : 0x60929BAA);
        }
        String help = "Drag to move, scroll to resize, Esc to finish";
        int w = Draw.width(font, help);
        Draw.rounded(g, (width - w) / 2 - 10, height - 58, w + 20, 20, 10, 0xE00F131C);
        Draw.text(g, font, help, (width - w) / 2, height - 52, Draw.TEXT, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int colour) {
        g.fill(x, y, x + w, y + 1, colour);
        g.fill(x, y + h - 1, x + w, y + h, colour);
        g.fill(x, y, x + 1, y + h, colour);
        g.fill(x + w - 1, y, x + w, y + h, colour);
    }

    private Module at(double mx, double my) {
        for (Map.Entry<Module, int[]> e : sizes.entrySet()) {
            Config.State s = VisualisedPvp.config.state(e.getKey());
            if (Draw.inside(mx, my, s.x, s.y, e.getValue()[0], e.getValue()[1])) return e.getKey();
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Module m = at(event.x(), event.y());
        if (m == null || event.button() != 0) return super.mouseClicked(event, doubleClick);
        Config.State s = VisualisedPvp.config.state(m);
        dragged = m;
        grabX = (int) event.x() - s.x;
        grabY = (int) event.y() - s.y;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged == null) return super.mouseDragged(event, dragX, dragY);
        Config.State s = VisualisedPvp.config.state(dragged);
        int[] size = sizes.getOrDefault(dragged, new int[] {10, 10});
        int x = Math.max(0, Math.min(width - size[0], (int) event.x() - grabX));
        int y = Math.max(0, Math.min(height - size[1], (int) event.y() - grabY));
        if (Math.abs(x + size[0] / 2 - width / 2) < 4) x = width / 2 - size[0] / 2;
        if (Math.abs(y + size[1] / 2 - height / 2) < 4) y = height / 2 - size[1] / 2;
        s.x = x;
        s.y = y;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        Module m = at(mx, my);
        if (m != null) m.set("scale", Math.max(.5, Math.min(2.5, m.get("scale") + Math.signum(scrollY) * .05)));
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(new MenuScreen());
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
