# Contributing to Shorned's Extras

Thanks for considering a contribution to Shorned's Extras (SE)! Issues, bug reports, documentation improvements, and code contributions are welcome.

Before participating, please read the [Code of Conduct](.github/CODE_OF_CONDUCT.md).

## Development requirements

- **JDK 25** (the project targets Java 25 for Minecraft 26.2 and 26.3).
- **Git**.
- **IntelliJ IDEA** with the Kotlin plugin is recommended.
- Use the included Gradle Wrapper; installing Gradle globally is unnecessary.

## Get the source

```bash
git clone https://github.com/despostion/Shorneds-Extras.git
cd Shorneds-Extras
```

Open the project in IntelliJ IDEA and allow Gradle to sync and download the Minecraft and mod dependencies.

## Run and build

Run a development client:

```bash
./gradlew :26.2-fabric:runClient
```

Build both supported targets:

```bash
./gradlew :26.2-fabric:build :26.3-fabric:build
```

Or build one target:

```bash
./gradlew :26.2-fabric:build
./gradlew :26.3-fabric:build
```

Run the configured Detekt checks:

```bash
./gradlew detektMain detektTest -PenableDetekt=true
```

Built JARs are placed in `build/versions/`. The project has separate Gradle subprojects for `:26.2-fabric` and `:26.3-fabric`; shared code and version-specific source overlays are managed by the repository's preprocessing setup.

## Repository map

- `src/main/`: primary shared Java/Kotlin sources and resources.
- `versions/common/`: source shared through the common-code module.
- `versions/26.3-fabric/`: Minecraft 26.3-specific source overrides.
- `versions/mainProject`: identifies the source project used as the baseline.
- `event-processor/`: KSP processor for the project's event/module annotations.
- `detekt-rules/`: project-specific Detekt rules.
- `build-logic/`: shared Gradle build logic.
- `server/`: SE service Worker and database migrations.
- `DOCS.md`: developer notes for events, settings, utilities, and architecture.

The codebase retains some historical package names such as `net.sbo.mod`; do not rename packages or public identifiers as part of an unrelated change.

## Contribution workflow

1. Check existing issues and pull requests before starting substantial work.
2. For a significant change, open an issue or discussion first so the intended behavior can be agreed on.
3. Create a focused branch from `main`, using a descriptive name such as `feature/overlay-filter`, `fix/diana-tracker`, or `docs/readme-update`.
4. Keep each pull request focused. Avoid bundling unrelated refactors or formatting changes.
5. Explain the user-facing behavior, implementation approach, and any compatibility implications in the pull-request description.
6. Target **`main`** unless a maintainer explicitly requests another base branch.

## Code guidelines

- Follow the existing Kotlin and Java patterns in the surrounding code.
- Use four spaces for indentation and preserve a file's existing line-ending convention.
- Prefer clear names and small, focused changes.
- Use camelCase for variables/functions, PascalCase for types, and SCREAMING_SNAKE_CASE for constants.
- Give new settings a clear name, description, and `since` version where the settings framework expects one.
- Keep user-facing text understandable and avoid relying on color alone to communicate meaning.
- Do not add credentials, API keys, access tokens, private user data, or local machine configuration to commits.
- Preserve copyright, attribution, and license notices in code or assets derived from other projects.

## Testing checklist

Before opening a pull request, run the relevant checks:

- [ ] Build the affected Minecraft target(s).
- [ ] Build both supported targets if shared code or resources changed.
- [ ] Run relevant tests and static analysis.
- [ ] Launch the development client and exercise the changed behavior when practical.
- [ ] Check logs for new warnings, exceptions, or crashes.
- [ ] Verify settings, keybinds, and overlays behave correctly at more than one GUI scale when UI is affected.
- [ ] Update documentation when commands, settings, features, or setup steps change.

If a check cannot be run locally, say so in the pull-request description and include what you did verify.

## Pull requests and review

- Use a concise title that describes the change.
- Link related issues.
- Include screenshots or a short recording for visual/UI changes when useful.
- Call out breaking changes, migration requirements, new dependencies, and known limitations.
- Be receptive to review feedback; follow-up commits are preferable to force-pushing away review context unless coordinated with reviewers.

A pull request is not considered accepted until a maintainer reviews and merges it.

## Reporting bugs

Use the issue tracker and include, where relevant:

- SE version and Minecraft version.
- Fabric Loader and relevant dependency versions.
- Steps to reproduce and expected versus actual behavior.
- A crash report or relevant log excerpt with personal tokens and private information removed.

For security-sensitive reports, follow [SECURITY.md](.github/SECURITY.md) instead of opening a public issue.

## License and contributions

SE's project-owned code is licensed under the **GNU General Public License, version 3 or (at your option) any later version (GPL-3.0-or-later)**. Contributions submitted for inclusion after this licensing change is merged are accepted under GPL-3.0-or-later, unless a separate written agreement says otherwise.

The project license does not replace the licenses of third-party code, libraries, fonts, or assets. Preserve all upstream copyright, attribution, and license notices. Before porting or adapting external code, verify that its license is compatible with GPL-3.0-or-later and record the original project, author, license, and exact source files in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Do not assume that a repository's top-level license covers every asset or dependency.
