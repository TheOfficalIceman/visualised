package com.topplugins.visualisedpvp;

import net.minecraft.client.gui.GuiGraphics;

final class Draw {
    static final int BG = 0xF2111318;
    static final int PANEL = 0xFF191D25;
    static final int CARD = 0xFF202631;
    static final int BORDER = 0xFF303846;
    static final int CYAN = 0xFF36C5CE;
    static final int BLUE = 0xFF548BFF;
    static final int TEXT = 0xFFF1F3F7;
    static final int MUTED = 0xFF929BAA;
    static final int OFF = 0xFF555D69;

    private Draw() {}

    /** Rectangle with slightly rounded corners. */
    static void round(GuiGraphics g, int x, int y, int w, int h, int colour) {
        g.fill(x + 2, y, x + w - 2, y + 1, colour);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, colour);
        g.fill(x, y + 2, x + w, y + h - 2, colour);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, colour);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, colour);
    }

    static void toggle(GuiGraphics g, int x, int y, boolean on) {
        round(g, x, y, 20, 10, on ? CYAN : OFF);
        round(g, x + (on ? 11 : 1), y + 1, 8, 8, TEXT);
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
