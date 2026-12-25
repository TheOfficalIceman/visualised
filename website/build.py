"""Writes the website pages. Run: python3 build.py"""
from pathlib import Path

HERE = Path(__file__).parent
DISCORD = "https://discord.gg/F9qKKu3wYk"
NAV = [("index", "Home"), ("download", "Download"), ("features", "Features"), ("fps", "FPS Optimization"),
       ("screenshots", "Screenshots"), ("changelog", "Changelog"), ("faq", "FAQ"), ("security", "Security"),
       ("about", "About"), ("discord", "Discord")]

def button(href, text):
    return f'<a class="button" href="{href}">{text}</a>'

PAGES = {
 "index": f"""<h1>Visualised PvP</h1>
<p>Client-side PvP visuals and tools for Minecraft Java 1.21.11 on Fabric. Early development, version 0.1.0.</p>
<p>{button('download.html', 'Download')} {button(DISCORD, 'Join Our Discord')}</p>
<h2>Two separate parts</h2>
<p><b>The mod</b> adds an in-game menu and HUD and works with any Fabric setup.
<b>The launcher</b> is an optional desktop app that manages mods, settings and world backups.
You still start the game from the official Minecraft Launcher.</p>""",
 "download": """<h1>Download</h1>
<p>Recommended for your device: <b id="os">checking</b>. All files are listed below.</p>
<div id="releases"><p>Loading releases from GitHub...</p></div>
<h2>Requirements</h2>
<p>Launcher: Windows 10 or 11 (64-bit), or macOS. Mod: Minecraft Java 1.21.11, Fabric Loader 0.18.1 or newer, Fabric API.</p>
<script src="download.js"></script>""",
 "features": """<h1>Features in 0.1.0</h1>
<h2>Mod</h2><ul><li>Right Shift menu</li><li>HUD: FPS, CPS, ping, coordinates, direction, clock, totems held</li><li>Drag-to-move HUD</li><li>Hide fire overlay</li></ul>
<h2>Launcher</h2><ul><li>Modrinth search and install: mods, resource packs, shaders</li><li>Mod manager: import, enable, disable</li><li>Settings presets with preview, backup and undo</li><li>World backups</li></ul>
<h2>Not available yet</h2><p>CurseForge, Microsoft sign-in and launching the game from the launcher.</p>""",
 "fps": """<h1>FPS Optimization</h1>
<p>The launcher offers Maximum FPS, Balanced, Potato PC and Visual Quality presets for Minecraft's video settings.
It shows each change first, saves a backup and can undo it. It can also install Sodium, Lithium, FerriteCore,
ImmediatelyFast and Entity Culling from Modrinth when a 1.21.11 Fabric version exists.</p>
<p>Results depend on your computer, so we do not promise an FPS number.</p>""",
 "screenshots": "<h1>Screenshots</h1><p>Screenshots will be added from a released build.</p>",
 "changelog": "<h1>Changelog</h1><h2>0.1.0</h2><p>First development version of the mod, launcher and website.</p>",
 "faq": """<h1>FAQ</h1>
<h2>Do I need the launcher?</h2><p>No. Put the mod and Fabric API in your mods folder.</p>
<h2>Does the server need it?</h2><p>No, the mod runs on your computer only.</p>
<h2>Is there ESP or any combat cheat?</h2><p>No.</p>
<h2>Why does my computer warn me about the launcher?</h2><p>This version is not signed with a trusted certificate or notarized by Apple.</p>""",
 "security": f"""<h1>Security</h1>
<ul><li>Windows signature: not signed</li><li>macOS notarization: not notarized</li><li>Independent malware scan: none published</li></ul>
<h2>Check your download</h2>
<p>Compare the file's SHA-256 with SHA256SUMS.txt in the same release.
Windows: <code>Get-FileHash file.exe</code>. macOS: <code>shasum -a 256 file.dmg</code>.</p>
<h2>Report a problem</h2><p>Tell us on <a href="{DISCORD}">Discord</a>. Ask for a private channel before sharing details.
We will confirm the report, fix it and note the fix in the changelog.</p>""",
 "about": """<h1>About</h1><p>Visualised PvP is made by CryVux under the TopPlugins brand.
It is not affiliated with Mojang or Microsoft.</p><p><a href="privacy.html">Privacy policy</a></p>""",
 "discord": f"""<h1>Join our Discord</h1><p>Help, updates and feedback for Visualised PvP.</p><p>{button(DISCORD, 'Join Our Discord')}</p>""",
 "privacy": """<h1>Privacy policy</h1>
<p>The mod and launcher have no analytics, accounts or advertising. Settings stay on your computer.</p>
<p>The launcher contacts Modrinth when you search or install. The download page contacts GitHub to list releases.
Those services, and the company hosting this site, receive your IP address under their own policies.</p>""",
}

for slug, body in PAGES.items():
    links = "".join(f'<a href="{s}.html"{" aria-current=page" if s == slug else ""}>{t}</a>' for s, t in NAV)
    title = dict(NAV).get(slug, "Privacy")
    (HERE / f"{slug}.html").write_text(f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title} | Visualised PvP</title>
<meta name="description" content="Visualised PvP: Fabric mod and desktop launcher for Minecraft Java 1.21.11.">
<link rel="stylesheet" href="style.css"></head>
<body><header><a class="logo" href="index.html"><b>V</b> Visualised PvP</a><nav>{links}</nav></header>
<main>{body}</main>
<footer>By TopPlugins - CryVux · <a href="privacy.html">Privacy</a></footer></body></html>
""")
