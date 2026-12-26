package com.topplugins.visualisedpvp;

import java.awt.Color;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Sidebar, searchable module cards and a settings page for each module. */
public final class MenuScreen extends Screen {
    private static final int SIDE = 92;
    private static final int CARD_H = 36;
    private static final int ROW_H = 24;
    private static final int[] SWATCHES = {0xFFF1F3F7, 0xFF36C5CE, 0xFF548BFF, 0xFF55FF7F,
            0xFFFFE14D, 0xFFFF9838, 0xFFFF5555, 0xFFD26EFF};

    private static String category = "All";
    private String query = "";
    private Module open;
    private Module.Setting dragging;
    private int scroll;
    private int left;
    private int top;
    private int w;
    private int h;
    private EditBox search;

    public MenuScreen() {
        super(Component.literal("Visualised PvP"));
    }

    /** Opens the settings page of one module. */
    public MenuScreen show(Module module) {
        open = module;
        return this;
    }

    @Override
    protected void init() {
        w = Math.min(430, width - 12);
        h = Math.min(250, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        search = new EditBox(font, left + w - 138, top + 11, 126, 12, Component.literal("Search"));
        search.setBordered(false);
        search.setHint(Component.literal("Search...").withColor(Draw.MUTED));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            open = null;
        });
        addRenderableWidget(search);
    }

    private List<Module> visible() {
        String q = query.toLowerCase(Locale.ROOT);
        return Modules.ALL.stream()
                .filter(m -> q.isEmpty() ? category.equals("All") || m.category.equals(category)
                        : (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private int columns() {
        return w - SIDE >= 300 ? 2 : 1;
    }

    private int bodyTop() {
        return top + 30;
    }

    private int bodyHeight() {
        return h - 36;
    }

    private int maxScroll() {
        int content = open != null ? 26 + open.settings.size() * ROW_H
                : (visible().size() + columns() - 1) / columns() * (CARD_H + 4);
        return Math.max(0, content - bodyHeight());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Draw.round(g, left - 1, top - 1, w + 2, h + 2, Draw.BORDER);
        Draw.round(g, left, top, w, h, Draw.BG);
        Draw.round(g, left, top, SIDE, h, Draw.PANEL);
        g.drawString(font, "V", left + 10, top + 11, Draw.CYAN, false);
        g.drawString(font, "Visualised", left + 20, top + 11, Draw.TEXT, false);

        int y = top + 30;
        for (String c : Modules.CATEGORIES) {
            boolean active = c.equals(category) && query.isEmpty();
            if (active || Draw.inside(mouseX, mouseY, left + 6, y, SIDE - 12, 16)) {
                Draw.round(g, left + 6, y, SIDE - 12, 16, active ? Draw.CARD : 0x80202631);
            }
            if (active) g.fill(left + 6, y + 3, left + 8, y + 13, Draw.CYAN);
            g.drawString(font, c, left + 14, y + 4, active ? Draw.CYAN : Draw.MUTED, false);
            y += 18;
        }
        sideButton(g, "Edit HUD", top + h - 62, mouseX, mouseY, Draw.BLUE);
        sideButton(g, font.plainSubstrByWidth(VisualisedPvp.config.profile, 62), top + h - 42, mouseX, mouseY, Draw.TEXT);
        g.drawString(font, "+ new", left + 10, top + h - 18, Draw.MUTED, false);
        g.drawString(font, "- del", left + 56, top + h - 18, Draw.MUTED, false);

        g.drawString(font, "By TopPlugins - CryVux", left + SIDE + 10, top + 11, Draw.OFF, false);
        Draw.round(g, left + w - 144, top + 6, 136, 19, Draw.CARD);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(left + SIDE, bodyTop(), left + w, bodyTop() + bodyHeight());
        if (open == null) cards(g, mouseX, mouseY);
        else settings(g, mouseX, mouseY);
        g.disableScissor();
        super.render(g, mouseX, mouseY, delta);
    }

    private void sideButton(GuiGraphics g, String label, int y, int mouseX, int mouseY, int colour) {
        boolean hover = Draw.inside(mouseX, mouseY, left + 6, y, SIDE - 12, 17);
        Draw.round(g, left + 6, y, SIDE - 12, 17, hover ? Draw.BORDER : Draw.CARD);
        g.drawString(font, label, left + (SIDE - font.width(label)) / 2, y + 5, colour, false);
    }

    private int cardWidth() {
        return (w - SIDE - 16 - (columns() - 1) * 4) / columns();
    }

    private void cards(GuiGraphics g, int mouseX, int mouseY) {
        List<Module> list = visible();
        int cw = cardWidth();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = left + SIDE + 8 + i % columns() * (cw + 4);
            int y = bodyTop() + i / columns() * (CARD_H + 4) - scroll;
            boolean hover = Draw.inside(mouseX, mouseY, x, y, cw, CARD_H);
            if (y + CARD_H < bodyTop() || y > bodyTop() + bodyHeight()) continue;
            boolean on = m.enabled();
            Draw.round(g, x, y, cw, CARD_H, hover ? Draw.CYAN : Draw.BORDER);
            Draw.round(g, x + 1, y + 1, cw - 2, CARD_H - 2, Draw.CARD);
            g.drawString(font, m.name, x + 8, y + 7, on ? Draw.TEXT : Draw.MUTED, false);
            g.drawString(font, font.plainSubstrByWidth(m.description, cw - 16), x + 8, y + 22, Draw.OFF, false);
            Draw.toggle(g, x + cw - 26, y + 5, on);
        }
        if (list.isEmpty()) g.drawString(font, "Nothing found", left + SIDE + 12, bodyTop() + 8, Draw.MUTED, false);
    }

    private int sliderX() {
        return left + SIDE + 130;
    }

    private int sliderW() {
        return w - SIDE - 176;
    }

    private void settings(GuiGraphics g, int mouseX, int mouseY) {
        int x = left + SIDE + 8;
        int y = bodyTop() - scroll;
        g.drawString(font, "< Back", x + 2, y + 6, Draw.CYAN, false);
        g.drawString(font, open.name, x + 52, y + 6, Draw.TEXT, false);
        g.drawString(font, "Reset", left + w - 74, y + 6, Draw.MUTED, false);
        Draw.toggle(g, left + w - 32, y + 5, open.enabled());
        y += 26;
        for (Module.Setting s : open.settings) {
            Draw.round(g, x, y, w - SIDE - 16, ROW_H - 3, Draw.CARD);
            g.drawString(font, s.name(), x + 8, y + 7, Draw.TEXT, false);
            if (s.kind() == Module.Kind.TOGGLE) {
                Draw.toggle(g, left + w - 32, y + 5, open.flag(s.id()));
            } else if (s.kind() == Module.Kind.SLIDER) {
                double t = (open.get(s.id()) - s.min()) / (s.max() - s.min());
                int sx = sliderX();
                Draw.round(g, sx, y + 9, sliderW(), 4, Draw.BORDER);
                g.fill(sx, y + 9, sx + (int) (t * sliderW()), y + 13, Draw.CYAN);
                Draw.round(g, sx + (int) (t * sliderW()) - 3, y + 6, 6, 10, Draw.TEXT);
                String value = s.step() >= 1 ? String.valueOf((int) open.get(s.id()))
                        : String.format(Locale.ROOT, "%.2f", open.get(s.id()));
                g.drawString(font, value, sx + sliderW() + 8, y + 7, Draw.MUTED, false);
            } else {
                int sx = sliderX();
                int current = open.argb(s.id());
                for (int i = 0; i < SWATCHES.length; i++) {
                    if (SWATCHES[i] == current) Draw.round(g, sx + i * 14 - 2, y + 3, 15, 15, Draw.TEXT);
                    Draw.round(g, sx + i * 14, y + 5, 11, 11, SWATCHES[i]);
                }
                int hueX = sx + SWATCHES.length * 14 + 6;
                for (int i = 0; i < hueWidth(); i++) {
                    g.fill(hueX + i, y + 5, hueX + i + 1, y + 16, hue(i));
                }
            }
            y += ROW_H;
        }
    }

    private int hueWidth() {
        return Math.max(0, Math.min(60, left + w - 16 - (sliderX() + SWATCHES.length * 14 + 6)));
    }

    private int hue(int i) {
        return Color.HSBtoRGB(i / (float) Math.max(1, hueWidth()), .75f, 1f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();
        if (mx < left + SIDE) {
            int y = top + 30;
            for (String c : Modules.CATEGORIES) {
                if (Draw.inside(mx, my, left + 6, y, SIDE - 12, 16)) {
                    category = c;
                    open = null;
                    scroll = 0;
                    search.setValue("");
                    return true;
                }
                y += 18;
            }
            Config config = VisualisedPvp.config;
            if (Draw.inside(mx, my, left + 6, top + h - 62, SIDE - 12, 17)) minecraft.setScreen(new HudEditorScreen());
            else if (Draw.inside(mx, my, left + 6, top + h - 42, SIDE - 12, 17)) config.nextProfile();
            else if (Draw.inside(mx, my, left + 6, top + h - 21, 40, 14)) config.newProfile();
            else if (Draw.inside(mx, my, left + 50, top + h - 21, 36, 14)) config.deleteProfile();
            return true;
        }
        if (my >= bodyTop() && my < bodyTop() + bodyHeight()) {
            if (open == null) {
                List<Module> list = visible();
                int cw = cardWidth();
                for (int i = 0; i < list.size(); i++) {
                    Module m = list.get(i);
                    int x = left + SIDE + 8 + i % columns() * (cw + 4);
                    int y = bodyTop() + i / columns() * (CARD_H + 4) - scroll;
                    if (!Draw.inside(mx, my, x, y, cw, CARD_H)) continue;
                    // The switch toggles; the rest of the card (or right click) opens settings.
                    if (button == 0 && (Draw.inside(mx, my, x + cw - 30, y, 30, 20) || m.settings.isEmpty())) {
                        m.setEnabled(!m.enabled());
                    } else {
                        open = m;
                        scroll = 0;
                    }
                    return true;
                }
            } else if (clickSetting(mx, my)) {
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean clickSetting(double mx, double my) {
        int x = left + SIDE + 8;
        int y = bodyTop() - scroll;
        if (Draw.inside(mx, my, x, y, 46, 20)) {
            open = null;
            scroll = 0;
            return true;
        }
        if (Draw.inside(mx, my, left + w - 78, y, 34, 20)) {
            VisualisedPvp.config.state(open).values.clear();
            return true;
        }
        if (Draw.inside(mx, my, left + w - 34, y, 26, 20)) {
            open.setEnabled(!open.enabled());
            return true;
        }
        y += 26;
        for (Module.Setting s : open.settings) {
            if (Draw.inside(mx, my, x, y, w - SIDE - 16, ROW_H - 3)) {
                if (s.kind() == Module.Kind.TOGGLE) {
                    open.set(s.id(), open.flag(s.id()) ? 0 : 1);
                } else if (s.kind() == Module.Kind.SLIDER) {
                    dragging = s;
                    slide(mx);
                } else {
                    int sx = sliderX();
                    for (int i = 0; i < SWATCHES.length; i++) {
                        if (Draw.inside(mx, my, sx + i * 14, y + 3, 13, 15)) open.set(s.id(), SWATCHES[i]);
                    }
                    int hueX = sx + SWATCHES.length * 14 + 6;
                    if (mx >= hueX && mx < hueX + hueWidth()) open.set(s.id(), hue((int) mx - hueX));
                }
                return true;
            }
            y += ROW_H;
        }
        return false;
    }

    private void slide(double mx) {
        double t = Math.max(0, Math.min(1, (mx - sliderX()) / sliderW()));
        double raw = dragging.min() + t * (dragging.max() - dragging.min());
        open.set(dragging.id(), Math.round(raw / dragging.step()) * dragging.step());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return super.mouseDragged(event, dragX, dragY);
        slide(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (scrollY * 20)));
        return true;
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
