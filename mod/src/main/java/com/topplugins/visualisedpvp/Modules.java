package com.topplugins.visualisedpvp;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

/** Every module the client has. */
public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static final String[] CATEGORIES = {"All", "HUD", "PvP", "World", "Visuals", "Items", "Utility"};

    private static Module add(String id, String name, String category, String description) {
        Module m = new Module(id, name, category, description);
        ALL.add(m);
        return m;
    }

    private static Module text(String id, String name, String description, int y) {
        return add(id, name, "HUD", description).hud(4, y);
    }

    public static final Module FPS = text("fps", "FPS", "Frames per second", 4).on();
    public static final Module CPS = text("cps", "CPS", "Clicks per second", 20).on();
    public static final Module PING = text("ping", "Ping", "Delay to the server", 36).on();
    public static final Module COORDS = text("coords", "Coordinates", "Your block position", 52).on();
    public static final Module DIRECTION = text("direction", "Direction", "Which way you face", 68);
    public static final Module CLOCK = text("clock", "Clock", "Your local time", 84);
    public static final Module SESSION = text("session", "Session Time", "Time played", 100);
    public static final Module SPEED = text("speed", "Speed", "Blocks per second", 116);
    public static final Module TOTEMS = text("totems", "Totem Counter", "Totems in your inventory", 132).on();
    public static final Module ARROWS = text("arrows", "Arrow Counter", "Arrows in your inventory", 148);
    public static final Module CRYSTALS = text("crystals", "Crystal Counter", "End crystals in your inventory", 164);
    public static final Module GAPPLES = text("gapples", "Gapple Counter", "Golden apples of both kinds", 180);
    public static final Module DURABILITY = text("durability", "Held Durability", "Uses left on your held item", 196);
    public static final Module KEYS = add("keystrokes", "Keystrokes", "HUD", "WASD, jump and mouse buttons")
            .hud(4, 214).on().color("pressed", "Pressed colour", 0xFFFFC46B);
    public static final Module ARMOR = add("armor", "Armor Status", "HUD", "Armor and durability").hud(100, 4).on();
    public static final Module POTIONS = add("potions", "Potion Effects", "HUD", "Effects and time left").hud(200, 4).on();
    public static final Module COOLDOWNS = add("cooldowns", "Cooldowns", "HUD", "Pearl and golden apple cooldowns").hud(100, 100).on();
    public static final Module WARNINGS = add("warnings", "Warnings", "HUD", "Low health, food and durability").hud(150, 40).on()
            .slider("health", "Health (hearts)", 4, 1, 10, .5).slider("food", "Food points", 6, 1, 20, 1)
            .slider("totems", "Totems (0 is off)", 0, 0, 10, 1);

    public static final Module CROSSHAIR = add("crosshair", "Custom Crosshair", "Visuals", "Your own crosshair")
            .color("color", "Colour", 0xFFFFC46B).slider("length", "Length", 4, 0, 12, 1)
            .slider("gap", "Gap", 2, 0, 8, 1).slider("thickness", "Thickness", 1, 1, 4, 1).toggle("dot", "Centre dot", false)
            .choice("shape", "Shape", "Cross", "T shape", "Dot", "Box")
            .toggle("outline", "Black outline", false).toggle("chroma", "Rainbow", false);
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

    private static int slot;

    /** A one-line readout, placed on a grid so new ones do not land on top of each other. */
    private static Module info(String id, String name, String category, String description,
            Function<Minecraft, String> reader) {
        int i = slot++;
        Module m = add(id, name, category, description).hud(100 + i / 8 * 90, 90 + i % 8 * 16);
        m.reader = reader;
        return m;
    }

    static {
        info("memory", "Memory", "HUD", "Game memory in use", Readouts::memory);
        info("frametime", "Frame Time", "HUD", "Milliseconds per frame", Readouts::frameTime);
        info("date", "Date", "HUD", "Today's date", Readouts::date);
        info("server", "Server Address", "HUD", "The server you are on", Readouts::server);
        info("players", "Player Count", "HUD", "Players in the tab list", Readouts::players);
        info("health", "Health", "PvP", "Hearts including absorption", Readouts::health);
        info("saturation", "Saturation", "PvP", "Hidden food value", Readouts::saturation);
        info("armorpoints", "Armor Points", "PvP", "Your armor value", Readouts::armorPoints);
        info("combo", "Combo", "PvP", "Attacks since you were hit", Readouts::combo);
        info("pops", "Totem Pops", "PvP", "Pops seen this session", Readouts::pops);
        info("pearls", "Pearl Counter", "PvP", "Ender pearls carried", c -> Readouts.count(c, "Pearls", Items.ENDER_PEARL));
        info("xpbottles", "XP Bottles", "PvP", "Bottles o' Enchanting carried", c -> Readouts.count(c, "XP", Items.EXPERIENCE_BOTTLE));
        info("potioncount", "Potion Counter", "PvP", "Potions carried", c -> Readouts.count(c, "Potions", Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION));
        info("cobwebs", "Cobweb Counter", "PvP", "Cobwebs carried", c -> Readouts.count(c, "Webs", Items.COBWEB));
        info("obsidian", "Obsidian Counter", "PvP", "Obsidian carried", c -> Readouts.count(c, "Obsidian", Items.OBSIDIAN));
        info("food", "Food Counter", "PvP", "Food items carried", Readouts::food);
        info("blocks", "Block Counter", "PvP", "Placeable blocks carried", Readouts::blocks);
        info("slots", "Free Slots", "PvP", "Empty inventory slots", Readouts::freeSlots);
        info("day", "Day Counter", "World", "Days passed in this world", Readouts::day);
        info("biome", "Biome", "World", "Where you are standing", Readouts::biome);
        info("light", "Light Level", "World", "Light at your feet", Readouts::light);
        info("angles", "Yaw and Pitch", "World", "Exact look angles", Readouts::angles);
        info("chunk", "Chunk", "World", "Your chunk position", Readouts::chunk);
        info("nether", "Portal Coords", "World", "Matching Nether or Overworld spot", Readouts::nether);
        info("lookat", "Looking At", "World", "Name of the block or mob", Readouts::lookingAt);
        info("held", "Held Item Name", "World", "What is in your hand", Readouts::held);
        info("death", "Last Death", "World", "Where you last died", Readouts::lastDeath);
        info("xp", "Experience", "World", "Level and progress", Readouts::experience);
    }

    public static final Module COMPASS = add("compass", "Compass Bar", "HUD", "Scrolling compass").hud(150, 2);
    public static final Module INVENTORY = add("inventory", "Inventory View", "HUD", "Your backpack on screen").hud(4, 130);
    public static final Module OFFHAND = add("offhand", "Offhand Display", "PvP", "Item and count in offhand").hud(100, 60);

    public static final Module HIT_PARTICLES = add("hitparticles", "Hit Particles", "PvP", "Extra particles on attack")
            .toggle("crit", "Critical", true).toggle("magic", "Enchanted", false).slider("amount", "Amount", 1, 1, 4, 1);
    public static final Module HIT_SOUND = add("hitsound", "Hit Sound", "PvP", "Ding when you attack")
            .slider("volume", "Volume", .5, .1, 1, .05).slider("pitch", "Pitch", 1, .5, 2, .05);
    public static final Module POP_SOUND = add("popsound", "Pop Sound", "PvP", "Chime when a totem pops")
            .slider("volume", "Volume", .7, .1, 1, .05);

    public static final Module NO_BOB = add("nobob", "No View Bobbing", "Visuals", "Keeps the camera still");
    public static final Module NO_OVERLAYS = add("nooverlays", "No Overlays", "Visuals", "Pumpkin, spyglass, portal, vignette");
    public static final Module NO_BOSSBAR = add("nobossbar", "Hide Boss Bars", "Visuals", "Removes boss bars");
    public static final Module NO_SCOREBOARD = add("noscoreboard", "Hide Scoreboard", "Visuals", "Removes the sidebar");
    public static final Module NO_EFFECT_ICONS = add("noeffecticons", "Hide Effect Icons", "Visuals", "Vanilla potion icons");
    public static final Module NO_TITLES = add("notitles", "Hide Titles", "Visuals", "Big centre text");
    public static final Module NO_ACTIONBAR = add("noactionbar", "Hide Action Bar", "Visuals", "Text above the hotbar");
    public static final Module CLEAR_WEATHER = add("clearweather", "Clear Weather", "World", "No rain or thunder visuals");

    public static final Module SNEAK = add("sneak", "Toggle Sneak", "Utility", "Stay crouched");
    public static final Module DEATH_MESSAGE = add("deathmessage", "Death Coordinates", "Utility", "Tells you where you died").on();
    public static final Module COPY_COORDS = add("copycoords", "Copy Coordinates", "Utility", "Bind a key in Controls").on();

    public static final Module THEME = add("theme", "Menu Style", "Utility", "Theme and layout of this menu").on()
            .choice("accent", "Theme", "Copper", "Ominous", "Patina", "Diamond", "Gold", "Redstone")
            .slider("columns", "Columns", 2, 1, 3, 1)
            .slider("width", "Menu width", 430, 360, 560, 10)
            .slider("height", "Menu height", 250, 200, 340, 10)
            .slider("opacity", "Panel opacity", .96, .4, 1, .02)
            .toggle("rivets", "Corner rivets", true)
            .toggle("descriptions", "Card descriptions", true);

    private Modules() {}
}
