"""Writes the website pages. Run: python3 build.py"""
from pathlib import Path

HERE = Path(__file__).parent
DISCORD = "https://discord.gg/F9qKKu3wYk"
NAV = [("index", "Home"), ("features", "Features"), ("download", "Download"), ("changelog", "Changelog"),
       ("about", "About"), ("discord", "Discord")]
MORE = [("fps", "FPS Optimization"), ("screenshots", "Screenshots"), ("faq", "FAQ"), ("security", "Security"),
        ("privacy", "Privacy")]
SCENES = {"index": "night", "changelog": "trial", "download": "trial"}
LOGO = ('<svg class="v" viewBox="0 0 100 80" aria-hidden="true"><path fill="#36C5CE" d="M2 4h30l20 50-4 22z"/>'
        '<path fill="#548BFF" d="M68 4h30L48 76l4-22z"/></svg>')


def button(href, text):
    return f'<a class="button" href="{href}">{text}</a>'


PAGES = {}

PAGES["index"] = f"""<section class="hero">{LOGO}<h1>Visualised PvP</h1><p class="tag">Your PvP experience, your way.</p>
<p class="actions"><a class="button primary" href="download.html">Download</a>{button('changelog.html', 'Changelog')}</p>
<p class="small">By TopPlugins - CryVux</p>
<p class="small">Early development, version 0.1.0. For Minecraft Java 1.21.11 on Fabric.
The mod and the optional launcher are separate downloads.</p></section>"""

PAGES["download"] = f"""<section class="stage">
<div class="slide" id="mod"><h1>Download Visualised PvP</h1><p>Click the Trial Vault to get the mod!</p>
<button type="button" class="vault" id="get-mod"><img src="assets/vault-mod.png" alt="Trial Vault: download the mod" width="420" height="420"></button>
<button type="button" class="arrow" data-to="launcher" aria-label="Go to the launcher">&#8250;</button></div>
<div class="slide" id="launcher" hidden><h1>Get the Launcher</h1><p>Click the Ominous Vault to download the launcher!</p>
<button type="button" class="vault" id="get-launcher"><img src="assets/vault-launcher.png" alt="Ominous Vault: download the launcher" width="420" height="420"></button>
<button type="button" class="arrow left" data-to="mod" aria-label="Back to the mod">&#8249;</button></div>
<p class="notice" id="notice" role="status"></p></section>
<dialog id="picker"><button type="button" class="close" aria-label="Close">&#215;</button>{LOGO}<h2>Visualised PvP</h2>
<p>Choose your platform:</p><div class="platforms">
<button type="button" data-os="mac"><b>macOS</b><small>.dmg installer</small></button>
<button type="button" data-os="windows"><b>Windows</b><small>.exe installer</small></button></div>
<p class="notice" id="picker-notice" role="status"></p></dialog>
<h2>All files</h2><p>Recommended for your device: <b id="os">checking</b>.</p>
<div id="releases"><p>Loading releases from GitHub...</p></div>
<h2>Requirements</h2>
<p>Launcher: Windows 10 or 11 (64-bit), or macOS. Mod: Minecraft Java 1.21.11, Fabric Loader 0.18.1 or newer, Fabric API.</p>
<script src="download.js"></script>"""

PAGES["features"] = """<h1>Features in 0.1.0</h1>
<h2>Mod</h2><ul><li>Right Shift menu</li><li>HUD: FPS, CPS, ping, coordinates, direction, clock, totems held</li><li>Drag-to-move HUD</li><li>Hide fire overlay</li></ul>
<h2>Launcher</h2><ul><li>Modrinth search and install: mods, resource packs, shaders</li><li>Mod manager: import, enable, disable</li><li>Settings presets with preview, backup and undo</li><li>World backups</li></ul>
<h2>Not available yet</h2><p>CurseForge, Microsoft sign-in and launching the game from the launcher.</p>"""

PAGES["fps"] = """<h1>FPS Optimization</h1>
<p>The launcher offers Maximum FPS, Balanced, Potato PC and Visual Quality presets for Minecraft's video settings.
It shows each change first, saves a backup and can undo it. It can also install Sodium, Lithium, FerriteCore,
ImmediatelyFast and Entity Culling from Modrinth when a 1.21.11 Fabric version exists.</p>
<p>Results depend on your computer, so we do not promise an FPS number.</p>"""

PAGES["screenshots"] = "<h1>Screenshots</h1><p>Screenshots will be added from a released build.</p>"

PAGES["changelog"] = """<article class="book"><h1>Changelog</h1><h2>Latest update</h2><p class="version">v0.1.0</p>
<ul><li>Mod: Right Shift menu, movable HUD, hide fire overlay</li><li>Launcher: Modrinth installs, mod manager, settings presets, world backups</li>
<li>Website: first version</li></ul><hr><h2>Previous updates</h2><p>None yet. This is the first version.</p>
<a class="button" href="index.html">Back</a></article>"""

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
and pages load a heading font from Google Fonts. Those services, and the company hosting this site,
receive your IP address under their own policies.</p>"""

for slug, body in PAGES.items():
    links = "".join(f'<a href="{s}.html"{" aria-current=page" if s == slug else ""}>{t}</a>' for s, t in NAV)
    more = " · ".join(f'<a href="{s}.html">{t}</a>' for s, t in MORE)
    title = dict(NAV + MORE)[slug]
    (HERE / f"{slug}.html").write_text(f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title} | Visualised PvP</title>
<meta name="description" content="Visualised PvP: Fabric mod and desktop launcher for Minecraft Java 1.21.11.">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Russo+One&display=swap">
<link rel="stylesheet" href="style.css"></head>
<body class="{SCENES.get(slug, "plain")}"><header><a class="logo" href="index.html">{LOGO} Visualised PvP</a><nav>{links}</nav></header>
<main>{body}</main>
<footer>By TopPlugins - CryVux · {more}</footer></body></html>
""")
