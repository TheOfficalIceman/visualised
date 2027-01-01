package com.topplugins.visualisedpvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Profiles stored in config/visualised_pvp/config.json. No Minecraft imports. */
public final class Config {
    /** Saved state of one module. Every setting is a number (toggles 0/1, colours ARGB). */
    public static final class State {
        public boolean enabled;
        public int x;
        public int y;
        public Map<String, Double> values = new LinkedHashMap<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public String profile = "Default";
    public Map<String, Map<String, State>> profiles = new LinkedHashMap<>();
    /** Unlocked CryVux cape. */
    public boolean cryvuxCape = false;

    public State state(Module module) {
        Map<String, State> states = profiles.computeIfAbsent(profile, k -> new LinkedHashMap<>());
        State s = states.get(module.id);
        if (s == null) {
            s = new State();
            s.enabled = module.defaultOn;
            s.x = module.defaultX;
            s.y = module.defaultY;
            states.put(module.id, s);
        }
        if (s.values == null) s.values = new LinkedHashMap<>();
        return s;
    }

    public void nextProfile() {
        List<String> names = new ArrayList<>(profiles.keySet());
        if (!names.isEmpty()) profile = names.get((names.indexOf(profile) + 1) % names.size());
    }

    /** Copies the current profile under a new name and switches to it. */
    public void newProfile() {
        int n = 2;
        while (profiles.containsKey("Profile " + n)) n++;
        Map<String, State> copy = new LinkedHashMap<>();
        profiles.getOrDefault(profile, Map.of()).forEach((id, old) -> {
            State s = new State();
            s.enabled = old.enabled;
            s.x = old.x;
            s.y = old.y;
            s.values.putAll(old.values);
            copy.put(id, s);
        });
        profile = "Profile " + n;
        profiles.put(profile, copy);
    }

    public void deleteProfile() {
        if (profiles.size() < 2) return;
        profiles.remove(profile);
        profile = profiles.keySet().iterator().next();
    }

    private void repair() {
        if (profiles == null) profiles = new LinkedHashMap<>();
        profiles.values().removeIf(v -> v == null);
        profiles.values().forEach(v -> v.values().removeIf(s -> s == null));
        if (profile == null) profile = "Default";
        profiles.computeIfAbsent(profile, k -> new LinkedHashMap<>());
    }

    public static Config defaults() {
        Config c = new Config();
        c.repair();
        return c;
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
