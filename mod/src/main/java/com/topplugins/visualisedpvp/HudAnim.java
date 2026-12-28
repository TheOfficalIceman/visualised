package com.topplugins.visualisedpvp;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Animated HUD effects: totem pops, hit marker and crosshair bloom. */
final class HudAnim {
    private static long popStart;
    private static long hitStart;
    private static final Map<Module, String> LAST = new HashMap<>();
    private static final Map<Module, Long> CHANGED = new HashMap<>();
    /** Counters that only change now and then, so a bounce means something. */
    private static final Set<String> COUNTERS = Set.of("totems", "arrows", "crystals", "gapples", "pops", "combo",
            "shields", "windcharges", "anchors", "glowstone", "tnt", "chorus", "rockets", "water", "lava",
            "snowballs", "pearls", "xpbottles", "potioncount", "cobwebs", "obsidian", "attacks", "jumps");

    private HudAnim() {}

    static void pop() {
        popStart = System.currentTimeMillis();
    }

    static void hit() {
        hitStart = System.currentTimeMillis();
    }

    /** Extra size for a counter whose number just changed. */
    static float bump(Module m, String text) {
        String before = LAST.put(m, text);
        if (before != null && !before.equals(text)) CHANGED.put(m, System.currentTimeMillis());
        Long at = CHANGED.get(m);
        if (at == null || !COUNTERS.contains(m.id) || !Anim.on(Modules.ANIM_HUD) || !Modules.ANIM_HUD.flag("bump")) {
            return 1;
        }
        return 1 + .25f * Anim.bounce() * (1 - Anim.since(at, .3f));
    }

    /** How far the crosshair opens after an attack, in pixels. */
    static int bloom() {
        if (!Anim.on(Modules.ANIM_CROSSHAIR)) return 0;
        return Math.round((float) Modules.ANIM_CROSSHAIR.get("bloom") * (1 - Anim.since(hitStart, .25f)));
    }

    static float spin() {
        if (!Anim.on(Modules.ANIM_CROSSHAIR) || !Modules.ANIM_CROSSHAIR.flag("spin")) return 0;
        return (float) (Math.PI / 2 * Anim.back(Anim.since(hitStart, .35f)));
    }

    static void render(GuiGraphics g, Minecraft client) {
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        hitMarker(g, cx, cy);
        totemPop(g, cx, cy);
    }

    private static void hitMarker(GuiGraphics g, int cx, int cy) {
        Module m = Modules.HIT_MARKER;
        if (!Anim.on(m)) return;
        float t = Anim.since(hitStart, .3f);
        if (t >= 1) return;
        int colour = Anim.alpha(m.argb("color"), 1 - t * t);
        int gap = 4 + Math.round(3 * Anim.back(t));
        int size = (int) m.get("size");
        for (int i = 0; i < size; i++) {
            int d = gap + i;
            g.fill(cx - d, cy - d, cx - d + 1, cy - d + 1, colour);
            g.fill(cx + d, cy - d, cx + d + 1, cy - d + 1, colour);
            g.fill(cx - d, cy + d, cx - d + 1, cy + d + 1, colour);
            g.fill(cx + d, cy + d, cx + d + 1, cy + d + 1, colour);
        }
    }

    private static void totemPop(GuiGraphics g, int cx, int cy) {
        Module m = Modules.ANIM_TOTEM;
        if (!Anim.on(m)) return;
        int style = m.pick("pop");
        if (style == 0) return;
        float t = Anim.since(popStart, 1.2f);
        if (t >= 1) return;
        int count = Anim.minimal() ? 6 : (int) m.get("amount");
        float out = 1 - (1 - t) * (1 - t) * (1 - t);
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        for (int i = 0; i < count; i++) {
            float angle = (float) (Math.PI * 2 * i / count);
            float x;
            float y;
            if (style == 1) { // Burst
                float reach = 30 + out * (60 + i % 3 * 30);
                x = cx + (float) Math.cos(angle) * reach;
                y = cy + (float) Math.sin(angle) * reach + t * t * 40;
            } else if (style == 2) { // Rain
                x = g.guiWidth() * (i + .5f) / count;
                y = -20 + t * (g.guiHeight() + 40) * (1 + i % 4 * .18f);
            } else { // Ring
                float turn = angle + out * 4;
                float reach = 24 + out * 70;
                x = cx + (float) Math.cos(turn) * reach;
                y = cy + (float) Math.sin(turn) * reach;
            }
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().rotate(t * 6 * (i % 2 == 0 ? 1 : -1));
            float size = (float) m.get("size") * (1 - t * t);
            g.pose().scale(size, size);
            g.renderItem(totem, -8, -8);
            g.pose().popMatrix();
        }
        // A frame flash that fades quickly.
        int colour = Anim.alpha(0x80FFD75E, 1 - t * 3);
        if (colour >>> 24 > 0) {
            g.fill(0, 0, g.guiWidth(), 4, colour);
            g.fill(0, g.guiHeight() - 4, g.guiWidth(), g.guiHeight(), colour);
            g.fill(0, 4, 4, g.guiHeight() - 4, colour);
            g.fill(g.guiWidth() - 4, 4, g.guiWidth(), g.guiHeight() - 4, colour);
        }
    }
}
