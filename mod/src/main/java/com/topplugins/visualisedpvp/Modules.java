package com.topplugins.visualisedpvp;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

/** Every module the client has. */
public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static final String[] CATEGORIES = {"All", "HUD", "PvP", "World", "Visuals", "Items", "Utility", "Animations", "CryVux"};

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
        Module m = add(id, name, category, description).hud(100 + i / 10 % 5 * 80, 60 + i % 10 * 16);
        m.reader = reader;
        return m;
    }

    static {
        info("shields", "Shield Counter", "PvP", "Shields carried", c -> Readouts.count(c, "Shields", Items.SHIELD));
        info("windcharges", "Wind Charges", "PvP", "Wind charges carried", c -> Readouts.count(c, "Wind", Items.WIND_CHARGE));
        info("anchors", "Anchor Counter", "PvP", "Respawn anchors carried", c -> Readouts.count(c, "Anchors", Items.RESPAWN_ANCHOR));
        info("glowstone", "Glowstone Counter", "PvP", "Glowstone for anchors", c -> Readouts.count(c, "Glowstone", Items.GLOWSTONE));
        info("tnt", "TNT Counter", "PvP", "TNT carried", c -> Readouts.count(c, "TNT", Items.TNT));
        info("chorus", "Chorus Counter", "PvP", "Chorus fruit carried", c -> Readouts.count(c, "Chorus", Items.CHORUS_FRUIT));
        info("rockets", "Rocket Counter", "World", "Firework rockets carried", c -> Readouts.count(c, "Rockets", Items.FIREWORK_ROCKET));
        info("water", "Water Buckets", "PvP", "Water buckets carried", c -> Readouts.count(c, "Water", Items.WATER_BUCKET));
        info("lava", "Lava Buckets", "PvP", "Lava buckets carried", c -> Readouts.count(c, "Lava", Items.LAVA_BUCKET));
        info("snowballs", "Snowball Counter", "PvP", "Snowballs carried", c -> Readouts.count(c, "Snowballs", Items.SNOWBALL));
        info("trialkeys", "Trial Keys", "World", "Trial keys carried", c -> Readouts.count(c, "Trial keys", Items.TRIAL_KEY));
        info("ominouskeys", "Ominous Keys", "World", "Ominous keys carried", c -> Readouts.count(c, "Ominous keys", Items.OMINOUS_TRIAL_KEY));
        info("precise", "Precise Position", "World", "Coordinates with decimals", Readouts::precise);
        info("axis", "Facing Axis", "World", "Which axis you look along", Readouts::axis);
        info("movement", "Movement State", "HUD", "Sprint, sneak, swim or fly", Readouts::movement);
        info("fall", "Fall Distance", "World", "Blocks fallen so far", Readouts::fall);
        info("air", "Air Supply", "PvP", "Breath left underwater", Readouts::air);
        info("absorption", "Absorption", "PvP", "Golden hearts you have", Readouts::absorption);
        info("hunger", "Food Level", "PvP", "Food points out of 20", Readouts::hunger);
        info("slot", "Hotbar Slot", "HUD", "Selected slot number", Readouts::slot);
        info("reachblock", "Block Distance", "World", "Distance to aimed block", Readouts::blockDistance);
        info("weather", "Weather", "World", "Clear, rain or thunder", Readouts::weather);
        info("dimension", "Dimension", "World", "Which dimension you are in", Readouts::dimension);
        info("gametime", "World Time", "World", "Time of day in the world", Readouts::worldTime);
        info("gamemode", "Game Mode", "HUD", "Your current game mode", Readouts::gameMode);
        info("elytra", "Elytra Durability", "World", "Uses left on your elytra", Readouts::elytra);
        info("distance", "Distance Travelled", "HUD", "Blocks moved this session", Readouts::distance);
        info("jumps", "Jump Counter", "HUD", "Jumps this session", Readouts::jumps);
        info("attacks", "Attack Counter", "PvP", "Attacks this session", Readouts::attacks);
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
        info("helmet", "Helmet Durability", "PvP", "Uses left on your helmet", c -> Readouts.wear(c, "Helmet", EquipmentSlot.HEAD));
        info("chestplate", "Chestplate Durability", "PvP", "Uses left on your chestplate", c -> Readouts.wear(c, "Chest", EquipmentSlot.CHEST));
        info("leggings", "Leggings Durability", "PvP", "Uses left on your leggings", c -> Readouts.wear(c, "Legs", EquipmentSlot.LEGS));
        info("boots", "Boots Durability", "PvP", "Uses left on your boots", c -> Readouts.wear(c, "Boots", EquipmentSlot.FEET));
        info("offhandwear", "Offhand Durability", "PvP", "Uses left in your offhand", c -> Readouts.wear(c, "Offhand", EquipmentSlot.OFFHAND));
        info("charge", "Attack Charge", "PvP", "How ready your swing is", Readouts::charge);
        info("vertical", "Vertical Speed", "World", "Blocks per second up or down", Readouts::vertical);
        info("nightfall", "Night Timer", "World", "Time until night or day", Readouts::nightfall);
        info("maces", "Mace Counter", "PvP", "Maces carried", c -> Readouts.count(c, "Maces", Items.MACE));
        info("tridents", "Trident Counter", "PvP", "Tridents carried", c -> Readouts.count(c, "Tridents", Items.TRIDENT));
        info("enderchests", "Ender Chests", "PvP", "Ender chests carried", c -> Readouts.count(c, "Echests", Items.ENDER_CHEST));
        info("milk", "Milk Buckets", "PvP", "Milk buckets carried", c -> Readouts.count(c, "Milk", Items.MILK_BUCKET));
        info("elytras", "Elytra Counter", "World", "Elytra carried", c -> Readouts.count(c, "Elytra", Items.ELYTRA));
        info("torches", "Torch Counter", "World", "Torches carried", c -> Readouts.count(c, "Torches", Items.TORCH, Items.SOUL_TORCH));
        info("diamonds", "Diamond Counter", "World", "Diamonds carried", c -> Readouts.count(c, "Diamonds", Items.DIAMOND));
        info("emeralds", "Emerald Counter", "World", "Emeralds carried", c -> Readouts.count(c, "Emeralds", Items.EMERALD));
        info("netherite", "Netherite Ingots", "World", "Netherite ingots carried", c -> Readouts.count(c, "Netherite", Items.NETHERITE_INGOT));
        info("breezerods", "Breeze Rods", "World", "Breeze rods carried", c -> Readouts.count(c, "Rods", Items.BREEZE_ROD));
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
            .choice("accent", "Theme", "Night", "Amethyst", "Emerald", "Gold", "Rose", "Mono")
            .slider("columns", "Columns", 2, 1, 3, 1)
            .slider("width", "Menu width", 430, 360, 560, 10)
            .slider("height", "Menu height", 250, 200, 340, 10)
            .slider("opacity", "Panel opacity", .96, .4, 1, .02)
            .slider("corners", "Roundness", 8, 0, 12, 1)
            .toggle("smoothfont", "Smooth font", true)
            .toggle("descriptions", "Card descriptions", true);

    public static final Module HEALTH_TINT = add("healthtint", "Low Health Tint", "PvP", "Red edges when health is low")
            .slider("health", "Health (hearts)", 4, 1, 10, .5).slider("strength", "Strength", .5, .1, 1, .05);
    public static final Module HEARTBEAT = add("heartbeat", "Heartbeat", "PvP", "Sound while health is low")
            .slider("health", "Health (hearts)", 4, 1, 10, .5).slider("volume", "Volume", .6, .1, 1, .05);
    public static final Module CINEMA = add("cinema", "Cinematic Bars", "Visuals", "Black bars for recording")
            .slider("size", "Height", 10, 4, 25, 1);
    public static final Module NO_HELD_NAME = add("noheldname", "Hide Item Popup", "Visuals", "Name above the hotbar");
    public static final Module NO_SUBTITLES = add("nosubtitles", "Hide Subtitles", "Visuals", "Sound captions");

    public static final Module ANIMATIONS = add("animations", "Animations", "Animations", "Master switch and presets").on()
            .choice("preset", "Preset", "Default", "Smooth", "Fast", "Minimal", "Custom")
            .slider("speed", "Custom speed", 1, .3, 3, .1).slider("bounce", "Custom bounce", 1, 0, 2, .1);
    public static final Module ANIM_GUI = add("animgui", "GUI Animations", "Animations", "Menu opening and movement").on()
            .choice("open", "Menu opening", "Pop", "Slide up", "Drop in", "Slide in", "None")
            .toggle("cards", "Cards slide in", true).toggle("hover", "Hover effects", true)
            .toggle("switches", "Sliding switches", true).toggle("scroll", "Smooth scrolling", true)
            .toggle("title", "Title screen", true);
    public static final Module ANIM_HUD = add("animhud", "HUD Animations", "Animations", "Slide in, bounce and fades").on()
            .toggle("enter", "Slide in", true).toggle("bump", "Counter bounce", true)
            .toggle("keys", "Keystroke fade", true).toggle("warn", "Pulsing warnings", true)
            .toggle("screen", "Fading screen effects", true);
    public static final Module ANIM_ITEM = add("animitem", "Item Animations", "Animations", "Switching and swinging").on()
            .choice("switching", "Switch item", "Pop", "Spin", "Flip", "Rise", "Vanilla")
            .choice("swing", "Swing", "Vanilla", "Spin", "Flick", "Twist")
            .toggle("idle", "Idle floating", false);
    public static final Module ANIM_EAT = add("animeat", "Eating Animations", "Animations", "While eating or drinking").on()
            .choice("style", "Style", "Wobble", "Spin", "Pulse", "Vanilla")
            .slider("strength", "Strength", 1, .3, 2, .1);
    public static final Module ANIM_SHIELD = add("animshield", "Shield Animations", "Animations", "Raising and holding").on()
            .toggle("raise", "Bounce when raised", true).toggle("sway", "Sway while blocking", false);
    public static final Module ANIM_TOTEM = add("animtotem", "Totem Animations", "Animations", "Held totem and your pops").on()
            .choice("held", "Held totem", "Float", "Spin", "Pulse", "Vanilla")
            .choice("pop", "Your totem pop", "None", "Burst", "Rain", "Ring").startAt(1)
            .slider("amount", "Pieces", 14, 4, 40, 1).slider("size", "Piece size", 1.2, .5, 3, .1);
    public static final Module ANIM_CROSSHAIR = add("animcrosshair", "Crosshair Animations", "Animations", "Custom crosshair on attack").on()
            .slider("bloom", "Open on attack", 3, 0, 8, 1).toggle("spin", "Spin on attack", false);
    public static final Module HIT_MARKER = add("hitmarker", "Hit Marker", "Animations", "Animated marks on attack")
            .color("color", "Colour", 0xFFF1F3F7).slider("size", "Length", 4, 2, 8, 1);

    private Modules() {}
}
