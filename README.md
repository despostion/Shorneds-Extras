# Shorned's Extras

**Shorned's Extras (SE)** is an independent, client-side Fabric mod for Minecraft **26.2 and 26.3**. It brings together SkyBlock-focused quality-of-life features, Diana event helpers, configurable overlays, trackers, and a name customizer.

- **Mod loader:** Fabric
- **Environment:** Client
- **Minecraft:** 26.2 and 26.3
- **Java:** 25
- **Source:** [GitHub repository](https://github.com/despostion/Shorneds-Extras)

## Features

SE is modular: features can be configured independently, and optional tools can generally be disabled when not needed. Current feature areas include:

- **Diana helpers:** burrow-related tools, guesses, rare-mob highlighting, and event utilities.
- **Trackers and event tools:** optional tracking and quality-of-life information for supported activities.
- **Settings and overlays:** searchable settings, configurable options, and movable/resizable HUD elements.
- **Name customizer:** styles, gradients, effects, owner options, and a live preview.
- **Account and cloud features:** account settings and supported configuration/cloud services.

The exact feature set can change between releases. Check the release notes for version-specific changes.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 26.2 or 26.3.
2. Install the dependencies listed on the relevant release page.
3. Download the SE JAR for your Minecraft version from [GitHub Releases](https://github.com/despostion/Shorneds-Extras/releases).
4. Place the JAR in your Minecraft `mods` folder and launch the Fabric profile.

SE is a client mod; it is not intended to be installed on a dedicated server.

## Commands

The current command entry points include:

| Command | Purpose |
|---|---|
| `/se` | Open the mod hub; `/se settings` opens settings. |
| `/sesettings` | Open searchable settings. |
| `/seguis` | Open overlay positioning and sizing. |
| `/secustomizer` | Open the name customizer. |
| `/secloud` | Open cloud features. |
| `/sehelp` | List available commands. |

Some commands or features may require their relevant dependency or account state.

## Building from source

You need **JDK 25**. Gradle is included through the wrapper; a separate Gradle installation is not required.

Build both supported Minecraft targets from the repository root:

```bash
./gradlew :26.2-fabric:build :26.3-fabric:build
```

On Windows PowerShell:

```powershell
.\gradlew :26.2-fabric:build :26.3-fabric:build
```

The resulting Fabric JARs are written to `build/versions/`.

For the development setup, project layout, code conventions, and pull-request process, see [CONTRIBUTING.md](CONTRIBUTING.md). For internal APIs and architecture notes, see [DOCS.md](DOCS.md).

## Reporting issues and security problems

- **Bugs and feature requests:** [Open an issue](https://github.com/despostion/Shorneds-Extras/issues).
- **Security vulnerabilities:** please do not publish exploit details in a public issue. Follow [SECURITY.md](.github/SECURITY.md).
- **Accessibility barriers:** see [ACCESSIBILITY.md](.github/ACCESSIBILITY.md).
- **Community expectations:** see the [Code of Conduct](.github/CODE_OF_CONDUCT.md).

## Credits and licensing

Shorned's Extras is an independent project. It reuses selected publicly available assets from [SkyblockOverhaul](https://github.com/SkyblockOverhaul/SBO) and uses [WeaveUI](https://github.com/SkyblockOverhaul/SBO-WeaveUI) as a separate UI library dependency. The original authors retain their copyright and attribution for their work; applicable upstream notices and licenses continue to apply.

SE's project-owned source code is licensed under **GNU GPL-3.0-or-later**. This does not relicense bundled third-party components: selected SkyblockOverhaul assets remain under Apache-2.0, the bundled WeaveUI release remains under its separate WeaveUI License, and the JetBrains Mono and Nunito fonts remain under SIL OFL-1.1. Other dependencies retain their own applicable terms. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for the component-level licensing notes and upstream notices.

Maintained by [Shorned](https://github.com/despostion) and contributors.
