# Visualised PvP (mod, milestone 0.1.0)
By TopPlugins - CryVux · https://discord.gg/F9qKKu3wYk

**Status: compiles in GitHub Actions; not yet tested in Minecraft.**

## Included
- Right Shift menu (rebindable in Controls)
- HUD: FPS, CPS, ping, coordinates, direction, clock, totems held; drag to move
- Hide fire overlay
- Settings in `config/visualised_pvp/`, with recovery from a damaged file
- Credit line on the title screen

Everything else in the specification is not built yet, including the launcher and website.

## Build on your PC
Needs JDK 21 and Gradle 9.2: run `gradle build`. The JAR is in `build/libs/` (ignore the `-sources` one).

## Install
Install Fabric Loader for 1.21.11, then put Fabric API and the JAR in your `mods` folder.
