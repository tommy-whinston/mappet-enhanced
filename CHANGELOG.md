# Changelog

## v1.2-1.20.1 — First Mappet Enhanced release

First public release of **Mappet Enhanced**, a Fabric 1.20.1 port/fork of
McHorse's Mappet adventure map toolset.

### Client scripts

- Separate **Client scripts** dashboard tab; scripts are stored on the server in
  `<world>/mappet/client_scripts` and synchronized to every client on join and
  after changes.
- Client scripts are compiled and executed locally on the client via Nashorn.
- `Java.type`, `Packages` and `JavaImporter` are restricted to `net.minecraft.*`
  and `com.mojang.*` in client scripts.
- Client-local states stored in `config/mappet/client_states.json`.
- Client-local Mappet UI: `mappet.createUI(c, "handler")`, `c.getPlayer().openUI(ui)`,
  `c.getPlayer().getUIContext()`, `c.getPlayer().closeUI()` — no UI packets to the
  server.
- `F6` runs the active client script locally or the server script via command,
  depending on the open dashboard tab.
- Client scripting API uses server-style names: `IScriptEvent`, `IScriptPlayer`,
  `IScriptWorld`, `send`, `getPosition()`, `getUUID()`, `getGameMode()`,
  `getDimensionId()`, `getStates()`.

### UI and visuals

- Hover highlighting for dashboard list rows (global triggers, content lists,
  regions, condition models, HUD morphs, scripted-item triggers).
- New mod icon.
- In-game documentation split into **server** and **client** docs:
  - server: `docs.json` (Scripting API + UI API);
  - client: `docs_client.json` (client Scripting API + full UI API).
- Client docs exclude server-only schematics.

### Regions and NPC

- Restored `SphereShape` and `CylinderShape` region shapes with 1.12-compatible
  `Horizontal`/`Vertical` NBT keys.
- GUI shape switcher (box / sphere / cylinder) and sphere/cylinder wireframe rendering.
- Fixed NPC `@r` follow (the old comparison against `ValueString` always failed).
- Fixed random-player selection bias for `@r`.
- Removed dead `writeSpawnData`/`readSpawnData`.

### Stability and localization

- Network handshake with protocol version (`PROTOCOL_VERSION = 2`); mismatched
  clients/servers disconnect with a clear message.
- Build-time verification for all 30 client network handlers.
- Fixed offline-player NPE in the states handler.
- Fixed `IScriptNpc` cast in `ScriptEvent.getNPC()`.
- Fixed literal `\n` in JSON localization values (67 occurrences per locale).
- Added missing RU localization keys, including trigger hotkeys and event data.
- Removed all remaining quest localization keys (`quests`, quest conditions,
  commands, chains, config entries).
- RU locale: 660 keys, no missing keys.

### Build

- `deployMod` supports multiple mods folders via `local.properties`
  (`mods_dir`, `mods_dir_extra`) or `-P` properties.
- GitHub Actions build workflow and artifact upload.
- `local.properties` is gitignored; use `local.properties.example`.

### Requirements

- Minecraft **1.20.1**
- Fabric Loader **0.16.14+**
- Fabric API **0.92.6+** (tested with 0.92.6 and 0.92.12)
- Blockbuster **2.7.2-1.20.1+** (tested with 2.7.3)

### Notes

- Server-side scripting and server-driven UI behavior are unchanged.
- This project is **AI-assisted**; original Mappet, Blockbuster, McLib,
  Metamorph and Aperture assets remain the property of their authors.
