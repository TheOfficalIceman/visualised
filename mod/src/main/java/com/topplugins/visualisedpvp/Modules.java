package com.topplugins.visualisedpvp;

import java.util.ArrayList;
import java.util.List;

/** Every module the client has. */
public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static final String[] CATEGORIES = {"All", "HUD", "Visuals", "Items", "Utility"};

    private static Module add(String id, String name, String category, String description) {
        Module m = new Module(id, name, category, description);
        ALL.add(m);
        return m;
    }

    private static Module text(String id, String name, String description, int y) {
        return add(id, name, "HUD", description).hud(4, y);
    }

    public static final Module FPS = text("fps", "FPS", "Frames per second", 4).on();
    public static final Module CPS = text("cps", "CPS", "Left and right clicks per second", 20).on();
    public static final Module PING = text("ping", "Ping", "Delay to the server", 36).on();
    public static final Module COORDS = text("coords", "Coordinates", "Your block position", 52).on();
    public static final Module DIRECTION = text("direction", "Direction", "Which way you face", 68);
    public static final Module CLOCK = text("clock", "Clock", "Your local time", 84);
    public static final Module SESSION = text("session", "Session Time", "Time since the game started", 100);
    public static final Module SPEED = text("speed", "Speed", "Blocks per second", 116);
    public static final Module TOTEMS = text("totems", "Totem Counter", "Totems in your inventory", 132).on();
    public static final Module ARROWS = text("arrows", "Arrow Counter", "Arrows in your inventory", 148);
    public static final Module CRYSTALS = text("crystals", "Crystal Counter", "End crystals in your inventory", 164);
    public static final Module GAPPLES = text("gapples", "Gapple Counter", "Golden apples of both kinds", 180);
    public static final Module DURABILITY = text("durability", "Held Durability", "Uses left on your held item", 196);
    public static final Module KEYS = add("keystrokes", "Keystrokes", "HUD", "WASD, jump and mouse buttons")
            .hud(4, 214).on().color("pressed", "Pressed colour", 0xFF36C5CE);
    public static final Module ARMOR = add("armor", "Armor Status", "HUD", "Armor and durability").hud(100, 4).on();
    public static final Module POTIONS = add("potions", "Potion Effects", "HUD", "Effects and time left").hud(200, 4).on();
    public static final Module COOLDOWNS = add("cooldowns", "Cooldowns", "HUD", "Pearl and golden apple cooldowns").hud(100, 100).on();
    public static final Module WARNINGS = add("warnings", "Warnings", "HUD", "Low health, food and durability").hud(150, 40).on()
            .slider("health", "Health (hearts)", 4, 1, 10, .5).slider("food", "Food points", 6, 1, 20, 1);

    public static final Module CROSSHAIR = add("crosshair", "Custom Crosshair", "Visuals", "Your own crosshair")
            .color("color", "Colour", 0xFF36C5CE).slider("length", "Length", 4, 0, 12, 1)
            .slider("gap", "Gap", 2, 0, 8, 1).slider("thickness", "Thickness", 1, 1, 4, 1).toggle("dot", "Centre dot", false);
    public static final Module FIRE = add("fire", "Fire", "Visuals", "Lower or hide the fire overlay")
            .slider("lower", "Lower by", .3, 0, .6, .02).toggle("hide", "Hide completely", false);
    public static final Module NO_HURT = add("nohurt", "No Hurt Shake", "Visuals", "Stops the camera tilt when hit");
    public static final Module NO_TOTEM = add("nototem", "No Totem Pop", "Visuals", "Hides the large totem animation");

    public static final Module ITEMS = add("itemsize", "Item Size", "Items", "Smaller held items, tools unchanged")
            .slider("totem", "Totem", .7, .3, 1.5, .05).slider("gapple", "Golden apples", 1, .3, 1.5, .05)
            .slider("crystal", "End crystal", 1, .3, 1.5, .05).slider("pearl", "Ender pearl", 1, .3, 1.5, .05)
            .slider("obsidian", "Obsidian", 1, .3, 1.5, .05).slider("cobweb", "Cobweb", 1, .3, 1.5, .05)
            .slider("potion", "Potions and XP", 1, .3, 1.5, .05).slider("throwable", "Snowballs and eggs", 1, .3, 1.5, .05);
    public static final Module SHIELD = add("shield", "Low Shield", "Items", "Move and resize your shield")
            .slider("size", "Size", .85, .4, 1.2, .05).slider("lower", "Lower by", .2, 0, .6, .02);

    public static final Module ZOOM = add("zoom", "Zoom", "Utility", "Hold C to zoom").on()
            .slider("factor", "Zoom", 4, 2, 10, .5).toggle("smooth", "Smooth", true);
    public static final Module SPRINT = add("sprint", "Toggle Sprint", "Utility", "Sprint without holding the key");

    private Modules() {}
}
