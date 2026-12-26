"""Writes the website pages. Run: python3 build.py"""
from pathlib import Path

HERE = Path(__file__).parent
DISCORD = "https://discord.gg/F9qKKu3wYk"
NAV = [("index", "Home"), ("features", "Features"), ("download", "Download"), ("changelog", "Changelog"),
       ("about", "About"), ("discord", "Discord")]
MORE = [("fps", "FPS Optimization"), ("screenshots", "Screenshots"), ("faq", "FAQ"), ("security", "Security"),
        ("privacy", "Privacy")]
SCENES = {"index": "world home", "changelog": "world", "download": "chamber"}
LOGO = ('<svg class="v" viewBox="0 0 100 80" aria-hidden="true"><path fill="#36C5CE" d="M2 4h30l20 50-4 22z"/>'
        '<path fill="#548BFF" d="M68 4h30L48 76l4-22z"/></svg>')


def button(href, text):
    return f'<a class="button" href="{href}">{text}</a>'


PAGES = {}
WORLD = '<script src="world3d.js"></script>'

PAGES["index"] = """<div class="title"><h1>Visualised PvP</h1><p>Your PvP experience, your way.</p></div>
<div class="signs">
<a class="sign enter" href="download.html"><span class="board"><b>Download</b><small>Mod and launcher</small></span></a>
<a class="sign enter" href="changelog.html"><span class="board"><b>Changelog</b><small>What's new</small></span></a></div>"""

PAGES["download"] = f"""<section class="stage"><h1>Trial Chamber</h1><p>Choose your vault.</p>
<div class="vaults">
<button type="button" class="vault" id="get-mod"><img src="assets/vault.png" alt=""><span class="board"><b>Trial Vault</b><small>Get the mod</small></span></button>
<button type="button" class="vault ominous" id="get-launcher"><img src="assets/ominous.png" alt=""><span class="board"><b>Ominous Vault</b><small>Get the launcher</small></span></button></div>
<p class="notice" id="notice" role="status"></p>
<a class="back enter" href="index.html"><span class="board"><b>&#8249; Back</b></span></a></section>
<dialog id="picker"><button type="button" class="close" aria-label="Close">&#215;</button>{LOGO}<h2>Visualised PvP</h2>
<p>Choose your platform:</p><div class="platforms">
<button type="button" data-os="mac"><b>macOS</b><small>.dmg installer</small></button>
<button type="button" data-os="windows"><b>Windows</b><small>.exe installer</small></button></div>
<p class="notice" id="picker-notice" role="status"></p></dialog>
<section class="files"><h2>All files</h2><p>Recommended for your device: <b id="os">checking</b>.</p>
<div id="releases"><p>Loading releases from GitHub...</p></div>
<h2>Requirements</h2>
<p>Launcher: Windows 10 or 11 (64-bit), or macOS. Mod: Minecraft Java 1.21.11, Fabric Loader 0.18.1 or newer, Fabric API.</p></section>
<script src="download.js"></script>"""

PAGES["features"] = """<h1>Features in 0.2.0</h1>
<h2>Mod</h2><ul><li>Right Shift menu with search, categories, settings and profiles</li><li>HUD editor: drag and resize</li><li>Keystrokes, armor, potions, cooldowns, counters and warnings</li><li>Custom crosshair, low fire, item size, low shield, zoom, toggle sprint</li></ul>
<h2>Launcher</h2><ul><li>Modrinth search and install: mods, resource packs, shaders</li><li>Mod manager: import, enable, disable</li><li>Settings presets with preview, backup and undo</li><li>World backups</li></ul>
<h2>Not available yet</h2><p>CurseForge, Microsoft sign-in and launching the game from the launcher.</p>"""

