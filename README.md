# Visualised PvP
By TopPlugins - CryVux · https://discord.gg/F9qKKu3wYk

| Folder | Contents |
|---|---|
| `mod/` | Fabric mod for Minecraft 1.21.11 |
| `launcher/` | Electron desktop app (Windows, macOS) |
| `website/` | Static site; edit `build.py`, then run it (`art.py` renders the artwork, `export.py` writes the 3D scenes) |

See `website/features.html` for what works and what is missing.

- **Build:** every push to `main` builds the mod, the Windows installer and portable exe, and the macOS dmg.
- **Release:** first add the repository secrets `MOD_PASSWORD` and `LAUNCHER_PASSWORD`, then Actions → release → Run workflow (for example `v0.6.0`). Downloads are password-protected zips.
- **Direct launch:** Play starts Minecraft directly and opens nothing else. Without sign-in it uses an offline player name from Settings. To sign in and join online servers, register a free app in Microsoft Azure (personal accounts, public client flows on), get Mojang's approval for the Minecraft API, and put its ID in `launcher/app-config.json`.
- **Run the launcher locally:** `cd launcher && npm install && npm start`
