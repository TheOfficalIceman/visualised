# Visualised PvP
By TopPlugins - CryVux · https://discord.gg/F9qKKu3wYk

| Folder | Contents |
|---|---|
| `mod/` | Fabric mod for Minecraft 1.21.11 |
| `launcher/` | Electron desktop app (Windows, macOS) |
| `website/` | Static site; edit `build.py`, then run it (`art.py` renders the artwork, `export.py` writes the 3D scenes) |

Version 0.1.0 is early: see `website/features.html` for what works and what is missing.

- **Build:** every push to `main` builds the mod, Windows installer and portable exe, and macOS dmg. Get them from the Actions run.
- **Release:** Actions → release → Run workflow, enter `v0.1.0`.
- **Website:** set Settings → Pages → Source to "GitHub Actions", then run the website workflow. Free accounts need a public repository for Pages and for public downloads.
- **Run the launcher locally:** `cd launcher && npm install && npm start`
