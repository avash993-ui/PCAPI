# PCAPI (Paper Connect API)

**Minecraft 1.20.1 (Forge 47.2.0) — Isolated Paper/Spigot Plugin Shim & Bridge**

## Overview
PCAPI provides a dedicated `pcapi/plugins/` directory and an isolated classloading shim layer for Paper/Spigot plugin JARs (e.g., MythicMobs, MMOItems, MMOCore, MythicLib, MythicCrucible, ModelEngine, MCPets, ItemsAdder, ProtocolLib, PlaceholderAPI, ItemEdit) running inside a Forge 1.20.1 environment.

It serves as the **hard dependency** for **MAPI (Matrix API)**.

## Build
- Automatic build via **GitHub Actions** (`.github/workflows/build.yml`): push to `main`/`master` or trigger manually in the **Actions** tab, then download the compiled `.jar` from **Artifacts**.
- Local build:
  ```bash
  gradle build --no-daemon
  ```

## Usage
1. Place `pcapi-1.0.0.jar` in your `mods/` folder.
2. Start the game/server once to generate `pcapi/plugins/`.
3. Place supported plugin JARs inside `pcapi/plugins/`.

## License
All Rights Reserved. See `LICENSE`.
