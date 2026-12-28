package com.topplugins.visualisedpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** The look shared with the launcher and website: night blue, cyan and soft corners. */
final class Draw {
    static int BG = 0xF50F131C;
    static final int SIDE = 0xFF0B0E15;
    static final int PANEL = 0xFF141925;
    static final int CARD = 0xFF1B2130;
    static final int HOVER = 0xFF252D40;
    static final int BORDER = 0xFF303846;
    static int ACCENT = 0xFF36C5CE;
    static int ACCENT_2 = 0xFF548BFF;
    static int BRIGHT = 0xFF7CEBF2;
    static final int TEXT = 0xFFF1F3F7;
    static final int MUTED = 0xFF929BAA;
    static final int OFF = 0xFF6B7484;

    static final FontDescription SANS =
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("visualised_pvp", "sans"));
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("visualised_pvp", "textures/logo.png");

    private static int corner = 7;
    private static boolean smooth = true;
    /** Accent, second accent and highlight for each entry of the Theme setting. */
    private static final int[][] THEMES = {
        {0xFF36C5CE, 0xFF548BFF, 0xFF7CEBF2}, {0xFF9B7BFF, 0xFF6A4FD6, 0xFFC9B5FF}, {0xFF3FD18F, 0xFF23916A, 0xFF9CF2C8},
        {0xFFFFC14D, 0xFFE8862E, 0xFFFFE08A}, {0xFFFF6B8B, 0xFFD14473, 0xFFFFA9BC}, {0xFFDDE3EE, 0xFF8D97AA, 0xFFFFFFFF}};

    private Draw() {}

    /** Applies the player's menu style. Call before drawing a menu. */
    static void theme() {
        Module style = Modules.THEME;
        boolean on = style.enabled();
        int[] colours = THEMES[on ? style.pick("accent") : 0];
        ACCENT = colours[0];
        ACCENT_2 = colours[1];
        BRIGHT = colours[2];
        corner = on ? (int) style.get("corners") : 7;
        smooth = !on || style.flag("smoothfont");
        BG = (int) ((on ? style.get("opacity") : .96) * 255) << 24 | 0x0F131C;
    }

    /** A moving rainbow colour. */
    static int chroma() {
        return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .65f, 1f);
    }

    private static Component styled(String text) {
        return smooth ? Component.literal(text).withStyle(s -> s.withFont(SANS)) : Component.literal(text);
    }

    static void text(GuiGraphics g, Font font, String text, int x, int y, int colour, boolean shadow) {
        g.drawString(font, styled(text), x, y, colour, shadow);
    }

    static int width(Font font, String text) {
        return font.width(styled(text));
    }

    /** Shortens text with an ellipsis until it fits. */
    static String fit(Font font, String text, int max) {
        if (width(font, text) <= max) return text;
        int end = text.length();
        while (end > 0 && width(font, text.substring(0, end) + "...") > max) end--;
        return text.substring(0, end).stripTrailing() + "...";
    }

    static void logo(GuiGraphics g, int x, int y, int size) {
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0, 0, size, size, 96, 96, 96, 96);
    }

    /**
     * Rectangle with rounded corners. Drawn in screen pixels with soft edges, so corners stay
     * round at every GUI scale.
     */
    static void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int colour) {
        if (w <= 0 || h <= 0) return;
        double s = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        int left = (int) Math.round(x * s);
        int top = (int) Math.round(y * s);
        int right = (int) Math.round((x + w) * s);
        int bottom = (int) Math.round((y + h) * s);
        int r = (int) Math.max(0, Math.min(radius * s, Math.min(right - left, bottom - top) / 2.0));
        g.pose().pushMatrix();
        g.pose().scale((float) (1 / s), (float) (1 / s));
        for (int i = 0; i < r; i++) {
            double dy = r - i - .5;
            double inset = r - Math.sqrt(r * r - dy * dy);
            int whole = (int) Math.ceil(inset);
            int soft = (int) ((colour >>> 24) * (whole - inset)) << 24 | colour & 0xFFFFFF;
            for (int row : new int[] {top + i, bottom - i - 1}) {
                g.fill(left + whole, row, right - whole, row + 1, colour);
                if (whole > 0 && soft >>> 24 > 0) {
                    g.fill(left + whole - 1, row, left + whole, row + 1, soft);
                    g.fill(right - whole, row, right - whole + 1, row + 1, soft);
                }
            }
        }
        g.fill(left, top + r, right, bottom - r, colour);
        g.pose().popMatrix();
    }

    /** HUD backgrounds follow the Roundness setting. */
    static void round(GuiGraphics g, int x, int y, int w, int h, int colour) {
        rounded(g, x, y, w, h, Math.min(corner, 6), colour);
    }

    /** A card with a thin edge. The fill should be opaque. */
    static void box(GuiGraphics g, int x, int y, int w, int h, int border, int fill) {
        rounded(g, x, y, w, h, corner, border);
        rounded(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, corner - 1), fill);
    }

    /** The menu window and its soft shadow. */
    static void plate(GuiGraphics g, int x, int y, int w, int h) {
        int r = corner + 5;
        rounded(g, x - 5, y - 2, w + 10, h + 10, r + 5, 0x22000000);
        rounded(g, x - 2, y, w + 4, h + 5, r + 2, 0x33000000);
        rounded(g, x, y, w, h, r, BG);
    }

    /** An on/off switch, 20 by 11. */
    static void toggle(GuiGraphics g, int x, int y, boolean on) {
        rounded(g, x, y, 20, 11, 6, on ? ACCENT : BORDER);
        rounded(g, on ? x + 10 : x + 1, y + 1, 9, 9, 5, on ? 0xFFFFFFFF : MUTED);
    }

    /** A switch whose knob slides; the key keeps each switch's own position. */
    static void toggle(GuiGraphics g, int x, int y, boolean on, String key) {
        float end = on ? 1 : 0;
        float t = Anim.on(Modules.ANIM_GUI) && Modules.ANIM_GUI.flag("switches") ? Anim.to(key, end, end, 18) : end;
        rounded(g, x, y, 20, 11, 6, Anim.mix(BORDER, ACCENT, t));
        rounded(g, x + 1 + Math.round(9 * t), y + 1, 9, 9, 5, Anim.mix(MUTED, 0xFFFFFFFF, t));
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
