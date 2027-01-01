"""Writes the website pages. Run: python3 build.py"""
import html
import re
from pathlib import Path

HERE = Path(__file__).parent
DISCORD = "https://discord.gg/RvDHRr9vjA"
CLIENT_DISCORD = "https://discord.gg/RvDHRr9vjA"
SMP_DISCORD = "https://discord.gg/x6hkQPfnrW"
NAV = [("index", "Home"), ("features", "Features"), ("download", "Download"), ("changelog", "Changelog"),
       ("about", "About"), ("discord", "Discord")]
MORE = [("fps", "FPS Optimization"), ("screenshots", "Screenshots"), ("faq", "FAQ"), ("security", "Security"),
        ("privacy", "Privacy")]
SCENES = {"index": "world home", "changelog": "chamber", "download": "chamber"}
LOGO = '<img class="v" src="assets/logo.png" alt="">'
CHAT = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 5h16v11H10l-6 4zM9 10.500h.01M15 10.500h.01"/></svg>'


def navbar(current):
    links = "".join(f'<a href="{s}.html" data-key="{i}"{" aria-current=page" if s == current else ""}>{t}</a>'
                    for i, (s, t) in enumerate(NAV, 1))
    return (f'<header><nav class="nav" aria-label="Pages"><a class="logo" href="index.html">{LOGO}<span>Visualised PvP</span></a>'
            f'<div class="links">{links}</div><a class="chat" href="{DISCORD}" aria-label="Join our Discord">{CHAT}</a></nav></header>')


def button(href, text):
    return f'<a class="button" href="{href}">{text}</a>'


PAGES = {}
WORLD = '<script src="world3d.js"></script>'

# The module list is read from the mod's source, so the site cannot advertise a module that does not exist.
# Which real block replaces each of our own icons.
CUBES = {"grass": "grass_block_top,grass_block_side", "bulb": "copper_bulb_lit", "soul": "amethyst_block",
         "copper": "cut_copper", "patina": "oxidized_cut_copper", "log": "oak_log_top,oak_log", "red": "redstone_block"}
def block_icon(name, lazy=True):
    return f'<img src="assets/ic_{name}.png" data-cube="{CUBES[name]}" alt="">'


SOURCE = (HERE.parent / "mod/src/main/java/com/topplugins/visualisedpvp/Modules.java").read_text()
MODULES = [(n, c, d) for n, c, d in re.findall(r'\b(?:add|info)\("[a-z]+", "([^"]+)", "([^"]+)", "([^"]+)"', SOURCE) if n != "Menu Style"]
MODULES += [(n, "HUD", d) for n, d in re.findall(r'\btext\("[a-z]+", "([^"]+)", "([^"]+)"', SOURCE)]
CATEGORIES = ["All", "HUD", "PvP", "World", "Visuals", "Items", "Utility", "Animations", "CryVux"]
BLOCKS = {"HUD": "bulb", "PvP": "red", "World": "grass", "Visuals": "soul", "Items": "copper", "Utility": "patina",
          "Animations": "soul", "CryVux": "soul"}


def module_browser():
    chips = "".join(f'<button type="button" data-cat="{c}" aria-pressed="{str(c == "All").lower()}">{c}</button>'
                    for c in CATEGORIES)
    cards = "".join(f'<li data-cat="{c}">{block_icon(BLOCKS[c])}'
                    f'<div><b>{html.escape(n)}</b><small>{html.escape(d)}</small></div></li>' for n, c, d in sorted(MODULES))
    return f'''<div class="browser"><div class="chips">{chips}<input type="search" aria-label="Search modules" placeholder="Search {len(MODULES)} modules"></div>
<ul class="modules">{cards}</ul><p class="none" hidden>No module matches.</p></div><script src="modules.js"></script>'''


def feature(icon, title, text):
    return f'<article class="feature">{block_icon(icon)}<h3>{title}</h3><p>{text}</p></article>'


def shot(file, caption):
    return f'<figure><a href="assets/shots/{file}"><img src="assets/shots/{file}" alt="{caption}" loading="lazy"></a><figcaption>{caption}</figcaption></figure>'


