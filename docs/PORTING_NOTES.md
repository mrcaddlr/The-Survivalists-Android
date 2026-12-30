# Launcher notes

This project is a launcher for the Windows PC edition through Winlator. It is not a native Android port. Apple Arcade binaries, assets, saves and game data are excluded.

The launcher uses Android's Storage Access Framework to remember and inspect the selected game folder. It can open Winlator's main activity, but Winlator does not expose a supported public intent for starting a particular game shortcut. Create the game shortcut in Winlator once and launch it there.

The .icp profile is a Winlator Input Controls profile. Export it from the app, import it from Winlator's Input Controls screen, and assign it to the game container. Keyboard bindings are defaults and can be edited in Winlator.
