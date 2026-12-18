# Upstream Sources and Licensing Notes

This page records the six reference projects selected for SE feature research. Branch names identify the source snapshots used for the initial catalog on **2026-12-18**; they are not guarantees that those branches remain current.

## Reference projects

| Project | Repository | Inspected branch | Main focus areas |
|---|---|---|---|
| SkyHanni | [SkyHanniStudios/SkyHanni](https://github.com/SkyHanniStudios/SkyHanni) | `beta` | Broad SkyBlock QoL, chat, dungeons, inventory, farming, mining, combat, Diana, fishing, and HUD tools |
| Skyblocker | [SkyblockerMod/Skyblocker](https://github.com/SkyblockerMod/Skyblocker) | `main` | Dungeons, hunting, foraging, Kuudra, mining, profile viewer, bars, and UI customization |
| NoammAddons | [Noamm9/NoammAddons](https://github.com/Noamm9/NoammAddons) | `multiversion` | Dungeon solvers/maps, terminals, general item/keybind tools, visual overlays, and miscellaneous QoL |
| NoFrills | [WhatYouThing/NoFrills](https://github.com/WhatYouThing/NoFrills) | `main` | General QoL, tweaks, solvers, fishing, hunting, dungeons, Kuudra, slayers, mining, and farming |
| Feesh | [Sleepy-Panda/Feesh](https://github.com/Sleepy-Panda/Feesh) | `develop` | Fishing alerts, trackers, overlays, chat sharing, item indicators, rendering, and personal bests |
| Athen | [skies-starred/Athen](https://github.com/skies-starred/Athen) | `master` | General QoL, rendering, slayers, Kuudra, and dungeons |

## License review reminders

The repository metadata and checked-in license files should both be inspected before reusing code or assets. A repository's top-level license does not necessarily describe every bundled dependency, asset, or contributed component.

The initial repository metadata review indicated these license families:

| Project | Initial license identifier | Required follow-up |
|---|---|---|
| SkyHanni | LGPL-2.1 | Verify the exact checked-in license version and any file-level notices. Do not assume copied code can be relicensed under SE's GPL-3.0-or-later terms. |
| Skyblocker | LGPL-3.0 family | Verify the exact license text and metadata wording (including whether it is `-only` or `-or-later`). |
| NoammAddons | CC0-1.0 | Verify repository license and any third-party files/assets before reuse. |
| NoFrills | GPL-3.0 family | Preserve the exact upstream license conditions; do not assume GPL-3.0-only code becomes GPL-3.0-or-later. |
| Feesh | Apache-2.0 | Preserve required copyright, license, and NOTICE information for reused portions. |
| Athen | BSD-3-Clause | Preserve copyright and license notices and the required disclaimer. |

**Important:** this is a research checklist, not legal advice or a final compatibility determination. Before copying or adapting code, inspect the exact license text, file headers, third-party notices, and the specific files involved. In particular, do not combine code under licenses with incompatible terms without resolving that issue first. Reimplementing an idea independently is different from copying protected source code, but it still requires care around assets, trademarks, and any applicable terms.

SE's own project code is marked GPL-3.0-or-later. That does not change the license of third-party code, assets, fonts, or libraries already used by SE. Continue maintaining the root [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) and the applicable license files.

## Attribution and implementation record

For each upstream feature selected for SE, record:

- Feature name and SE category.
- Upstream project and exact branch/commit used for research.
- Exact source file paths (link directly to the file or directory).
- Original author/contributor where identifiable.
- License applying to the copied/adapted component.
- Whether the work is an independent implementation, an adaptation, or copied/modified code.
- Any assets, APIs, libraries, or data files required.
- SE status: Planned, In progress, Implemented, Deferred, or Not planned.

Prefer native SE implementations that fit SE's module/event/config architecture. Avoid importing entire upstream frameworks when only a small, separable feature is needed.
