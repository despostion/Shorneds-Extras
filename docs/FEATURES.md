# SkyBlock feature comparison

A comparison of notable user-facing features across six open-source Hypixel SkyBlock mods, grouped by category, with which reference mods offer each feature and whether **Shorned's Extras (SE)** already has an equivalent.

**Legend:** `●` = feature is present in that mod; `#` = number of the six reference mods with the feature; `✓` = SE has a known equivalent for the grouped feature; `◐` = SE has a related or partial implementation, but not the full grouped feature. A blank cell means the feature was not identified in the reviewed feature inventory; it does not prove the mod can never provide it.

This is a best-effort feature comparison, not a line-by-line audit of every setting or sub-feature. Related small features are grouped into the closest row. SE's column was refreshed against the current `main` source after Loadout and Wardrobe Keybinds were added. Upstream columns remain an inventory snapshot, not a fresh audit of every upstream branch. Before porting anything, verify the exact upstream implementation and source files. Snapshot: **December 18, 2026**.

## Totals

- **6** reference mods compared.
- **SE** is shown as a separate implementation column and is not included in the upstream `#` count.
- The catalog is a candidate/inventory list. A `✓` means an existing SE equivalent was identified during the initial review; it is not a claim of identical behavior or feature parity.

## Mods

| Code | Mod | License (initial review) | Source | Notes |
|---|---|---|---|---|
| SH | SkyHanni | LGPL-2.1 | [SkyHanniStudios/SkyHanni](https://github.com/SkyHanniStudios/SkyHanni) | Broad QoL, farming, mining, Diana, fishing, slayers, HUD |
| SB | Skyblocker | LGPL-3.0 family | [SkyblockerMod/Skyblocker](https://github.com/SkyblockerMod/Skyblocker) | Dungeons, mining, farming, hunting, UI, profile tools |
| NA | NoammAddons | CC0-1.0 | [Noamm9/NoammAddons](https://github.com/Noamm9/NoammAddons) | Dungeons, solvers, rendering, general QoL |
| NF | NoFrills | GPL-3.0 family | [WhatYouThing/NoFrills](https://github.com/WhatYouThing/NoFrills) | General QoL, inventory, chat, dungeons, slayers, mining |
| FE | Feesh | Apache-2.0 | [Sleepy-Panda/Feesh](https://github.com/Sleepy-Panda/Feesh) | Fishing alerts, trackers, overlays, rendering |
| AT | Athen | BSD-3-Clause | [skies-starred/Athen](https://github.com/skies-starred/Athen) | Slayers, Kuudra, dungeons, rendering, general QoL |

> **Licensing note:** identifiers above are an initial repository-level review, not a final determination for every file. Check the exact checked-in license, file headers, assets, and bundled dependencies before reusing code. Preserve the applicable upstream license and notices; SE's GPL-3.0-or-later license does not automatically relicense third-party components. See [SOURCES.md](SOURCES.md) and the repository's [third-party notices](../THIRD_PARTY_NOTICES.md).

## General QoL

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Chat filters, compact chat, message customization | ● | ● | ● | ● |  |  | 4 | ✓ |
| Chat waypoints / coordinate sharing | ● | ● |  | ● |  |  | 3 | ◐ |
| Command shortcuts and keybinds | ● |  | ● | ● |  | ● | 4 | ◐ |
| Party commands and party utilities | ● | ● | ● | ● |  | ● | 5 | ✓ |
| Inventory search | ● | ● | ● | ● |  |  | 4 |  |
| Item / slot protection and slot binding | ● | ● | ● | ● |  |  | 4 |  |
| Item value, craft cost, and tooltip information | ● | ● | ● | ● |  | ● | 5 |  |
| Wardrobe / equipment / loadout keybinds | ● |  | ● | ● |  | ● | 4 | ✓ |
| Sound replacement, muting, and custom alerts | ● |  | ● | ● | ● | ● | 5 |  |
| Calendar, event timers, and reminders | ● |  |  | ● | ● |  | 3 |  |
| Toggle sprint and movement/input tweaks |  | ● | ● | ● |  | ● | 4 | ◐ |

## HUD and rendering

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Movable / customizable HUD overlays | ● | ● | ● |  | ● | ● | 5 | ✓ |
| Player status bars (health, mana, defense, etc.) |  | ● | ● |  |  |  | 2 |  |
| FPS / ping / performance indicators |  |  | ● | ● |  | ● | 3 |  |
| Entity, mob, and object highlights / ESP | ● | ● | ● | ● | ● | ● | 6 | ◐ |
| Waypoints and world markers | ● | ● | ● | ● |  | ● | 5 | ◐ |
| Particle, entity, nametag, and visual hiding | ● | ● | ● | ● | ● | ● | 6 |  |
| Custom item / armor visuals and tooltip styling | ● | ● |  | ● |  | ● | 4 |  |
| World and environment visual changes |  | ● | ● |  | ● | ● | 4 |  |

## Mining

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Commissions HUD and completion indicators | ● | ● |  |  |  |  | 2 |  |
| Pickaxe ability alerts / cooldown | ● | ● |  | ● |  |  | 3 |  |
| Crystal Hollows map / location overlay | ● | ● | ● |  |  |  | 3 |  |
| Crystal Hollows waypoints / scanner / routes | ● | ● |  |  |  |  | 2 |  |
| Metal detector solver | ● | ● |  |  |  |  | 2 |  |
| Puzzler / Fetchur / mining puzzle solvers | ● | ● |  |  |  |  | 2 |  |
| Corpse / Mineshaft highlighting and waypoints | ● |  |  | ● |  |  | 2 |  |
| Powder / mining profit tracking | ● | ● |  |  |  |  | 2 |  |

## Farming, Garden, Foraging, and Hunting

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Garden visitor helper and requirements | ● | ● |  |  |  |  | 2 |  |
| Farming HUD, milestones, fortune, and ETA | ● | ● |  |  |  |  | 2 |  |
| Pest tracker / pest waypoints | ● | ● |  |  |  |  | 2 |  |
| Jacob's contest display and tracking | ● |  |  |  |  |  | 1 |  |
| Composter status and cost/profit helpers | ● | ● |  |  |  |  | 2 |  |
| Foraging progress / tree-breaking helpers | ● | ● |  | ● |  |  | 3 |  |
| Hunting, wildlife, and lasso helpers |  | ● |  | ● |  |  | 2 |  |
| Invisibug / subtle critter highlighting | ● | ● |  |  |  |  | 2 |  |

## Fishing

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Bobber / hook timer and display | ● |  |  |  | ● |  | 2 | ✓ |
| Sea creature alerts and catch notifications | ● |  |  | ● | ● |  | 3 |  |
| Sea creature highlights / HP display | ● |  |  |  | ● |  | 2 |  |
| Fishing profit, catch, and session tracker | ● |  |  |  | ● |  | 2 |  |
| Trophy fishing tracker and catch records | ● |  |  |  | ● |  | 2 |  |
| Fishing hotspots, radar, and waypoints |  |  |  | ● | ● |  | 2 |  |
| Fishing event / deployable / barn timers | ● |  |  |  | ● |  | 2 |  |
| Fishing particle, bobber, and visual helpers | ● | ● | ● |  | ● |  | 4 |  |

## Combat and slayers

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Mob highlight / combat ESP | ● | ● | ● | ● |  | ● | 5 |  |
| Slayer boss and miniboss highlights | ● | ● |  | ● |  | ● | 4 |  |
| Slayer spawn / phase / kill timers | ● |  |  | ● |  | ● | 3 | ✓ |
| Slayer damage and phase helpers | ● | ● |  | ● |  | ● | 4 |  |
| Slayer statistics, RNG, and drop tracking | ● |  |  |  |  | ● | 2 |  |
| Damage indicators and combat HUD | ● | ● | ● |  |  |  | 3 |  |
| Deployable / orb / flare timers | ● |  |  |  |  |  | 1 |  |
| Diana / Mythological Ritual helpers | ● | ● |  | ● |  |  | 3 | ✓ |

## Dungeons

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Dungeon map / minimap / room information |  | ● | ● |  |  |  | 2 |  |
| Secret tracking, waypoints, and assistance | ● | ● | ● | ● |  | ● | 5 |  |
| Dungeon score calculator | ● | ● | ● |  |  | ● | 4 |  |
| Run splits, milestones, and statistics | ● | ● | ● |  |  | ● | 4 | ◐ |
| Starred mob / miniboss highlights | ● | ● | ● | ● |  | ● | 5 |  |
| Puzzle solvers (Blaze, Weirdos, Beams, Quiz, etc.) | ● | ● | ● | ● |  | ● | 5 |  |
| Terminal and device solvers / simulators | ● | ● | ● | ● |  | ● | 5 |  |
| Terminal waypoints and click-order guidance | ● | ● | ● |  |  | ● | 4 |  |
| Party finder and class / teammate overlays | ● | ● | ● | ● |  | ● | 5 |  |
| Spirit Leap / leap menu helpers | ● | ● | ● |  |  | ● | 4 |  |
| Blood camp, door, and key helpers | ● | ● | ● | ● |  | ● | 5 |  |
| Boss / floor timers and encounter indicators | ● | ● | ● |  |  | ● | 4 |  |
| Chest profit, Croesus, and loot helpers | ● | ● | ● | ● |  | ● | 5 |  |
| Dungeon item / salvage helpers | ● | ● | ● |  |  | ● | 4 |  |

## Kuudra and Crimson Isle

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Kuudra supply / pearl waypoints | ● | ● |  | ● |  | ● | 4 |  |
| Kuudra build / stun / encounter assistance |  | ● |  | ● |  | ● | 3 |  |
| Kuudra run timers, splits, and statistics |  | ● |  | ● |  | ● | 3 |  |
| Dojo helpers | ● | ● | ● |  |  |  | 3 |  |
| Crimson Isle mob / area helpers and visual tweaks | ● | ● |  |  | ● | ● | 4 |  |

## Events and other areas

| Feature | SH | SB | NA | NF | FE | AT | # | SE |
|---|---|---|---|---|---|---|---:|---|
| Rift guides, timers, and activity helpers | ● |  |  |  |  |  | 1 |  |
| Enigma soul waypoints | ● | ● |  |  |  |  | 2 |  |
| Carnival / Chocolate Factory / seasonal event helpers | ● | ● | ● |  |  |  | 3 |  |
| Minion, collection, and progression tracking | ● | ● |  | ● |  |  | 3 |  |
| Profile viewer and account statistics |  | ● |  |  |  |  | 1 | ✓ |
| Bazaar / Auction House / price helpers | ● | ● |  | ● |  | ● | 4 |  |

## How to read the SE column

The SE column is deliberately conservative. It only marks an existing equivalent where one was identified in the current SE source review. A blank does not mean the feature is impossible or unwanted; it means the feature still needs a proper comparison against SE's implementation.

Known existing equivalents marked in this initial pass include:
- **Loadout keybinds** — SE's LoadoutKeybinds module equips configured loadouts and changes pages in the Loadouts menu.
- **Wardrobe / equipment keybinds** — SE's WardrobeKeybinds module supports armor and equipment wardrobe menus, with Simple, Hotbar, and Custom styles plus an optional unequip safeguard.
- **Chat filtering** — MessageHider and Diana's Sphinx chat hider provide targeted message filtering; this is not a general chat-waypoint parser.
- **Coordinate sharing / waypoints** — SE has a Send Coordinates keybind, Diana rare-mob coordinate sharing, and support for Patcher-style shared world waypoints. This is partial coverage, not general clickable coordinates in arbitrary chat messages.
- **Diana / Mythological Ritual helpers** — burrow detection and guesses, burrow routes, rare-mob detection/highlighting, Sphinx solver, party commands, loot/drop tracking, and related overlays.
- **Overlays** — movable Bobber, Legion, Magic Find, Diana, Kill Timer, Archfiend, Crown of Avarice, Chains, and Pickup Log displays (where enabled/available).
- **General QoL** — Fast AOTV, Century Cake reminders, Pickup Log, SkyBlock join tips, and mod-conflict notices.
- **Party / account tools** — the SE Party Finder, Profile Viewer, account/cloud configuration tools, and party-stat reporting.
- **Dungeons** — Dungeon Run Splits is present; this is not a claim that SE has a full dungeon solver suite.

The `◐` marker is intentional: it prevents existing partial functionality from being mistaken for full feature parity. The inventory above is based on source modules and their settings, not only on folder names.

## Recommended additions for SE

These are recommendations, not implemented features. Priority reflects player impact, usefulness outside a single niche activity, and how well the work fits SE's current architecture. The list deliberately favors general SkyBlock and Hunting/Galatea quality of life over a large Dungeons feature set.

| Priority | Candidate | Why it matters | Suggested first version |
|---|---|---|---|
| High | **Invisibug / subtle critter highlighter** | Invisibugs are particle-based critters that are unusually easy to miss. Both SkyHanni and Skyblocker already have dedicated highlighters, making this a proven Hunting QoL feature rather than a speculative idea. | Detect the relevant particle/entity pattern, maintain short-lived candidate positions, merge nearby detections as the bug moves, and render a configurable outline/marker. Add an enable toggle and color setting. Keep it visual-only: no automatic lasso use or catch automation. |
| High | **General chat waypoints** | SE can already send coordinates and receive certain shared waypoint formats, but players still lack a universal, convenient way to turn coordinate messages into markers. | Recognize common coordinate formats in supported chat channels, make valid coordinates clickable, create a named waypoint, and provide a configurable share-coordinates command/keybind. Add duplicate suppression and expiry settings. |
| High | **Item / slot protection** | Accidental drops, sales, salvages, or menu actions can destroy valuable items. This is broadly useful regardless of the activity a player is doing. | Let players protect selected items or inventory slots and block or confirm risky actions. Make the protection visible and easy to bypass deliberately; do not silently intercept unrelated clicks. |
| High | **Inventory search** | Finding an item across a full inventory or storage screen is a frequent friction point and a strong everyday QoL improvement. | Add a lightweight search field that highlights matching items in the open inventory/storage UI, with clear matching and no automatic item movement. |
| Medium | **Hunting session tracker and critter helpers** | Hunting has several distinct critters and shard goals. A small tracker would complement an Invisibug highlighter and give SE a useful Galatea feature set. | Track catches, shard counts, Hunting XP, and session rate from confirmed game messages; consider additional visual critter highlights only where detection is reliable. |
| Medium | **Custom sound and alert controls** | Important events can be missed in busy chat or while focused on another part of the screen. | Per-event sound toggles and volume controls for selected SkyBlock events, with sensible defaults and no excessive notification spam. |
| Medium | **Item value / tooltip improvements** | Quick value context helps players evaluate drops, inventory items, and rewards without repeatedly opening external tools. | Add optional, clearly sourced price/value lines to relevant tooltips; distinguish Bazaar, NPC, and estimated values and handle stale data gracefully. |
| Later | **Broader Garden / farming helpers** | Visitor requirements, pest activity, and farming progress are useful areas to expand once the core general-QoL items are covered. | Start with one focused helper (for example, visitor requirement summaries or pest status) rather than a large all-in-one farming suite. |
| Lower priority | **Expanded Dungeons solver suite** | It is a large area with substantial maintenance and parity expectations. | Keep it behind general QoL and Hunting work unless there is a specific dungeon feature SE users are asking for. |

### Invisibug implementation notes

The Hypixel SkyBlock Wiki describes Invisibugs as particle-based critters found in Moonglade Marsh, with the visible particle effect being easy to overlook. Catching them is a player action performed with a lasso; SE's helper should only improve visibility and tracking.

Existing reference implementations:
- [SkyHanni — InvisibugHighlighter.kt](https://github.com/SkyHanniStudios/SkyHanni/blob/beta/src/main/java/at/hannibal2/skyhanni/features/hunting/InvisibugHighlighter.kt)
- [SkyHanni — Invisibug highlight settings](https://github.com/SkyHanniStudios/SkyHanni/blob/beta/src/main/java/at/hannibal2/skyhanni/config/features/hunting/InvisibugHighlightConfig.kt)
- [Skyblocker — InvisibugHighlighter.java](https://github.com/SkyblockerMod/Skyblocker/blob/main/src/main/java/de/hysky/skyblocker/skyblock/foraging/galatea/InvisibugHighlighter.java)
- [Hypixel SkyBlock Wiki — Invisibug](https://hypixelskyblock.minecraft.wiki/w/Invisibug)

Use these links to understand expected behavior, not as permission to copy code. Check the exact source-file license and notices before adapting anything; an independent SE implementation is the cleanest starting point.

## Sources and verification

The feature matrix is a consolidated summary of the following upstream projects. Their feature names, configuration options, and implementations can change between releases.

| Code | Feature reference |
|---|---|
| SH | [SkyHanni repository](https://github.com/SkyHanniStudios/SkyHanni/tree/beta) |
| SB | [Skyblocker repository](https://github.com/SkyblockerMod/Skyblocker/tree/main) |
| NA | [NoammAddons repository](https://github.com/Noamm9/NoammAddons/tree/multiversion) |
| NF | [NoFrills repository](https://github.com/WhatYouThing/NoFrills/tree/main) |
| FE | [Feesh repository](https://github.com/Sleepy-Panda/Feesh/tree/develop) |
| AT | [Athen repository](https://github.com/skies-starred/Athen/tree/master) |

For each feature selected for implementation, add exact upstream file links, relevant contributors, the license applying to those files, required assets/dependencies, and whether SE's implementation is independent, adapted, or copied. See [SOURCES.md](SOURCES.md) for the licensing and attribution checklist.

## Automation / macro features

Automation that performs gameplay actions on the player's behalf can violate Hypixel rules and put accounts at risk. Such features are **not included as normal QoL candidates** in the comparison above. Any macro/automation found during upstream review should be documented separately, reviewed against current server rules, and excluded from SE unless there is a clear, permitted use case.
