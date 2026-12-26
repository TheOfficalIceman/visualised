package com.topplugins.visualisedpvp;

import net.minecraft.client.gui.GuiGraphics;

/** The trial chamber look shared with the launcher and website. */
final class Draw {
    static int BG = 0xF51C211F;
    static final int PANEL = 0xFF101312;
    static final int CARD = 0xFF2B322F;
    static final int BORDER = 0xFF4A524D;
    static int COPPER = 0xFFC9704F;
    static int COPPER_DARK = 0xFF7A3F2C;
    static int LAMP = 0xFFFFC46B;
    static final int TEXT = 0xFFEDE7D8;
    static final int MUTED = 0xFFA9B0A6;
    static final int OFF = 0xFF747B72;

    private static boolean rivets = true;
    /** Frame, frame shadow and highlight for each entry of the Theme setting. */
    private static final int[][] THEMES = {
        {0xFFC9704F, 0xFF7A3F2C, 0xFFFFC46B}, {0xFF8A6BC9, 0xFF453366, 0xFFD6A6FF}, {0xFF4FA58C, 0xFF27594B, 0xFF9CF2D4},
        {0xFF3FB8C9, 0xFF1F5F6B, 0xFF8CF4FF}, {0xFFC9A23F, 0xFF6B541F, 0xFFFFE27A}, {0xFFC94F4F, 0xFF6B2727, 0xFFFF9A8C}};

    private Draw() {}

    /** Applies the player's menu style. Call before drawing a menu. */
    static void theme() {
        Module style = Modules.THEME;
        boolean on = style.enabled();
        int[] colours = THEMES[on ? style.pick("accent") : 0];
        COPPER = colours[0];
        COPPER_DARK = colours[1];
        LAMP = colours[2];
        rivets = !on || style.flag("rivets");
        BG = (int) ((on ? style.get("opacity") : .96) * 255) << 24 | 0x1C211F;
    }

    /** A moving rainbow colour. */
    static int chroma() {
        return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .65f, 1f);
    }

    /** Rectangle with notched corners, like a block of pixels. */
    static void round(GuiGraphics g, int x, int y, int w, int h, int colour) {
        g.fill(x + 1, y, x + w - 1, y + 1, colour);
        g.fill(x, y + 1, x + w, y + h - 1, colour);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, colour);
    }

    /** A framed panel. */
    static void box(GuiGraphics g, int x, int y, int w, int h, int border, int fill) {
        round(g, x, y, w, h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** A copper plate with a rivet in each corner. */
    static void plate(GuiGraphics g, int x, int y, int w, int h) {
        box(g, x - 2, y - 2, w + 4, h + 4, COPPER, COPPER_DARK);
        g.fill(x, y, x + w, y + h, BG);
        if (!rivets) return;
        for (int cx : new int[] {x + 2, x + w - 4}) {
            for (int cy : new int[] {y + 2, y + h - 4}) g.fill(cx, cy, cx + 2, cy + 2, LAMP);
        }
    }

    /** A copper bulb, used as the on/off switch. */
    static void bulb(GuiGraphics g, int x, int y, boolean on) {
        if (on) round(g, x - 2, y - 2, 16, 16, 0x50FFB052);
        g.fill(x, y, x + 12, y + 12, COPPER);
        if (on) {
            g.fill(x + 2, y + 2, x + 10, y + 10, LAMP);
            g.fill(x + 4, y + 4, x + 8, y + 8, 0xFFFFF6D8);
        } else {
            g.fill(x + 2, y + 2, x + 10, y + 10, 0xFF32211C);
            for (int i = 3; i < 10; i += 3) g.fill(x + i, y + 2, x + i + 1, y + 10, 0xFF5A392E);
        }
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
