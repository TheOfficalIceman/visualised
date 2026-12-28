package com.topplugins.visualisedpvp;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;

/** One feature with its settings. */
public final class Module {
    public enum Kind { TOGGLE, SLIDER, COLOR, CHOICE }

    /** Every value is a number; a choice stores the index of the chosen option. */
    public record Setting(String id, String name, Kind kind, double def, double min, double max, double step,
            List<String> options) {
        Setting(String id, String name, Kind kind, double def, double min, double max, double step) {
            this(id, name, kind, def, min, max, step, List.of());
        }
    }

    public final String id;
    public final String name;
    public final String category;
    public final String description;
    public final List<Setting> settings = new ArrayList<>();
    public boolean defaultOn;
    public boolean hud;
    public int defaultX;
    public int defaultY;
    /** Text for a one-line HUD module, or null when there is nothing to show. */
    Function<Minecraft, String> reader;

    Module(String id, String name, String category, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
    }

    Module on() {
        defaultOn = true;
        return this;
    }

    Module hud(int x, int y) {
        hud = true;
        defaultX = x;
        defaultY = y;
        slider("scale", "Size", 1, .5, 2.5, .05);
        color("color", "Text colour", 0xFFF1F3F7);
        toggle("background", "Background", true);
        slider("opacity", "Background opacity", .55, 0, 1, .05);
        choice("frame", "Frame", "None", "Outline", "Side bar");
        slider("padding", "Padding", 4, 1, 8, 1);
        toggle("shadow", "Text shadow", true);
        toggle("chroma", "Rainbow text", false);
        toggle("brackets", "[Brackets]", false);
        return this;
    }

    Module toggle(String sid, String label, boolean def) {
        settings.add(new Setting(sid, label, Kind.TOGGLE, def ? 1 : 0, 0, 1, 1));
        return this;
    }

    Module slider(String sid, String label, double def, double min, double max, double step) {
        settings.add(new Setting(sid, label, Kind.SLIDER, def, min, max, step));
        return this;
    }

    Module color(String sid, String label, int argb) {
        settings.add(new Setting(sid, label, Kind.COLOR, argb, 0, 0, 0));
        return this;
    }

    Module choice(String sid, String label, String... options) {
        settings.add(new Setting(sid, label, Kind.CHOICE, 0, 0, options.length - 1, 1, List.of(options)));
        return this;
    }

    /** Sets the default of the choice added last. */
    Module startAt(int index) {
        Setting s = settings.remove(settings.size() - 1);
        settings.add(new Setting(s.id(), s.name(), s.kind(), index, s.min(), s.max(), s.step(), s.options()));
        return this;
    }

    /** The index of the chosen option. */
    public int pick(String sid) {
        return (int) get(sid);
    }

    public boolean enabled() {
        return VisualisedPvp.config.state(this).enabled;
    }

    public void setEnabled(boolean value) {
        VisualisedPvp.config.state(this).enabled = value;
    }

    public double get(String sid) {
        Double saved = VisualisedPvp.config.state(this).values.get(sid);
        for (Setting s : settings) {
            if (!s.id().equals(sid)) continue;
            if (saved == null || !Double.isFinite(saved)) return s.def();
            return s.kind() == Kind.SLIDER || s.kind() == Kind.CHOICE ? Math.max(s.min(), Math.min(s.max(), saved)) : saved;
        }
        throw new IllegalArgumentException(sid);
    }

    public void set(String sid, double value) {
        VisualisedPvp.config.state(this).values.put(sid, value);
    }

    public boolean flag(String sid) {
        return get(sid) != 0;
    }

    public int argb(String sid) {
        return (int) (long) get(sid);
    }
}