def hud_demo():
    items = [("fps", "FPS", "<b></b> FPS", 2, 4, True), ("coords", "Coordinates", "XYZ 128 64 -302", 2, 16, True),
             ("keys", "Keystrokes", '<i data-code="KeyW">W</i><i data-code="KeyA">A</i><i data-code="KeyS">S</i><i data-code="KeyD">D</i><i data-code="Space">Space</i>', 2, 55, True),
             ("compass", "Compass", "W · NW · N · NE · E", 36, 3, False), ("totems", "Totem counter", '<img src="assets/ic_bulb.png" data-item="totem_of_undying" alt="">Totems 4', 76, 70, True),
             ("cross", "Crosshair", "+", 49, 45, False)]
    bulbs = "".join(f'<button type="button" class="switch" data-for="{k}" aria-pressed="{str(on).lower()}"><i></i>{name}</button>'
                    for k, name, _, _, _, on in items)
    boxes = "".join(f'<div class="hud hud-{k}" data-hud="{k}" style="left:{x}%;top:{y}%"{"" if on else " hidden"}>{body}</div>'
                    for k, _, body, x, y, on in items)
    return f'<div class="demo plate"><div class="screen">{boxes}</div><div class="switches">{bulbs}</div></div>'


SHOTS = [("title.png", "The title screen, captured in game"), ("menu.png", "The Right Shift menu, captured in game"), ("settings.png", "Settings for one module, captured in game"),
         ("item-size.png", "Item size sliders, captured in game"), ("launcher.png", "Launcher home, shown with demo data")]

PAGES["index"] = f"""<section class="hero">{LOGO}<h1>Visualised PvP</h1><p>Your PvP experience, your way.</p>
<div class="actions"><a class="button primary enter" href="download.html"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 4v11m-5-5 5 5 5-5M5 20h14"/></svg>Download</a>
<a class="button enter" href="changelog.html"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 6c-2-1.500-5-1.500-8-.5V18c3-1 6-1 8 .5 2-1.500 5-1.500 8-.5V5.500C17 4.500 14 4.500 12 6zm0 0v12.500"/></svg>Changelog</a></div>
<small>Made By Visualised</small><a class="scroll" href="#more">Explore &#8964;</a></section>
<div class="land" id="more">
<section class="band"><div class="wrap"><h2>Watch the trailer</h2><video controls preload="none" poster="assets/trailer.jpg" src="assets/trailer.mp4"></video></div></section>
<section class="band"><div class="wrap"><h2>Light up your HUD</h2>
<p class="lead">Flip a switch, then drag what appears. Your keyboard drives the keystrokes. This is a preview in your browser with sample values.</p>
{hud_demo()}</div></section>
<section class="band"><div class="wrap"><h2>What you get</h2><div class="shelf">
{feature("bulb", "HUD editor", "Drag, resize and recolour every HUD module, with centre snapping.")}
{feature("red", "PvP counters", "Totems, pearls, crystals, pops, combo, cooldowns and low warnings.")}
{feature("soul", "Clean screen", "Low fire, low shield, small items, no hurt shake and hidden overlays.")}
{feature("grass", "World info", "Coordinates, biome, light, portal spot, compass and last death.")}
{feature("copper", "Your profiles", "Keep a different setup for each way you play.")}
{feature("patina", "Launcher", "A Play button, Modrinth installs, mod switches, video presets with undo and world backups.")}
</div></div></section>
<section class="band"><div class="wrap"><h2>All {len(MODULES)} modules</h2>{module_browser()}</div></section>
<section class="band"><div class="wrap"><h2>Screens</h2><div class="gallery">{"".join(shot(*x) for x in SHOTS)}</div></div></section>
<section class="band"><div class="wrap center"><h2>Open a vault</h2><p class="lead">The download page shows the builds that have been published.</p>
<p><a class="button primary enter" href="download.html">Go to the Trial Chamber</a> <a class="button" href="{DISCORD}">Join our Discord</a></p></div></section></div>
<script src="hud.js"></script>"""

