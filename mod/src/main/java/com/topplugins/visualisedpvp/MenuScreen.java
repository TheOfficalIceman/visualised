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

/** A rounded window: categories on the left, searchable module cards and settings pages. */
public final class MenuScreen extends Screen {
    private static final int TOP = 30;
    private static final int SIDE = 92;
    private static final int NAV_H = 21;
    private static final int ROW_H = 24;
    private static final int[] SWATCHES = {0xFFF1F3F7, 0xFF36C5CE, 0xFF548BFF, 0xFF55FF7F,
            0xFFFFE14D, 0xFFFF9838, 0xFFFF5555, 0xFFD26EFF};

    private static final Item[] ICONS = {Items.NETHER_STAR, Items.MAP, Items.DIAMOND_SWORD, Items.COMPASS,
            Items.ENDER_EYE, Items.TOTEM_OF_UNDYING, Items.REDSTONE,
            Items.FIREWORK_ROCKET, Items.ELYTRA};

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
    private EditBox codeBox;
    private String cryvuxStatus = "";
    private int unlockX, unlockY;
    private long opened;
    /** When the card list or settings page last changed, for the slide in. */
    private long changed = System.currentTimeMillis();
    private Object page;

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
        search = new EditBox(font, left + SIDE + 14, top + 11, searchWidth() - 12, 12, Component.literal("Search"));
        search.setBordered(false);
        search.setHint(Component.literal("Search modules").withStyle(t -> t.withFont(Draw.SANS).withColor(Draw.MUTED & 0xFFFFFF)));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            open = null;
        });
        addRenderableWidget(search);
        codeBox = new EditBox(font, left + SIDE + 14, bodyTop() + 40, Math.max(60, w - SIDE - 80), 14,
                Component.literal("Code"));
        codeBox.setBordered(true);
        codeBox.setHint(Component.literal("Enter cape code").withStyle(t -> t.withFont(Draw.SANS).withColor(Draw.MUTED & 0xFFFFFF)));
        addRenderableWidget(codeBox);
        unlockX = left + w - 72;
        unlockY = bodyTop() + 40;
        if (opened == 0) opened = System.currentTimeMillis();
    }

    private static boolean animated(String flag) {
        return Anim.on(Modules.ANIM_GUI) && Modules.ANIM_GUI.flag(flag);
    }

    /** Moves the whole window while it opens. Clicks use the final position. */
    private void openTransform(GuiGraphics g) {
        if (!Anim.on(Modules.ANIM_GUI)) return;
        int style = Modules.ANIM_GUI.pick("open");
        float t = Anim.since(opened, .28f);
        if (style == 4 || t >= 1) return;
        float left = 1 - Anim.back(t);
        if (style == 0) {
            float s = 1 - .18f * left;
            g.pose().translate(width / 2f, height / 2f);
            g.pose().scale(s, s);
            g.pose().translate(-width / 2f, -height / 2f);
        } else if (style == 1) {
            g.pose().translate(0, height * .5f * left);
        } else if (style == 2) {
            g.pose().translate(0, -height * .5f * left);
        } else {
            g.pose().translate(-width * .5f * left, 0);
        }
    }

    private List<Module> visible() {
        String q = query.toLowerCase(Locale.ROOT);
        return Modules.ALL.stream()
                .filter(m -> q.isEmpty() ? category.equals("All") || m.category.equals(category)
                        : (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private int searchWidth() {
        return Math.max(40, w - SIDE - 8 - 150);
    }

    private void cryvuxView(GuiGraphics g, int mouseX, int mouseY) {
        int x = left + SIDE + 12;
        int y = bodyTop() + 8;
        Draw.text(g, font, "CryVux Shop", x, y, Draw.TEXT, false);
        y += 16;
        Draw.text(g, font, "Cape: Frozen Tears", x, y, Draw.ACCENT, false);
        y += 14;
        Draw.text(g, font, "Enter your code to unlock the cape.", x, y, Draw.MUTED, false);
        y += 30;
        // codeBox is drawn by super.render; draw the unlock button here.
        boolean hover = Draw.inside(mouseX, mouseY, unlockX, unlockY, 60, 18);
        Draw.rounded(g, unlockX, unlockY, 60, 18, 9, hover ? Draw.HOVER : Draw.CARD);
        Draw.text(g, font, "Unlock", unlockX + 14, unlockY + 5, Draw.TEXT, false);
        y = unlockY + 24;
        if (!cryvuxStatus.isEmpty()) Draw.text(g, font, cryvuxStatus, x, y, Draw.BRIGHT, false);
        if (VisualisedPvp.config.cryvuxCape) {
            Draw.text(g, font, "Cape enabled on your player.", x, y + 14, Draw.ACCENT, false);
        }
    }

    private int columns() {
        return Math.max(1, Math.min((int) style("columns", 2), (w - SIDE) / 100));
    }

    private static double style(String id, double normal) {
        return Modules.THEME.enabled() ? Modules.THEME.get(id) : normal;
    }

    private static int cardH() {
        return style("descriptions", 1) != 0 ? 36 : 24;
    }

    private int bodyTop() {
        return top + TOP + 4;
    }

    private int bodyHeight() {
        return h - TOP - 10;
    }

    private int navY(int i) {
        return top + 34 + i * navStep();
    }

    private int navStep() {
        return Math.min(NAV_H, (h - 52) / Modules.CATEGORIES.length);
    }

    private int maxScroll() {
        int content = open != null ? 26 + open.settings.size() * ROW_H
                : (visible().size() + columns() - 1) / columns() * (cardH() + 4);
        return Math.max(0, content - bodyHeight());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Draw.theme();
        boolean cryvux = "CryVux".equals(category) && query.isEmpty() && open == null;
        search.visible = !cryvux;
        codeBox.visible = cryvux;
        Object now = open != null ? open : category + "/" + query;
        if (!now.equals(page)) {
            if (page != null) changed = System.currentTimeMillis();
            page = now;
        }
        g.pose().pushMatrix();
        openTransform(g);
        Draw.plate(g, left, top, w, h);
        sidebar(g, mouseX, mouseY);
        if (!cryvux) Draw.box(g, left + SIDE + 6, top + 7, searchWidth(), 18, Draw.BORDER, Draw.PANEL);
        button(g, "Edit HUD", left + w - 140, 54, mouseX, mouseY, true);
        button(g, Draw.fit(font, VisualisedPvp.config.profile, 44), left + w - 83, 50, mouseX, mouseY, false);
        button(g, "+", left + w - 30, 11, mouseX, mouseY, false);
        button(g, "-", left + w - 17, 11, mouseX, mouseY, false);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        // Drawing follows a gliding copy of the scroll position; clicks use the real one.
        int target = scroll;
        if (animated("scroll")) scroll = Math.round(Anim.to("menu.scroll", target, target, 18));
        g.enableScissor(left + SIDE, bodyTop(), left + w, bodyTop() + bodyHeight());
        if (open == null) {
            if (cryvux) {
                cryvuxView(g, mouseX, mouseY);
            } else {
                cards(g, mouseX, mouseY);
            }
        } else {
            float in = animated("cards") ? Anim.back(Anim.since(changed, .25f)) : 1;
            g.pose().pushMatrix();
            g.pose().translate((1 - in) * 60, 0);
            settings(g, mouseX, mouseY);
            g.pose().popMatrix();
        }
        g.disableScissor();
        scroll = target;
        super.render(g, mouseX, mouseY, delta);
        g.pose().popMatrix();
    }

    private void sidebar(GuiGraphics g, int mouseX, int mouseY) {
        Draw.rounded(g, left + 4, top + 4, SIDE - 6, h - 8, 10, Draw.SIDE);
        float breathe = animated("title") ? 1 + .05f * Anim.wave(3) : 1;
        g.pose().pushMatrix();
        g.pose().translate(left + 19, top + 19);
        g.pose().scale(breathe, breathe);
        Draw.logo(g, -10, -10, 20);
        g.pose().popMatrix();
        Draw.text(g, font, "Visualised", left + 33, top + 10, Draw.TEXT, false);
        Draw.text(g, font, "PvP", left + 33, top + 20, Draw.ACCENT, false);
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            boolean active = Modules.CATEGORIES[i].equals(category) && query.isEmpty();
            boolean hover = Draw.inside(mouseX, mouseY, left + 8, navY(i), SIDE - 14, navStep() - 2);
            if (active || hover) Draw.rounded(g, left + 8, navY(i), SIDE - 14, navStep() - 2, 7, active ? Draw.HOVER : Draw.CARD);
            if (active) {
                int bar = navY(i);
                if (animated("hover")) bar = Math.round(Anim.to("menu.nav", bar, bar, 16));
                Draw.rounded(g, left + 8, bar + 4, 2, navStep() - 10, 1, Draw.ACCENT);
            }
            g.pose().pushMatrix();
            g.pose().translate(left + 14, navY(i) + (navStep() - 14) / 2f);
            g.pose().scale(.75f, .75f);
            g.renderItem(new ItemStack(ICONS[i]), 0, 0);
            g.pose().popMatrix();
            Draw.text(g, font, Modules.CATEGORIES[i], left + 31, navY(i) + (navStep() - 10) / 2, active ? Draw.TEXT : Draw.MUTED, false);
        }
        // The credit, scaled to fit the sidebar.
        g.pose().pushMatrix();
        g.pose().translate(left + 8, top + h - 14);
        float fit = Math.min(1f, (SIDE - 14) / (float) Math.max(1, Draw.width(font, VisualisedPvp.CREDIT)));
        g.pose().scale(fit, fit);
        Draw.text(g, font, VisualisedPvp.CREDIT, 0, 0, Draw.OFF, false);
        g.pose().popMatrix();
    }

    private void button(GuiGraphics g, String label, int x, int width, int mouseX, int mouseY, boolean primary) {
        boolean hover = Draw.inside(mouseX, mouseY, x, top + 7, width, 18);
        float t = hover ? 1 : 0;
        if (animated("hover")) t = Anim.to("button." + x, t, t, 16);
        int fill = primary ? Anim.mix(Draw.ACCENT, Draw.BRIGHT, t) : Anim.mix(Draw.CARD, Draw.HOVER, t);
        Draw.rounded(g, x, top + 7, width, 18, 9, fill);
        Draw.text(g, font, label, x + (width - Draw.width(font, label) + 1) / 2, top + 12, primary ? Draw.SIDE : Draw.TEXT, false);
    }

    private int cardWidth() {
        return (w - SIDE - 12 - (columns() - 1) * 4) / columns();
    }

    private int cardX(int i) {
        return left + SIDE + 6 + i % columns() * (cardWidth() + 4);
    }

    private void cards(GuiGraphics g, int mouseX, int mouseY) {
        List<Module> list = visible();
        int cw = cardWidth();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cardX(i);
            int y = bodyTop() + i / columns() * (cardH() + 4) - scroll;
            if (y + cardH() < bodyTop() || y > bodyTop() + bodyHeight()) continue;
            boolean hover = Draw.inside(mouseX, mouseY, x, y, cw, cardH());
            boolean on = m.enabled();
            float lit = hover ? 1 : 0;
            if (animated("hover")) lit = Anim.to("card." + m.id, lit, 0, 16);
            g.pose().pushMatrix();
            if (animated("cards")) {
                // Each card starts a little after the one before it.
                long start = changed + (long) (Math.min(i, 14) * 25 / Anim.speed());
                float in = Anim.back(Anim.since(start, .25f));
                g.pose().translate(0, (1 - in) * 24);
            }
            g.pose().translate(0, -lit);
            Draw.box(g, x, y, cw, cardH(), Anim.mix(on ? Draw.HOVER : Draw.CARD, Draw.ACCENT, lit),
                    Anim.mix(Draw.CARD, Draw.HOVER, lit));
            Draw.text(g, font, Draw.fit(font, m.name, cw - 36), x + 8, y + 8, on ? Draw.TEXT : Draw.MUTED, false);
            if (cardH() > 24) Draw.text(g, font, Draw.fit(font, m.description, cw - 16), x + 8, y + 22, Draw.OFF, false);
            Draw.toggle(g, x + cw - 26, y + 6, on, "switch." + m.id);
            g.pose().popMatrix();
        }
        if (list.isEmpty()) Draw.text(g, font, "No module matches", left + SIDE + 12, bodyTop() + 8, Draw.MUTED, false);
    }

    private int sliderX() {
        return left + SIDE + 110;
    }

    private int sliderW() {
        return Math.max(40, w - SIDE - 150);
    }

    private void settings(GuiGraphics g, int mouseX, int mouseY) {
        int x = left + SIDE + 6;
        int y = bodyTop() - scroll;
        Draw.text(g, font, "< Back", x + 2, y + 6, Draw.ACCENT, false);
        Draw.text(g, font, Draw.fit(font, open.name, w - SIDE - 190), x + 46, y + 6, Draw.TEXT, false);
        Draw.text(g, font, "Reset", left + w - 74, y + 6, Draw.MUTED, false);
        if (open.hud) Draw.text(g, font, "Style all", left + w - 134, y + 6, Draw.MUTED, false);
        Draw.toggle(g, left + w - 30, y + 4, open.enabled(), "switch." + open.id);
        y += 26;
        for (Module.Setting s : open.settings) {
            Draw.rounded(g, x, y, w - SIDE - 12, ROW_H - 3, 7, Draw.CARD);
            Draw.text(g, font, s.name(), x + 8, y + 7, Draw.TEXT, false);
            if (s.kind() == Module.Kind.TOGGLE) {
                Draw.toggle(g, left + w - 32, y + 5, open.flag(s.id()), "switch." + open.id + "." + s.id());
            } else if (s.kind() == Module.Kind.SLIDER) {
                double t = (open.get(s.id()) - s.min()) / (s.max() - s.min());
                int sx = sliderX();
                Draw.rounded(g, sx, y + 9, sliderW(), 4, 2, Draw.PANEL);
                Draw.rounded(g, sx, y + 9, (int) (t * sliderW()), 4, 2, Draw.ACCENT);
                Draw.rounded(g, sx + (int) (t * sliderW()) - 5, y + 6, 10, 10, 5, Draw.TEXT);
                String value = s.step() >= 1 ? String.valueOf((int) open.get(s.id()))
                        : String.format(Locale.ROOT, "%.2f", open.get(s.id()));
                Draw.text(g, font, value, sx + sliderW() + 8, y + 7, Draw.MUTED, false);
            } else if (s.kind() == Module.Kind.CHOICE) {
                String value = "<  " + s.options().get(open.pick(s.id())) + "  >";
                Draw.text(g, font, value, sliderX(), y + 7, Draw.BRIGHT, false);
            } else {
                int sx = sliderX();
                int current = open.argb(s.id());
                for (int i = 0; i < SWATCHES.length; i++) {
                    if (SWATCHES[i] == current) Draw.rounded(g, sx + i * 14 - 2, y + 3, 15, 15, 7, Draw.TEXT);
                    Draw.rounded(g, sx + i * 14, y + 5, 11, 11, 5, SWATCHES[i]);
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
        return Math.max(0, Math.min(60, left + w - 12 - (sliderX() + SWATCHES.length * 14 + 6)));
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
        boolean cryvux = "CryVux".equals(category) && query.isEmpty() && open == null;
        if (cryvux && Draw.inside(mx, my, unlockX, unlockY, 60, 18)) {
            if (codeBox.getValue().trim().equals("CrySponsor246")) {
                VisualisedPvp.config.cryvuxCape = true;
                VisualisedPvp.save();
                cryvuxStatus = "Unlocked! Cape enabled.";
            } else {
                cryvuxStatus = "Wrong code.";
            }
            return true;
        }
        if (Draw.inside(mx, my, left + w - 140, top + 7, 54, 18)) minecraft.setScreen(new HudEditorScreen());
        else if (Draw.inside(mx, my, left + w - 83, top + 7, 50, 18)) {
            config.nextProfile();
            rebuildWidgets();
        }
        else if (Draw.inside(mx, my, left + w - 30, top + 7, 11, 18)) config.newProfile();
        else if (Draw.inside(mx, my, left + w - 17, top + 7, 11, 18)) config.deleteProfile();
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            if (Draw.inside(mx, my, left + 8, navY(i), SIDE - 14, navStep() - 2)) {
                category = Modules.CATEGORIES[i];
                open = null;
                scroll = 0;
                search.setValue("");
                return true;
            }
        }
        if (mx >= left + SIDE && my >= bodyTop() && my < bodyTop() + bodyHeight()) {
            if (open == null) {
                List<Module> list = visible();
                int cw = cardWidth();
                for (int i = 0; i < list.size(); i++) {
                    Module m = list.get(i);
                    int x = cardX(i);
                    int y = bodyTop() + i / columns() * (cardH() + 4) - scroll;
                    if (!Draw.inside(mx, my, x, y, cw, cardH())) continue;
                    // The switch toggles; the rest of the card (or right click) opens settings.
                    if (button == 0 && (Draw.inside(mx, my, x + cw - 30, y, 30, 22) || m.settings.isEmpty())) {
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
        int x = left + SIDE + 6;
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
            if (Draw.inside(mx, my, x, y, w - SIDE - 12, ROW_H - 3)) {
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
