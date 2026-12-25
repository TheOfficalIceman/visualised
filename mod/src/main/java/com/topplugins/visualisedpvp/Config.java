package com.topplugins.visualisedpvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/** Settings stored in config/visualised_pvp/config.json. No Minecraft imports. */
public final class Config {
    public static final class Element {
        public boolean enabled = true;
        public int x;
        public int y;

        Element() {}

        Element(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean hideFire = false;
    public Map<String, Element> hud = new LinkedHashMap<>();

    public static Config defaults() {
        Config c = new Config();
        c.repair();
        return c;
    }

    /** Adds missing HUD entries and clamps bad positions. */
    void repair() {
        if (hud == null) hud = new LinkedHashMap<>();
        String[] ids = {"fps", "cps", "ping", "coords", "direction", "clock", "totems"};
        for (int i = 0; i < ids.length; i++) {
            Element e = hud.get(ids[i]);
            if (e == null) hud.put(ids[i], e = new Element(4, 4 + i * 12));
            e.x = Math.max(0, e.x);
            e.y = Math.max(0, e.y);
        }
    }

    /** A damaged file is kept as config.json.broken and defaults are used. */
    public static Config load(Path file) {
        if (!Files.exists(file)) return defaults();
        try {
            Config c = GSON.fromJson(Files.readString(file), Config.class);
            if (c == null) throw new IOException("empty config");
            c.repair();
            return c;
        } catch (IOException | RuntimeException ex) {
            try {
                Files.move(file, file.resolveSibling("config.json.broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // Defaults still apply if the backup cannot be written.
            }
            return defaults();
        }
    }

    public void save(Path file) {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling("config.json.tmp");
            Files.writeString(tmp, GSON.toJson(this));
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            System.err.println("[Visualised PvP] Could not save config: " + ex.getMessage());
        }
    }
}
