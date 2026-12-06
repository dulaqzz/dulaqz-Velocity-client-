# Velocity Client 1.1.2

Client-side Fabric mod for Minecraft 1.21.11, Java 21.

## Toolchain
- Minecraft: 1.21.11
- Fabric Loader: 0.20.1
- Fabric API: 0.141.7+1.21.11
- Mappings: Mojang official mappings via Fabric Loom
- Fabric Loom Remap: 1.19.7
- Build runner: Java 25 (current Loom runtime)
- Output bytecode target / game runtime: Java 21

## Features in this first source release
- Right Shift opens the Click GUI.
- A small purple `V` touch shortcut is drawn at the bottom-right of the HUD. Tap it to open the GUI.
- Lunar-inspired dark panel with purple accent, HUD / Visual / Utility categories, touch-friendly module rows, and scrolling.
- FPS, CPS, coordinates, and WASD + mouse-button HUD modules.
- Module states saved to `config/velocityclient.json`.
- No mixins are used. The previous broken MouseMixin is deliberately not reintroduced.
- No combat automation, x-ray, flight, or other unfair-play modules.

## Build
Run with JDK 25 and Gradle 9.9.1 (the output remains Java 21 bytecode):

```bash
gradle clean build
```

The output is `build/libs/velocityclient-1.1.2.jar`.

## Build from an Android phone using GitHub Actions
1. Create a GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build Velocity Client** and tap **Run workflow** (or push to `main`).
4. Open the completed workflow run and download the `VelocityClient-1.1.2` artifact.
5. Extract the artifact ZIP; it contains `velocityclient-1.1.2.jar`.

## Install in Zalith / PojavLauncher
1. Make sure the profile is Minecraft 1.21.11 with Fabric Loader 0.20.1 and Java 21.
2. Install Fabric API `0.141.7+1.21.11` in the same profile.
3. Put `velocityclient-1.1.2.jar` in that profile's `mods` folder.
4. Remove the older Velocity Client HOTFIX JAR so only one `velocityclient` version is loaded.
5. Launch the game. Press Right Shift or tap the small purple `V` HUD button.

## Important test note
This source has been prepared against the 1.21.11 Fabric documentation/API versions listed above, but this environment has no network access to download the Gradle/Minecraft/Fabric dependencies, so a local Gradle compile and in-game test could not be performed here. Run the included GitHub Actions build before installing. Treat the first build as a test candidate, not as verified crash-free software.
