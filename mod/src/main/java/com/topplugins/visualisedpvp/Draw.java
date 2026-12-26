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

    private static int corner = 7;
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
        corner = on ? (int) style.get("corners") : 7;
        BG = (int) ((on ? style.get("opacity") : .96) * 255) << 24 | 0x1C211F;
    }

    /** A moving rainbow colour. */
    static int chroma() {
        return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .65f, 1f);
    }

    /** Rectangle with rounded corners of the given radius. */
    static void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int colour) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            double dy = r - i - .5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, colour);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, colour);
        }
        g.fill(x, y + r, x + w, y + h - r, colour);
    }

    static void round(GuiGraphics g, int x, int y, int w, int h, int colour) {
        rounded(g, x, y, w, h, Math.min(corner, 4), colour);
    }

    /** A framed panel. */
    static void box(GuiGraphics g, int x, int y, int w, int h, int border, int fill) {
        int r = Math.min(corner, Math.min(w, h) / 2);
        rounded(g, x, y, w, h, r, border);
        rounded(g, x + 1, y + 1, w - 2, h - 2, r - 1, fill);
    }

    /** The menu window. */
    static void plate(GuiGraphics g, int x, int y, int w, int h) {
        int r = corner * 2;
        rounded(g, x - 3, y - 1, w + 6, h + 6, r + 3, 0x40000000);
        rounded(g, x - 1, y - 1, w + 2, h + 2, r + 1, COPPER);
        rounded(g, x, y, w, h, r, BG);
    }

    /** A round lamp, used as the on/off switch. */
    static void bulb(GuiGraphics g, int x, int y, boolean on) {
        if (on) rounded(g, x - 2, y - 2, 16, 16, 8, 0x40FFB052);
        rounded(g, x, y, 12, 12, 6, on ? COPPER : BORDER);
        rounded(g, x + 2, y + 2, 8, 8, 4, on ? LAMP : PANEL);
        if (on) rounded(g, x + 4, y + 4, 4, 4, 2, 0xFFFFF6D8);
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
