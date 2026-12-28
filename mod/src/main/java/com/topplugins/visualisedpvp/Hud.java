package com.topplugins.visualisedpvp;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Draws the HUD modules. Each one reports its unscaled size so the editor can drag it. */
final class Hud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final long START = System.currentTimeMillis();
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean wasLeft;
    private static boolean wasRight;

    private Hud() {}

    static void render(GuiGraphics g, Minecraft client) {
        if (client.player == null || client.options.hideGui) return;
        trackClicks(client);
        overlays(g, client);
        for (Module m : Modules.ALL) {
            if (m.hud && m.enabled()) draw(g, client, m, false);
        }
        HudAnim.render(g, client);
    }

    /** Full screen effects, drawn under the HUD modules. */
    private static void overlays(GuiGraphics g, Minecraft client) {
        int w = g.guiWidth();
        int h = g.guiHeight();
        Module tint = Modules.HEALTH_TINT;
        boolean smooth = Anim.on(Modules.ANIM_HUD) && Modules.ANIM_HUD.flag("screen");
        boolean low = tint.enabled() && client.player.getHealth() <= tint.get("health") * 2;
        float shown = smooth ? Anim.to("tint", low ? 1 : 0, 0, 8) : low ? 1 : 0;
        if (shown > .02f) {
            float beat = smooth ? .85f + .15f * Anim.wave(1) : 1;
            int alpha = (int) (tint.get("strength") * 120 * shown * beat);
            for (int i = 0; i < 12; i++) {
                int colour = alpha * (12 - i) / 12 << 24 | 0xB01010;
                int d = i * 3;
                g.fill(d, d, w - d, d + 3, colour);
                g.fill(d, h - d - 3, w - d, h - d, colour);
                g.fill(d, d + 3, d + 3, h - d - 3, colour);
                g.fill(w - d - 3, d + 3, w - d, h - d - 3, colour);
            }
        }
        boolean cinema = Modules.CINEMA.enabled();
        float bars = smooth ? Anim.to("cinema", cinema ? 1 : 0, 0, 6) : cinema ? 1 : 0;
        if (bars > .01f) {
            int bar = Math.round((float) (h * Modules.CINEMA.get("size") / 100) * bars);
            g.fill(0, 0, w, bar, 0xFF000000);
            g.fill(0, h - bar, w, h, 0xFF000000);
        }
    }

    /** Returns {width, height} after scaling. Preview mode shows sample content when empty. */
    static int[] draw(GuiGraphics g, Minecraft client, Module m, boolean preview) {
        Config.State state = VisualisedPvp.config.state(m);
        float scale = (float) m.get("scale");
        g.pose().pushMatrix();
        // Keep modules on screen after a resolution change.
        float x = Math.min(state.x, g.guiWidth() - 16);
        float y = Math.min(state.y, g.guiHeight() - 10);
        if (!preview && Anim.on(Modules.ANIM_HUD) && Modules.ANIM_HUD.flag("enter")) {
            // Comes in from the nearer side when first shown.
            float in = Anim.to("hud." + m.id, 1, 0, 9);
            x += (1 - in) * (x < g.guiWidth() / 2f ? -90 : 90);
        }
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        int[] size = content(g, client, m, preview);
        g.pose().popMatrix();
        return new int[] {(int) (size[0] * scale), (int) (size[1] * scale)};
    }

    private static void box(GuiGraphics g, Module m, int x, int y, int w, int h) {
        if (m.flag("background")) {
            int alpha = (int) (m.get("opacity") * 255);
            Draw.round(g, x, y, w, h, alpha << 24 | 0x0F131C);
        }
        int frame = m.pick("frame");
        if (frame == 1) {
            g.fill(x, y, x + w, y + 1, Draw.ACCENT);
            g.fill(x, y + h - 1, x + w, y + h, Draw.ACCENT);
            g.fill(x, y + 1, x + 1, y + h - 1, Draw.ACCENT);
            g.fill(x + w - 1, y + 1, x + w, y + h - 1, Draw.ACCENT);
        } else if (frame == 2) {
            g.fill(x, y, x + 2, y + h, Draw.ACCENT);
        }
    }

    private static int[] lines(GuiGraphics g, Minecraft client, Module m, List<String> lines, int colour) {
        if (lines.isEmpty()) return new int[] {0, 0};
        if (m.flag("brackets")) lines = lines.stream().map(line -> "[" + line + "]").toList();
        int pad = (int) m.get("padding");
        int w = 0;
        for (String line : lines) w = Math.max(w, Draw.width(client.font, line));
        w += pad * 2;
        int h = lines.size() * 10 + pad;
        box(g, m, 0, 0, w, h);
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(g, client.font, lines.get(i), pad, pad / 2 + 1 + i * 10, colour, m.flag("shadow"));
        }
        return new int[] {w, h};
    }

    private static int[] content(GuiGraphics g, Minecraft client, Module m, boolean preview) {
        LocalPlayer p = client.player;
        if (p == null) return new int[] {0, 0};
        int colour = m.flag("chroma") ? Draw.chroma() : m.argb("color");
        if (m == Modules.KEYS) return keys(g, client, m, colour);
        if (m == Modules.ARMOR) return armor(g, client, m, colour, preview);
        if (m == Modules.COMPASS) return compass(g, client, m, colour);
        if (m == Modules.INVENTORY) return inventory(g, client, m);
        if (m == Modules.OFFHAND) return offhand(g, client, m, colour, preview);
        List<String> out = new ArrayList<>();
        if (m.reader != null) {
            String line = m.reader.apply(client);
            if (line != null) out.add(line);
            else if (preview) out.add(m.name);
        } else if (m == Modules.FPS) out.add(client.getFps() + " FPS");
        else if (m == Modules.CPS) out.add(LEFT.size() + " | " + RIGHT.size() + " CPS");
        else if (m == Modules.PING) {
            PlayerInfo info = client.getConnection() == null ? null : client.getConnection().getPlayerInfo(p.getUUID());
            out.add((info == null ? "-" : String.valueOf(info.getLatency())) + " ms");
        } else if (m == Modules.COORDS) out.add("XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        else if (m == Modules.DIRECTION) out.add("Facing " + p.getDirection().getName());
        else if (m == Modules.CLOCK) out.add(LocalTime.now().format(CLOCK));
        else if (m == Modules.SESSION) {
            long s = (System.currentTimeMillis() - START) / 1000;
            out.add(String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
        } else if (m == Modules.SPEED) {
            double dx = p.getX() - p.xo;
            double dz = p.getZ() - p.zo;
            out.add(String.format(Locale.ROOT, "%.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
        } else if (m == Modules.TOTEMS) out.add("Totems " + count(p, Items.TOTEM_OF_UNDYING));
        else if (m == Modules.ARROWS) out.add("Arrows " + count(p, Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW));
        else if (m == Modules.CRYSTALS) out.add("Crystals " + count(p, Items.END_CRYSTAL));
        else if (m == Modules.GAPPLES) out.add("Gapples " + count(p, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE));
        else if (m == Modules.DURABILITY) {
            ItemStack held = p.getMainHandItem();
            if (held.isDamageableItem()) out.add("Durability " + (held.getMaxDamage() - held.getDamageValue()));
            else if (preview) out.add("Durability 1561");
        } else if (m == Modules.POTIONS) {
            for (MobEffectInstance e : p.getActiveEffects()) {
                int s = e.getDuration() / 20;
                String time = e.isInfiniteDuration() ? "**:**" : String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
                String level = e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "";
                out.add(e.getEffect().value().getDisplayName().getString() + level + "  " + time);
            }
            if (out.isEmpty() && preview) out.add("Speed 2  1:30");
        } else if (m == Modules.COOLDOWNS) {
            cooldown(out, client, p, "Pearl", Items.ENDER_PEARL);
            cooldown(out, client, p, "Gapple", Items.GOLDEN_APPLE);
            if (out.isEmpty() && preview) out.add("Pearl 60%");
        } else if (m == Modules.WARNINGS) {
            colour = 0xFFFF5555;
            if (p.getHealth() <= m.get("health") * 2) out.add("LOW HEALTH");
            if (p.getFoodData().getFoodLevel() <= m.get("food")) out.add("LOW FOOD");
            ItemStack held = p.getMainHandItem();
            if (held.isDamageableItem() && held.getMaxDamage() - held.getDamageValue() < held.getMaxDamage() / 10) {
                out.add("ITEM ALMOST BROKEN");
            }
            if (count(p, Items.TOTEM_OF_UNDYING) < m.get("totems")) out.add("LOW TOTEMS");
            if (out.isEmpty() && preview) out.add("LOW HEALTH");
        }
        if (preview || out.isEmpty()) return lines(g, client, m, out, colour);
        float grow = HudAnim.bump(m, out.get(0));
        if (m == Modules.WARNINGS && Anim.on(Modules.ANIM_HUD) && Modules.ANIM_HUD.flag("warn")) {
            float beat = Anim.wave(.7f);
            colour = Anim.mix(0xFFFF5555, 0xFFFFD0D0, beat * .5f + .5f);
            grow *= 1 + .06f * beat * Anim.bounce();
        }
        g.pose().pushMatrix();
        g.pose().scale(grow, grow);
        int[] size = lines(g, client, m, out, colour);
        g.pose().popMatrix();
        return size;
    }

    private static void cooldown(List<String> out, Minecraft client, LocalPlayer p, String label, Item item) {
        float left = p.getCooldowns().getCooldownPercent(new ItemStack(item),
                client.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        if (left > 0) out.add(label + " " + Math.round(left * 100) + "%");
    }

    static int count(LocalPlayer p, Item... items) {
        int count = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack stack = p.getInventory().getItem(i);
            for (Item item : items) {
                if (stack.is(item)) count += stack.getCount();
            }
        }
        return count;
    }

    private static void key(GuiGraphics g, Minecraft client, Module m, String label, boolean down,
            int x, int y, int w, int colour) {
        int alpha = (int) (m.get("opacity") * 255);
        float t = down ? 1 : 0;
        if (Anim.on(Modules.ANIM_HUD) && Modules.ANIM_HUD.flag("keys")) t = Anim.to("key." + label, t, t, down ? 40 : 12);
        g.pose().pushMatrix();
        g.pose().translate(x + w / 2f, y + 9);
        float shrink = 1 - .08f * t * Anim.bounce();
        g.pose().scale(shrink, shrink);
        g.pose().translate(-(x + w / 2f), -(y + 9));
        Draw.round(g, x, y, w, 18, Anim.mix(alpha << 24 | 0x0F131C, m.argb("pressed"), t));
        Draw.text(g, client.font, label, x + (w - Draw.width(client.font, label)) / 2, y + 5,
                Anim.mix(colour, 0xFF0F131C, t), false);
        g.pose().popMatrix();
    }

    private static int[] keys(GuiGraphics g, Minecraft client, Module m, int colour) {
        var o = client.options;
        key(g, client, m, "W", o.keyUp.isDown(), 20, 0, 18, colour);
        key(g, client, m, "A", o.keyLeft.isDown(), 0, 20, 18, colour);
        key(g, client, m, "S", o.keyDown.isDown(), 20, 20, 18, colour);
        key(g, client, m, "D", o.keyRight.isDown(), 40, 20, 18, colour);
        key(g, client, m, "LMB", o.keyAttack.isDown(), 0, 40, 28, colour);
        key(g, client, m, "RMB", o.keyUse.isDown(), 30, 40, 28, colour);
        key(g, client, m, "SPACE", o.keyJump.isDown(), 0, 60, 58, colour);
        return new int[] {58, 78};
    }

    private static int[] armor(GuiGraphics g, Minecraft client, Module m, int colour, boolean preview) {
        ItemStack[] sample = {new ItemStack(Items.NETHERITE_HELMET), new ItemStack(Items.NETHERITE_CHESTPLATE),
                new ItemStack(Items.NETHERITE_LEGGINGS), new ItemStack(Items.NETHERITE_BOOTS)};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean bare = true;
        for (EquipmentSlot slot : slots) bare &= client.player.getItemBySlot(slot).isEmpty();
        if (bare && !preview) return new int[] {0, 0};
        box(g, m, 0, 0, 52, 74);
        for (int i = 0; i < 4; i++) {
            ItemStack stack = bare ? sample[i] : client.player.getItemBySlot(slots[i]);
            if (stack.isEmpty()) continue;
            g.renderItem(stack, 3, 2 + i * 18);
            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                Draw.text(g, client.font, String.valueOf(left), 23, 6 + i * 18, colour, true);
            }
        }
        return new int[] {52, 74};
    }

    private static int[] compass(GuiGraphics g, Minecraft client, Module m, int colour) {
        box(g, m, 0, 0, 130, 16);
        String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        float yaw = client.player.getYRot();
        for (int i = 0; i < names.length; i++) {
            float offset = Mth.wrapDegrees(i * 45 - yaw);
            if (Math.abs(offset) > 80) continue;
            int x = 65 + Math.round(offset * .7f) - Draw.width(client.font, names[i]) / 2;
            Draw.text(g, client.font, names[i], x, 4, colour, true);
        }
        g.fill(65, 13, 66, 16, Draw.ACCENT);
        return new int[] {130, 16};
    }

    private static int[] inventory(GuiGraphics g, Minecraft client, Module m) {
        box(g, m, 0, 0, 164, 56);
        for (int i = 0; i < 27; i++) {
            ItemStack stack = client.player.getInventory().getItem(i + 9);
            int x = 2 + i % 9 * 18;
            int y = 2 + i / 9 * 18;
            g.renderItem(stack, x, y);
            g.renderItemDecorations(client.font, stack, x, y);
        }
        return new int[] {164, 56};
    }

    private static int[] offhand(GuiGraphics g, Minecraft client, Module m, int colour, boolean preview) {
        ItemStack stack = client.player.getOffhandItem();
        if (stack.isEmpty()) {
            if (!preview) return new int[] {0, 0};
            stack = new ItemStack(Items.TOTEM_OF_UNDYING);
        }
        String text = String.valueOf(Math.max(1, count(client.player, stack.getItem())));
        int w = 24 + Draw.width(client.font, text) + 4;
        box(g, m, 0, 0, w, 20);
        g.renderItem(stack, 3, 2);
        Draw.text(g, client.font, text, 24, 6, colour, true);
        return new int[] {w, 20};
    }

    /** Sampled once per frame, so clicks shorter than a frame can be missed. */
    private static void trackClicks(Minecraft client) {
        long now = System.currentTimeMillis();
        boolean left = client.screen == null && client.mouseHandler.isLeftPressed();
        boolean right = client.screen == null && client.mouseHandler.isRightPressed();
        if (left && !wasLeft) LEFT.addLast(now);
        if (right && !wasRight) RIGHT.addLast(now);
        wasLeft = left;
        wasRight = right;
        while (!LEFT.isEmpty() && now - LEFT.peekFirst() > 1000) LEFT.removeFirst();
        while (!RIGHT.isEmpty() && now - RIGHT.peekFirst() > 1000) RIGHT.removeFirst();
    }

    static void crosshair(GuiGraphics g) {
        Module m = Modules.CROSSHAIR;
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int len = (int) m.get("length");
        int gap = (int) m.get("gap") + HudAnim.bloom();
        int t = (int) m.get("thickness");
        int colour = m.flag("chroma") ? Draw.chroma() : m.argb("color");
        int a = -t / 2;
        int shape = m.pick("shape");
        g.pose().pushMatrix();
        g.pose().translate(cx + .5f, cy + .5f);
        g.pose().rotate(HudAnim.spin());
        g.pose().translate(-cx - .5f, -cy - .5f);
        if (shape == 0 || shape == 1) {
            bar(g, m, cx - gap - len, cy + a, len, t, colour);
            bar(g, m, cx + gap + 1, cy + a, len, t, colour);
            if (shape == 0) bar(g, m, cx + a, cy - gap - len, t, len, colour);
            bar(g, m, cx + a, cy + gap + 1, t, len, colour);
        } else if (shape == 3) {
            int r = gap + len;
            bar(g, m, cx - r, cy - r, r * 2 + 1, t, colour);
            bar(g, m, cx - r, cy + r + 1 - t, r * 2 + 1, t, colour);
            bar(g, m, cx - r, cy - r + t, t, r * 2 + 1 - t * 2, colour);
            bar(g, m, cx + r + 1 - t, cy - r + t, t, r * 2 + 1 - t * 2, colour);
        }
        if (shape == 2 || m.flag("dot")) bar(g, m, cx + a, cy + a, t, t, colour);
        g.pose().popMatrix();
    }

    private static void bar(GuiGraphics g, Module m, int x, int y, int w, int h, int colour) {
        if (m.flag("outline")) g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        g.fill(x, y, x + w, y + h, colour);
    }
}
