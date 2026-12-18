# Shorned's Extras

Shorned's Extras (SE) is a Fabric client mod for Minecraft 26.2 and 26.3. It brings together SkyBlock quality-of-life tools, Diana features, optional trackers, overlays, and a shared name customizer.

## Features

- Diana burrow helpers, rare mob highlighting, and event tools.
- Optional trackers, disabled by default where applicable.
- Searchable settings and movable overlays.
- A name customizer with gradients, effects, styles, owner options, and a live preview.
- Cloud sync and account settings.

## Commands

- `/se` opens the mod hub. `/se settings` opens settings.
- `/sesettings` opens the searchable settings screen.
- `/seguis` moves and resizes overlays.
- `/secustomizer` opens the name customizer.
- `/secloud` opens cloud sync.
- `/sehelp` lists available commands.

## Build

Build both supported Minecraft versions from the repository root:

```powershell
.\gradlew :26.2-fabric:build :26.3-fabric:build
```

The Fabric jars are written to `build/versions/`.

## Credits and license

Shorned's Extras is an independent mod. It reuses selected publicly available assets from [SkyblockOverhaul](https://github.com/SkyblockOverhaul/SBO) and uses [WeaveUI](https://github.com/SkyblockOverhaul/SBO-WeaveUI) as a separate UI library dependency. SkyblockOverhaul and its contributors retain credit for those assets; the included asset notices and the original projects' licenses remain applicable. See [LICENSE](LICENSE) for this repository's license.

Shorned's Extras is maintained by Shorned and contributors. The source is available at [despostion/Shorneds-Extras](https://github.com/despostion/Shorneds-Extras).