PAGES["download"] = f"""<section class="stage"><h1>Download Visualised PvP</h1>
<p>Click the Trial Vault to get the mod, or the Ominous Vault to get the launcher.</p>
<p class="lock">Downloads are password-locked. Ask for the password in <a href="{DISCORD}">Visualised SMP</a>.</p>
<div class="vaults">
<button type="button" class="vault" id="get-mod"><img src="assets/vault.png" data-cube="vault_top,vault_front_off,vault_side_off" alt=""><span><b>Trial Vault</b><small>Get the mod</small></span></button>
<button type="button" class="vault ominous" id="get-launcher"><img src="assets/ominous.png" data-cube="vault_top_ominous,vault_front_off_ominous,vault_side_off_ominous" alt=""><span><b>Ominous Vault</b><small>Get the launcher</small></span></button></div>
<p class="notice" id="notice" role="status"></p>
<a class="button enter" href="index.html">Back</a></section>
<dialog id="picker"><button type="button" class="close" aria-label="Close">&#215;</button><div class="brand">{LOGO}<h2>Visualised PvP</h2></div>
<p>Choose your platform:</p><div class="platforms">
<button type="button" data-os="windows"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 5h16v12H4zM4 9h16M9 21h6M12 17v4"/></svg><b>Windows</b><small>.exe installer</small></button></div>
<p class="notice" id="picker-notice" role="status"></p></dialog>
<section class="files"><h2>All files</h2><p>Recommended for your device: <b id="os">checking</b>.</p>
<div id="releases"><p>Loading releases from GitHub...</p></div>
<h2>Requirements</h2>
<p>Launcher: Windows 10 or 11 (64-bit) only. Mod: Minecraft Java 1.21.11, Fabric Loader 0.18.1 or newer, Fabric API.</p></section>
<script src="download.js"></script>"""

PAGES["features"] = f"""<h1>Features in 0.6.0</h1>
<h2>Mod: {len(MODULES)} modules</h2>{module_browser()}
<h2>Launcher</h2><ul><li>Play button: sets up Fabric and the mod, then starts Minecraft directly</li><li>Offline launch with your own player name: no browser and no other launcher</li><li>Microsoft sign-in for online servers: click the account button, then enter the code on microsoft.com</li><li>Online servers need a Microsoft account that owns Minecraft: Java Edition</li><li>Modrinth search and install: mods, resource packs, shaders</li><li>Mod manager: import, enable, disable</li><li>Settings presets with preview, backup and undo</li><li>Themes, backgrounds, roundness and menu position</li><li>World backups</li></ul>
<h2>Not available yet</h2><p>CurseForge. Online servers need a Microsoft sign-in and a Minecraft: Java Edition account; without one, Play starts the game offline.</p>"""

PAGES["fps"] = """<h1>FPS Optimization</h1>
<p>The launcher offers Maximum FPS, Balanced, Potato PC and Visual Quality presets for Minecraft's video settings.
It shows each change first, saves a backup and can undo it. It can also install Sodium, Lithium, FerriteCore,
ImmediatelyFast and Entity Culling from Modrinth when a 1.21.11 Fabric version exists.</p>
<p>Results depend on your computer, so we do not promise an FPS number.</p>"""

PAGES["screenshots"] = f'<h1>Screenshots</h1><div class="gallery">{"".join(shot(*x) for x in SHOTS)}</div>'

PAGES["changelog"] = """<article class="book"><h1>Changelog</h1><h2>Latest update</h2><p class="version">v0.6.0</p>
<ul><li>Rounded new look for the mod, launcher and website, with our V logo</li><li>More modules, a smooth font and a sidebar menu</li><li>Play button in the launcher, with Microsoft sign-in</li><li>Windows download only: the macOS download was removed</li><li>Password-locked downloads and a trailer</li></ul><hr><h2>Previous updates</h2><p class="version">v0.5.0</p>
<ul><li>34 new modules</li></ul><p class="version">v0.4.0</p>
<ul><li>Menu themes, layout options, HUD text styles and crosshair shapes</li><li>Launcher themes, backgrounds and layout options</li><li>Real Minecraft textures on the website</li></ul><p class="version">v0.3.0</p>
<ul><li>New trial chamber look for the website, launcher and mod menu</li><li>45 new modules: PvP counters, world info, compass, inventory view</li><li>Hit particles, hit sound and totem pop sound</li><li>Options to hide overlays, boss bars and scoreboard</li><li>Full landing page with module search</li></ul><p class="version">v0.2.0</p>
<ul><li>New mod menu, HUD editor and profiles</li><li>Redesigned launcher</li><li>Live 3D website</li></ul><p class="version">v0.1.0</p>
<ul><li>Mod: Right Shift menu, movable HUD, hide fire overlay</li><li>Launcher: Modrinth installs, mod manager, settings presets, world backups</li>
<li>Website: first version</li></ul><hr><a class="button back enter" href="index.html">Back</a></article>"""

