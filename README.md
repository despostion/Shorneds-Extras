# Shorned's Extras

A Fabric client mod foundation for Hypixel SkyBlock, starting with Diana (Mythological Ritual) quality-of-life features.

## Current foundation

- Fabric client entry point and `/se` command
- Configurable keybind to open the mod screen
- In-game settings screen with Diana and tracker sections
- Trackers are disabled by default
- Diana feature registry with Burrow Finder and Guessing placeholders
- Badge preferences prototype; visible to other players requires a shared protocol/server cooperation and is not enabled as a network feature yet

## Build

Requires Java 25 and Gradle. Run `gradlew build` after generating/adding the Gradle wrapper for your environment.

Minecraft 26.2, Fabric Loader, Loom, and Fabric API versions are defined in `gradle.properties`. This project targets Fabric because its 26.2 support is available.

## Design notes

This is a client mod foundation. It does not automate gameplay, send custom badge data to other players, or claim to read live SkyBlock profile stats. Those require careful implementation and a compatible server-side or shared mod protocol. Tracker UI is opt-in.

## Settings UI
The settings screen uses SBO WeaveUI (Apache-2.0), adapted with an original Shorned's Extras category layout and theme. See the upstream project and license at https://github.com/SkyblockOverhaul/SBO-WeaveUI. The provided Evan Fong photo is used as a small theme reference in the UI header.
