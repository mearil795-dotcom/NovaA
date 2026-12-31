# NOVA CLIENT ✦

A purple/cyan Minecraft Java **Fabric 1.21.11** client-side HUD mod.

## Features
- FPS counter
- XYZ coordinates
- Cardinal direction
- Optional local clock
- Custom neon crosshair
- Animated rainbow accent
- Keyboard-controlled settings panel
- Persistent module settings

## Controls
- **Right Shift**: open/close panel
- **Down Arrow**: select module
- **Enter**: toggle module

## Build
Requires **JDK 21**, Gradle and an internet connection for the first build.

```sh
gradle build
```

Built mod: `build/libs/nova-client-2.0.0.jar` (excluding sources JAR).
Install Fabric Loader and Fabric API for Minecraft 1.21.11, then put the built JAR in your Minecraft `mods` directory.

GitHub Actions also builds the JAR automatically on push. Download it under the workflow run's **Artifacts** section.

> Source project only: ZIP is not a compiled client. This sandbox cannot download dependencies to verify the build. Check the GitHub Actions log if upstream API changes require adjustments.

## License
MIT. Not affiliated with Mojang or Microsoft.

## Compatibility note
This is a **source prototype** migrated to 1.21.11. Minecraft API names and HUD callbacks changed across versions; it has not been compiled or gameplay-tested here. GitHub Actions may reveal Java API errors that need porting before it can be installed. Do not label it a finished release.

## 3D-styled UI concept
Open `NOVA-3D-UI.html` in any browser for an interactive neon/glass UI prototype with HUD, Visual, Utility, and Theme sections. The buttons work inside the mockup, but this HTML UI is **not wired into the Minecraft mod**.
