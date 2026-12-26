package com.topplugins.visualisedpvp;

import java.awt.Color;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** A copper plate with searchable module cards, settings pages and a category hotbar. */
public final class MenuScreen extends Screen {
    private static final int TOP = 30;
    private static final int HOTBAR = 34;
    private static final int ROW_H = 24;
    private static final int[] SWATCHES = {0xFFF1F3F7, 0xFFFFC46B, 0xFF548BFF, 0xFF55FF7F,
            0xFFFFE14D, 0xFFFF9838, 0xFFFF5555, 0xFFD26EFF};

    private static final Item[] ICONS = {Items.GRASS_BLOCK, Items.MAP, Items.DIAMOND_SWORD, Items.COMPASS,
            Items.ENDER_EYE, Items.TOTEM_OF_UNDYING, Items.REDSTONE};

    private static String category = "All";
    private String query = "";
    private Module open;
    private Module.Setting dragging;
    private int lastButton;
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
        Draw.theme();
        w = Math.min((int) style("width", 430), width - 12);
        h = Math.min((int) style("height", 250), height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;
        search = new EditBox(font, left + 144, top + 11, searchWidth() - 10, 12, Component.literal("Search"));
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

    private int searchWidth() {
        return Math.max(40, w - 292);
    }

    private int columns() {
        return Math.max(1, Math.min((int) style("columns", 2), w / 120));
    }

    private static double style(String id, double normal) {
        return Modules.THEME.enabled() ? Modules.THEME.get(id) : normal;
    }

    private static int cardH() {
        return style("descriptions", 1) != 0 ? 34 : 22;
    }

    private int bodyTop() {
        return top + TOP + 2;
    }

    private int bodyHeight() {
        return h - TOP - HOTBAR - 6;
    }

    private int slotWidth() {
        return (w - 12) / Modules.CATEGORIES.length;
    }

    private int slotX(int i) {
        return left + (w - slotWidth() * Modules.CATEGORIES.length) / 2 + i * slotWidth();
    }

    private int slotY() {
        return top + h - HOTBAR;
    }

    private int maxScroll() {
        int content = open != null ? 26 + open.settings.size() * ROW_H
                : (visible().size() + columns() - 1) / columns() * (cardH() + 4);
        return Math.max(0, content - bodyHeight());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Draw.theme();
        Draw.plate(g, left, top, w, h);
        g.drawString(font, "Visualised PvP", left + 10, top + 7, Draw.TEXT, true);
        g.drawString(font, "By TopPlugins - CryVux", left + 10, top + 18, Draw.OFF, false);
        Draw.box(g, left + 140, top + 7, searchWidth(), 18, Draw.BORDER, Draw.PANEL);
        button(g, "Edit HUD", left + w - 144, 56, mouseX, mouseY, Draw.LAMP);
        button(g, font.plainSubstrByWidth(VisualisedPvp.config.profile, 48), left + w - 84, 52, mouseX, mouseY, Draw.TEXT);
        button(g, "+", left + w - 29, 11, mouseX, mouseY, Draw.MUTED);
        button(g, "-", left + w - 16, 11, mouseX, mouseY, Draw.MUTED);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(left, bodyTop(), left + w, bodyTop() + bodyHeight());
        if (open == null) cards(g, mouseX, mouseY);
        else settings(g, mouseX, mouseY);
        g.disableScissor();
        hotbar(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, delta);
    }

    private void hotbar(GuiGraphics g, int mouseX, int mouseY) {
        int y = slotY();
        int sw = slotWidth();
        int selected = -1;
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            boolean active = Modules.CATEGORIES[i].equals(category) && query.isEmpty();
            boolean hover = Draw.inside(mouseX, mouseY, slotX(i), y, sw, HOTBAR - 3);
            Draw.box(g, slotX(i), y, sw, HOTBAR - 3, Draw.BORDER, active || hover ? Draw.CARD : Draw.PANEL);
            if (active) selected = i;
            g.renderItem(new ItemStack(ICONS[i]), slotX(i) + (sw - 16) / 2, y + 3);
            String name = Modules.CATEGORIES[i];
            g.drawString(font, name, slotX(i) + (sw - font.width(name)) / 2, y + 21, active ? Draw.TEXT : Draw.MUTED, false);
        }
        // The selected slot gets the thick frame, drawn last so it overlaps its neighbours.
        if (selected >= 0) {
            int x = slotX(selected);
            g.fill(x - 1, y - 1, x + sw + 1, y + 1, Draw.TEXT);
            g.fill(x - 1, y + HOTBAR - 4, x + sw + 1, y + HOTBAR - 2, Draw.TEXT);
            g.fill(x - 1, y + 1, x + 1, y + HOTBAR - 4, Draw.TEXT);
            g.fill(x + sw - 1, y + 1, x + sw + 1, y + HOTBAR - 4, Draw.TEXT);
        }
    }