PAGES["fps"] = """<h1>FPS Optimization</h1>
<p>The launcher offers Maximum FPS, Balanced, Potato PC and Visual Quality presets for Minecraft's video settings.
It shows each change first, saves a backup and can undo it. It can also install Sodium, Lithium, FerriteCore,
ImmediatelyFast and Entity Culling from Modrinth when a 1.21.11 Fabric version exists.</p>
<p>Results depend on your computer, so we do not promise an FPS number.</p>"""

PAGES["screenshots"] = "<h1>Screenshots</h1><p>Screenshots will be added from a released build.</p>"

PAGES["changelog"] = """<article class="book"><h1>Changelog</h1><h2>Latest update</h2><p class="version">v0.2.0</p>
<ul><li>New mod menu, HUD editor and profiles</li><li>Many new modules and settings</li><li>Redesigned launcher</li><li>Live 3D website</li></ul><hr><h2>Previous updates</h2><p class="version">v0.1.0</p>
<ul><li>Mod: Right Shift menu, movable HUD, hide fire overlay</li><li>Launcher: Modrinth installs, mod manager, settings presets, world backups</li>
<li>Website: first version</li></ul><hr><a class="button enter" href="index.html">Back</a></article>"""

PAGES["faq"] = """<h1>FAQ</h1>
<h2>Do I need the launcher?</h2><p>No. Put the mod and Fabric API in your mods folder.</p>
<h2>Does the server need it?</h2><p>No, the mod runs on your computer only.</p>
<h2>Is there ESP or any combat cheat?</h2><p>No.</p>
<h2>Why does my computer warn me about the launcher?</h2><p>This version is not signed with a trusted certificate or notarized by Apple.</p>"""

PAGES["security"] = f"""<h1>Security</h1>
<ul><li>Windows signature: not signed</li><li>macOS notarization: not notarized</li><li>Independent malware scan: none published</li></ul>
<h2>Check your download</h2>
<p>Compare the file's SHA-256 with SHA256SUMS.txt in the same release.
Windows: <code>Get-FileHash file.exe</code>. macOS: <code>shasum -a 256 file.dmg</code>.</p>
<h2>Report a problem</h2><p>Tell us on <a href="{DISCORD}">Discord</a>. Ask for a private channel before sharing details.
We will confirm the report, fix it and note the fix in the changelog.</p>"""

PAGES["about"] = """<h1>About</h1><p>Visualised PvP is made by CryVux under the TopPlugins brand.
It is not affiliated with Mojang or Microsoft.</p><p><a href="privacy.html">Privacy policy</a></p>"""

PAGES["discord"] = f"""<h1>Join our Discord</h1><p>Help, updates and feedback for Visualised PvP.</p><p>{button(DISCORD, 'Join Our Discord')}</p>"""

PAGES["privacy"] = """<h1>Privacy policy</h1>
<p>The mod and launcher have no analytics, accounts or advertising. Settings stay on your computer.</p>
<p>The launcher contacts Modrinth when you search or install. The download page contacts GitHub to list releases,
and pages load a font from Google Fonts. Those services, and the company hosting this site,
receive your IP address under their own policies.</p>"""

for slug, body in PAGES.items():
    links = "".join(f'<a href="{s}.html"{" aria-current=page" if s == slug else ""}>{t}</a>' for s, t in NAV)
    more = " · ".join(f'<a href="{s}.html">{t}</a>' for s, t in MORE)
    title = dict(NAV + MORE)[slug]
    (HERE / f"{slug}.html").write_text(f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title} | Visualised PvP</title>
<meta name="description" content="Visualised PvP: Fabric mod and desktop launcher for Minecraft Java 1.21.11.">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Pixelify+Sans:wght@500;700&display=swap">
<link rel="stylesheet" href="style.css"></head>
<body class="{SCENES.get(slug, "plain")}">{"" if slug == "index" else f'<header><a class="logo" href="index.html">{LOGO} Visualised PvP</a><nav>{links}</nav></header>'}
<main>{body}</main>
<footer>By TopPlugins - CryVux · {more}</footer><script src="enter.js"></script>{WORLD if slug in SCENES else ""}</body></html>
""")
