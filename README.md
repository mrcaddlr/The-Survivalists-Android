# The Survivalists Launcher for Winlator

A focused Android launcher for the Windows PC edition of The Survivalists. It opens Winlator and exports a game-specific touchscreen profile. It does not use Apple Arcade game files.

## Features
- Remembers and scans the selected Windows game folder.
- Detects TheSurvivalists.exe, UnityPlayer.dll, GameAssembly.dll and the game data directory.
- Opens Winlator.
- Exports an importable Winlator .icp touch profile.
- Touch layout: left movement stick, right interaction/sprint cluster, and compact utility buttons.

## Setup
1. Install and initialize Winlator and create a container.
2. Keep the complete Windows PC installation in shared internal storage.
3. Select the game installation folder in this launcher.
4. Open Winlator and create a shortcut for TheSurvivalists.exe in your container.
5. Export The Survivalists.icp from this launcher.
6. Import it from Winlator's Input Controls screen and assign it to the game container.
7. Launch the saved shortcut in Winlator.

## Default profile mappings
WASD movement, Space interact, Left Shift sprint, C craft, R build, Q monkey command, Tab journal, M map, F cancel. These are editable in Winlator and may need adjustment to match your game's configured keyboard bindings.

## Scope
This is a launcher and control-profile exporter, not a native Android port or emulator. The game runs inside Winlator. The launcher does not download game files, collect store credentials, bypass DRM, or modify the game installation. The Windows PC release is the only game-content source; Apple Arcade data is excluded.