    private void button(GuiGraphics g, String label, int x, int width, int mouseX, int mouseY, int colour) {
        boolean hover = Draw.inside(mouseX, mouseY, x, top + 7, width, 18);
        Draw.box(g, x, top + 7, width, 18, Draw.COPPER, hover ? Draw.BORDER : Draw.CARD);
        g.drawString(font, label, x + (width - font.width(label) + 1) / 2, top + 12, colour, false);
    }

    private int cardWidth() {
        return (w - 16 - (columns() - 1) * 4) / columns();
    }

    private void cards(GuiGraphics g, int mouseX, int mouseY) {
        List<Module> list = visible();
        int cw = cardWidth();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = left + 8 + i % columns() * (cw + 4);
            int y = bodyTop() + i / columns() * (cardH() + 4) - scroll;
            if (y + cardH() < bodyTop() || y > bodyTop() + bodyHeight()) continue;
            boolean hover = Draw.inside(mouseX, mouseY, x, y, cw, cardH());
            boolean on = m.enabled();
            Draw.box(g, x, y, cw, cardH(), hover ? Draw.LAMP : on ? Draw.COPPER : Draw.BORDER, Draw.CARD);
            g.drawString(font, m.name, x + 8, y + 7, on ? Draw.TEXT : Draw.MUTED, false);
            if (cardH() > 22) {
                g.drawString(font, font.plainSubstrByWidth(m.description, cw - 28), x + 8, y + 21, Draw.OFF, false);
            }
            Draw.bulb(g, x + cw - 18, y + 5, on);
        }
        if (list.isEmpty()) g.drawString(font, "No module matches", left + 12, bodyTop() + 8, Draw.MUTED, false);
    }

    private int sliderX() {
        return left + 140;
    }

    private int sliderW() {
        return w - 188;
    }

    private void settings(GuiGraphics g, int mouseX, int mouseY) {
        int x = left + 8;
        int y = bodyTop() - scroll;
        g.drawString(font, "< Back", x + 2, y + 6, Draw.LAMP, false);
        g.drawString(font, open.name, x + 52, y + 6, Draw.TEXT, false);
        g.drawString(font, "Reset", left + w - 74, y + 6, Draw.MUTED, false);
        if (open.hud) g.drawString(font, "Style all", left + w - 134, y + 6, Draw.MUTED, false);
        Draw.bulb(g, left + w - 26, y + 4, open.enabled());
        y += 26;
        for (Module.Setting s : open.settings) {
            Draw.box(g, x, y, w - 16, ROW_H - 3, Draw.BORDER, Draw.CARD);
            g.drawString(font, s.name(), x + 8, y + 7, Draw.TEXT, false);
            if (s.kind() == Module.Kind.TOGGLE) {
                Draw.bulb(g, left + w - 26, y + 5, open.flag(s.id()));
            } else if (s.kind() == Module.Kind.SLIDER) {
                double t = (open.get(s.id()) - s.min()) / (s.max() - s.min());
                int sx = sliderX();
                g.fill(sx, y + 9, sx + sliderW(), y + 13, Draw.PANEL);
                g.fill(sx, y + 9, sx + (int) (t * sliderW()), y + 13, Draw.LAMP);
                Draw.box(g, sx + (int) (t * sliderW()) - 3, y + 5, 7, 12, Draw.COPPER, Draw.TEXT);
                String value = s.step() >= 1 ? String.valueOf((int) open.get(s.id()))
                        : String.format(Locale.ROOT, "%.2f", open.get(s.id()));
                g.drawString(font, value, sx + sliderW() + 8, y + 7, Draw.MUTED, false);
            } else if (s.kind() == Module.Kind.CHOICE) {
                String value = "<  " + s.options().get(open.pick(s.id())) + "  >";
                g.drawString(font, value, sliderX(), y + 7, Draw.LAMP, false);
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
        return Math.max(0, Math.min(60, left + w - 14 - (sliderX() + SWATCHES.length * 14 + 6)));
    }

    private int hue(int i) {
        return Color.HSBtoRGB(i / (float) Math.max(1, hueWidth()), .75f, 1f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();
        lastButton = button;
        Config config = VisualisedPvp.config;
        if (Draw.inside(mx, my, left + w - 144, top + 7, 56, 18)) minecraft.setScreen(new HudEditorScreen());
        else if (Draw.inside(mx, my, left + w - 84, top + 7, 52, 18)) {
            config.nextProfile();
            rebuildWidgets();
        }
        else if (Draw.inside(mx, my, left + w - 29, top + 7, 11, 18)) config.newProfile();
        else if (Draw.inside(mx, my, left + w - 16, top + 7, 11, 18)) config.deleteProfile();
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            if (Draw.inside(mx, my, slotX(i), slotY(), slotWidth(), HOTBAR - 3)) {
                category = Modules.CATEGORIES[i];
                open = null;
                scroll = 0;
                search.setValue("");
                return true;
            }
        }
        if (my >= bodyTop() && my < bodyTop() + bodyHeight()) {
            if (open == null) {
                List<Module> list = visible();
                int cw = cardWidth();
                for (int i = 0; i < list.size(); i++) {
                    Module m = list.get(i);
                    int x = left + 8 + i % columns() * (cw + 4);
                    int y = bodyTop() + i / columns() * (cardH() + 4) - scroll;
                    if (!Draw.inside(mx, my, x, y, cw, cardH())) continue;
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
        int x = left + 8;
        int y = bodyTop() - scroll;
        if (Draw.inside(mx, my, x, y, 46, 20)) {
            open = null;
            scroll = 0;
            return true;
        }
        if (Draw.inside(mx, my, left + w - 78, y, 34, 20)) {
            VisualisedPvp.config.state(open).values.clear();
            restyled();
            return true;
        }
        if (Draw.inside(mx, my, left + w - 34, y, 26, 20)) {
            open.setEnabled(!open.enabled());
            restyled();
            return true;
        }
        if (open.hud && Draw.inside(mx, my, left + w - 138, y, 54, 20)) {
            styleAll(open);
            return true;
        }
        y += 26;
        for (Module.Setting s : open.settings) {
            if (Draw.inside(mx, my, x, y, w - 16, ROW_H - 3)) {
                if (s.kind() == Module.Kind.TOGGLE) {
                    open.set(s.id(), open.flag(s.id()) ? 0 : 1);
                    restyled();
                } else if (s.kind() == Module.Kind.CHOICE) {
                    int count = s.options().size();
                    open.set(s.id(), (open.pick(s.id()) + (lastButton == 1 ? count - 1 : 1)) % count);
                    restyled();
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

    /** The menu lays itself out again when its own style changes. */
    private void restyled() {
        if (open == Modules.THEME) rebuildWidgets();
    }

    private static void styleAll(Module from) {
        for (Module to : Modules.ALL) {
            if (!to.hud || to == from) continue;
            for (String id : new String[] {"color", "background", "opacity", "frame", "padding", "shadow", "chroma", "brackets"}) {
                to.set(id, from.get(id));
            }
        }
    }

    private void slide(double mx) {
        double t = Math.max(0, Math.min(1, (mx - sliderX()) / sliderW()));
        double raw = dragging.min() + t * (dragging.max() - dragging.min());
        open.set(dragging.id(), Math.round(raw / dragging.step()) * dragging.step());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int slot = event.key() - GLFW.GLFW_KEY_1;
        if (!search.isFocused() && slot >= 0 && slot < Modules.CATEGORIES.length) {
            category = Modules.CATEGORIES[slot];
            open = null;
            scroll = 0;
            search.setValue("");
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return super.mouseDragged(event, dragX, dragY);
        slide(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) restyled();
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
