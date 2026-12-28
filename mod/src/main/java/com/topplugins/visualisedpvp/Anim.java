package com.topplugins.visualisedpvp;

import java.util.HashMap;
import java.util.Map;

/** Timing for every animation. Time based, so speed does not depend on the frame rate. Cosmetic only. */
final class Anim {
    private static final class Track {
        float value;
        long seen;
    }

    private static final Map<String, Track> TRACKS = new HashMap<>();
    /** Speed and overshoot for Default, Smooth, Fast and Minimal. Custom uses the sliders. */
    private static final float[][] PRESETS = {{1f, 1f}, {.6f, .5f}, {2f, .7f}, {2.5f, 0f}};

    private Anim() {}

    static boolean on(Module m) {
        return Modules.ANIMATIONS.enabled() && m.enabled();
    }

    static boolean minimal() {
        return Modules.ANIMATIONS.pick("preset") == 3;
    }

    static float speed() {
        int preset = Modules.ANIMATIONS.pick("preset");
        return preset < PRESETS.length ? PRESETS[preset][0] : (float) Modules.ANIMATIONS.get("speed");
    }

    static float bounce() {
        int preset = Modules.ANIMATIONS.pick("preset");
        return preset < PRESETS.length ? PRESETS[preset][1] : (float) Modules.ANIMATIONS.get("bounce");
    }

    /**
     * Moves the value stored under this key towards the target. A key that is new, or was not
     * drawn for half a second, starts from {@code from}.
     */
    static float to(String key, float target, float from, float rate) {
        long now = System.nanoTime();
        Track t = TRACKS.computeIfAbsent(key, k -> new Track());
        float seconds = (now - t.seen) / 1e9f;
        if (t.seen == 0 || seconds > .5f) {
            t.value = from;
            seconds = 0;
        }
        t.seen = now;
        t.value += (target - t.value) * (1 - (float) Math.exp(-rate * speed() * seconds));
        return t.value;
    }

    /** 0 to 1 over the given time, counted from a millisecond timestamp and scaled by the speed. */
    static float since(long start, float seconds) {
        return clamp((System.currentTimeMillis() - start) / 1000f * speed() / seconds);
    }

    static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }

    /** Ends at 1 after going slightly past it, by as much as the preset allows. */
    static float back(float t) {
        float c = 1.7f * bounce();
        float u = t - 1;
        return 1 + (c + 1) * u * u * u + c * u * u;
    }

    /** A value that swings between -1 and 1 once per period. */
    static float wave(float seconds) {
        long period = Math.max(1, (long) (seconds * 1000 / speed()));
        return (float) Math.sin(System.currentTimeMillis() % period / (double) period * Math.PI * 2);
    }

    static int mix(int a, int b, float t) {
        t = clamp(t);
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = a >>> shift & 255;
            int to = b >>> shift & 255;
            out |= Math.round(from + (to - from) * t) << shift;
        }
        return out;
    }

    static int alpha(int colour, float a) {
        return Math.round((colour >>> 24) * clamp(a)) << 24 | colour & 0xFFFFFF;
    }
}
