package com.topplugins.visualisedpvp;

import net.minecraft.client.KeyMapping;

public final class Zoom {
    static KeyMapping key;
    private static float current = 1;
    private static long last = System.nanoTime();

    private Zoom() {}

    /** Applies the zoom to the field of view, easing over time. */
    public static float apply(float fov) {
        boolean held = key != null && key.isDown() && Modules.ZOOM.enabled();
        float target = held ? (float) Modules.ZOOM.get("factor") : 1;
        long now = System.nanoTime();
        float seconds = Math.min(.1f, (now - last) / 1e9f);
        last = now;
        if (Modules.ZOOM.flag("smooth")) current += (target - current) * Math.min(1, seconds * 14);
        else current = target;
        return fov / current;
    }
}