PAGES["faq"] = """<h1>FAQ</h1>
<h2>What is the password?</h2><p>Downloads are locked. Join Visualised SMP on Discord and ask there.</p>
<h2>Do I need the launcher?</h2><p>No. Put the mod and Fabric API in your mods folder.</p>
<h2>How do I join online servers?</h2><p>Sign in with a Microsoft account that owns Minecraft: Java Edition. Click the account button in the launcher, type the code on microsoft.com, then press Play and open Multiplayer in Minecraft. Buying Minecraft costs money; sign-in setup and our launcher are free.</p>
<h2>Why does sign-in open a browser?</h2><p>Microsoft requires you to type your password on microsoft.com, never in our launcher. The browser opens only for sign-in. Play itself starts Minecraft directly and opens nothing else.</p>
<h2>Does the server need it?</h2><p>No, the mod runs on your computer only.</p>
<h2>Is there ESP or any combat cheat?</h2><p>No.</p>
<h2>Why does my computer warn me about the launcher?</h2><p>This version is not signed with a trusted certificate. Click "More info", then "Run anyway".</p>"""

PAGES["security"] = f"""<h1>Security</h1>
<ul><li>Windows signature: not signed</li><li>Independent malware scan: none published</li></ul>
<h2>Check your download</h2>
<p>Compare the file's SHA-256 with SHA256SUMS.txt in the same release.
Windows: <code>Get-FileHash file.exe</code>.</p>
<h2>Report a problem</h2><p>Tell us on <a href="{DISCORD}">Discord</a>. Ask for a private channel before sharing details.
We will confirm the report, fix it and note the fix in the changelog.</p>"""

PAGES["about"] = """<h1>About</h1><p>Visualised PvP is made by Visualised.
It is not affiliated with Mojang or Microsoft.</p><p><a href="privacy.html">Privacy policy</a></p>"""

PAGES["discord"] = f"""<h1>Join our Discord</h1><p>Help, updates and feedback for Visualised PvP.</p>
<p>{button(CLIENT_DISCORD, 'Client Discord')} {button(SMP_DISCORD, 'SMP Discord')}</p>"""

PAGES["privacy"] = """<h1>Privacy policy</h1>
<p>The mod and launcher have no analytics or advertising. Settings stay on your computer.</p>
<p>If you sign in, you type your password on microsoft.com, never into our launcher. The launcher keeps the Microsoft
refresh token encrypted by your operating system, and sends tokens only to Microsoft, Xbox and Minecraft services.
Signing out deletes it.</p>
<p>The launcher contacts Mojang and Fabric to download the game, and Modrinth when you search or install.
The download page contacts GitHub to list releases. Those services, and the company hosting this site,
receive your IP address under their own policies.</p>"""

for slug, body in PAGES.items():
    more = " · ".join(f'<a href="{s}.html">{t}</a>' for s, t in MORE)
    title = dict(NAV + MORE)[slug]
    (HERE / f"{slug}.html").write_text(f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title} | Visualised PvP</title>
<meta name="description" content="Visualised PvP: Fabric mod and desktop launcher for Minecraft Java 1.21.11.">
<link rel="icon" href="assets/favicon.png">
<link rel="stylesheet" href="style.css"></head>
<body class="{SCENES.get(slug, "plain")}">{navbar(slug)}
<main>{body}</main>
<footer>Made By Visualised · <a href="{CLIENT_DISCORD}">Client Discord</a> · <a href="{SMP_DISCORD}">SMP Discord</a> · {more}<p>NOT AN OFFICIAL MINECRAFT WEBSITE. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT. Block and item textures belong to Mojang and are loaded from the minecraft-assets mirror.</p></footer><script src="enter.js"></script><script src="anim.js"></script><script src="textures.js"></script>{WORLD if slug in SCENES else ""}</body></html>
""")
