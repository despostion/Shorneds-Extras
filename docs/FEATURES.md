# Upstream Feature Catalog

This catalog inventories notable user-facing features found in the six projects being evaluated as references for Shorned's Extras (SE). It is a discovery and planning document, **not a promise that SE currently contains these features**.

Feature names are grouped by gameplay area rather than copied wholesale from each project's configuration tree. Similar features are consolidated where useful, while project-specific implementations and special cases remain attributed. Upstream projects evolve; this snapshot is based on the source branches linked in [Sources](SOURCES.md), checked on 2026-12-18.

**Status convention:** every item below is an upstream feature candidate. SE implementation status must be checked against SE's own source and release notes before marking anything implemented.

## General quality of life

- **Chat customization and filtering** — message formatting, channel indicators, chat filters, compact messages, chat peeking, translation, sound responses, chat rules, message actions, and configurable chat behavior. (SkyHanni, Skyblocker, NoFrills, NoammAddons)
- **Chat and coordinate waypoints** — turn shared coordinates or detected messages into navigable waypoints; share and manage locations. (SkyHanni, Skyblocker, NoFrills)
- **Command shortcuts and keybinds** — custom command bindings, shortcuts, party commands, loadout/wardrobe bindings, and activity-specific hotkeys. (SkyHanni, Athen, NoFrills, NoammAddons)
- **Inventory and slot protection** — slot binding/locking, item protection, click restrictions, inventory search, storage overlays, and safeguards against accidental drops, sales, or salvage. (SkyHanni, Athen, NoFrills, NoammAddons)
- **Item tooltips and item information** — item value and craft cost, item quality, rarity, enchant formatting, missing-enchant checks, item age/color, item counts, and additional SkyBlock-specific tooltip data. (SkyHanni, Athen, NoFrills, NoammAddons)
- **Wardrobe, equipment, and loadout helpers** — wardrobe/equipment keybinds, quick swapping, loadout shortcuts, and equipment information. (SkyHanni, Athen, NoFrills)
- **Party and player utilities** — party finder enhancements, party commands, marked-player notifications, player lists, lobby markers, and player/stat previews. (SkyHanni, Skyblocker, Athen, NoFrills)
- **Movement and input tweaks** — auto sprint, snap tap, GUI navigation, hotbar swap/scroll behavior, mouse-lock helpers, and input fixes. (Athen, NoFrills, NoammAddons, Skyblocker)
- **Sound controls** — sound replacement, sound muting/blocking, custom alerts, and activity-specific sound cues. (Athen, NoFrills, Feesh, SkyHanni, NoammAddons)
- **Performance and diagnostics** — lag/FPS-related indicators, render optimizers, debug displays, and update checks. (Athen, NoFrills, NoammAddons, Skyblocker)
- **Calendar and event helpers** — event dates, timers, reminders, and event-related status displays. (NoFrills, SkyHanni, Feesh)

## HUD, overlays, and rendering

- **Movable HUD system** — configurable, movable, scalable overlays and HUD editors. (Skyblocker, Athen, Feesh, NoammAddons, SkyHanni)
- **Player status bars** — health, absorption, mana, defense, XP, speed, oxygen, vitality, and related status indicators. (Skyblocker, NoammAddons)
- **Dungeon maps and minimaps** — room maps, player positions, room labels, secret markers, and map synchronization. (Skyblocker, NoammAddons)
- **Entity and object highlighting** — configurable outlines, glows, tracers, hitboxes, and markers for mobs, drops, objects, and interactables. (SkyHanni, Skyblocker, Athen, NoFrills, Feesh, NoammAddons)
- **Visual cleanup and rendering controls** — hide selected particles, entities, nametags, damage splashes, fog, fire, or other distracting effects; adjust rendering and visual scale. (SkyHanni, Skyblocker, Athen, NoFrills, Feesh, NoammAddons)
- **Custom item and armor visuals** — item renaming, armor dyes/trims/models, glint, tooltip styling, item scale, and viewmodel customization. (Skyblocker, Athen, NoFrills)
- **World and environment visuals** — time/tint changes, lava-to-water rendering, custom highlights, and other world-specific visual adjustments. (NoammAddons, Athen, Feesh, Skyblocker)

## Dungeons

- **Dungeon map and room information** — minimap, room preview, room labels, room synchronization, secret tracking, and room alerts. (Skyblocker, NoammAddons)
- **Secret assistance** — secret waypoints, secret trackers, bat highlighting, and movement/tool-assisted secret helpers. (Skyblocker, NoFrills, NoammAddons)
- **Puzzle solvers** — assistance for Three Weirdos, Blaze, Creeper Beams, Quiz, Tic-Tac-Toe, Water Board, Silverfish, Ice Fill, Boulder, Teleport Maze, and related puzzle/device variants. (Skyblocker, NoFrills, NoammAddons)
- **Terminal and device helpers** — terminal solvers/simulators, click-order displays, incorrect-click prevention, terminal waypoints, device timers, and F7/M7 HUDs. (Skyblocker, Athen, NoFrills, NoammAddons, SkyHanni)
- **Dungeon score and run tracking** — score calculators, run splits, milestone/death counters, and run summaries. (Skyblocker, Athen, NoFrills, NoammAddons, SkyHanni)
- **Mob and boss assistance** — starred mob, miniboss, Livid, Spirit Bow, Wither Dragon, Guardian, Deathmite, and other encounter highlights; boss health and timers. (Skyblocker, NoFrills, NoammAddons, SkyHanni)
- **Party and class overlays** — class-colored nametags, teammate information, Spirit Leap overlays/keybinds, party finder stats, and duplicate-class alerts. (Skyblocker, Athen, NoFrills, NoammAddons, SkyHanni)
- **Dungeon loot and Croesus helpers** — chest profit/value, unopened chest highlights, reroll tracking, salvage helpers, rare-drop alerts, and item quality. (Skyblocker, Athen, NoFrills, NoammAddons, SkyHanni)
- **Dungeon quality-of-life** — door/key highlighting, blood camp helpers, auto requeue, refill helpers, clean-end behavior, low-health alerts, and sound/message filtering. (Skyblocker, NoFrills, NoammAddons, SkyHanni)

## Kuudra and Crimson Isle

- **Supply and build guidance** — supply, supply-pile, fuel-cell, and drop-off waypoints; build timers; crate priority; and teammate highlights. (Athen, Skyblocker, NoFrills)
- **Kuudra encounter helpers** — stun/build assistance, hitboxes, danger warnings, perk/shop cleanup, fresh-tool timers, and run splits/breakdowns. (Athen, Skyblocker, NoFrills)
- **Kuudra loot and queue tools** — loot valuation, Croesus/Vesuvius helpers, automatic requeue, and run statistics. (Athen, Skyblocker, NoFrills)
- **Crimson Isle utilities** — Dojo assistance, fog settings, mob highlighting, and area-specific timers or reminders. (Skyblocker, SkyHanni, Feesh)

## Slayers and combat

- **Slayer boss and miniboss highlights** — configurable boss/miniboss markers, glow, tracers, and phase-specific indicators. (Athen, NoFrills, SkyHanni)
- **Slayer timers and alerts** — spawn/kill timers, spawn warnings, phase timers, and encounter alerts. (Athen, NoFrills, SkyHanni)
- **Slayer damage and phase helpers** — pillar/egg hit displays, attunement information, vengeance tracking, beacon/glyph tracers, and laser/particle cleanup. (Athen, NoFrills, SkyHanni)
- **Slayer statistics and drop tracking** — kill statistics, RNG meter information, rare-drop alerts, item profit, and session tracking. (Athen, SkyHanni)
- **Combat indicators** — damage indicators, time-to-kill, ferocity/quiver/summoning displays, and boss health information. (SkyHanni, NoammAddons, Skyblocker)
- **Diana / Mythological Ritual** — burrow detection and position guesses, route/chain tracking, rare mob highlighting, loot/drop tracking, event statistics, party loot-share utilities, and Sphinx assistance. (SkyHanni, NoFrills; SE also has existing Diana-related modules)

## Fishing

- **Sea creature alerts** — configurable title/sound alerts for catches, rare creatures, rare drops, party catches, and special spawns. (Feesh, NoFrills)
- **Fishing trackers and statistics** — profit, catches, sea-creature counts, efficiency, session/total summaries, personal bests, and area-specific trackers. (Feesh, SkyHanni)
- **Fishing timers** — hook timers, barn timers, deployable/consumable timers, weather timers, and event countdowns. (Feesh, SkyHanni)
- **Fishing hotspots and waypoints** — hotspot detection, radar guesses, spawn/gone alerts, waypoint display, and party sharing. (Feesh, NoFrills)
- **Trophy fishing** — trophy fish/frog counters, catch messages, rarity filtering, discovered-fish alerts, and personal records. (Feesh, SkyHanni)
- **Fishing chat tools** — compact catch messages, loot-share messages, party commands, catch sharing, and configurable message filters. (Feesh, SkyHanni)
- **Fishing item overlays** — bait/rod-part indicators, bottle charge, Moby-Duck progress, and item-slot flags. (Feesh)
- **Fishing rendering and audio** — rare-creature highlights, other-player hook hiding, player hiding near bobber, lava/water visual changes, and targeted sound muting. (Feesh)

## Mining

- **Mining location and route helpers** — Crystal Hollows maps, waypoint detection/sharing, nucleus routes, wishing-compass assistance, and metal-detector helpers. (Skyblocker, SkyHanni)
- **Mining puzzle solvers** — Dwarven Mines Fetchur, Puzzler, Fossil Muncher, and related activity helpers. (Skyblocker)
- **Mining highlights and fixes** — corpse/end-node/ghost highlights, commission markers, gemstone desync fixes, and block-breaking progress fixes. (NoFrills, Skyblocker)
- **Mining timers and alerts** — pickaxe ability alerts, powder/chat filters, and activity-specific reminders. (NoFrills, SkyHanni)

## Farming, Garden, Foraging, and Hunting

- **Garden visitors and requests** — visitor timers, alerts, item requirement displays, item highlights, and price information. (SkyHanni)
- **Crop progression and fortune** — crop milestone displays, ETA estimates, farming fortune breakdowns, optimal speed, and contest calculations. (SkyHanni)
- **Composter and Garden management** — composter status/upgrades, cost/profit overlays, low-resource notifications, plot borders, and plot information. (SkyHanni, Skyblocker)
- **Farming event helpers** — Jacob contest timers, medal/fortune requirements, contest statistics, and crop drop counters. (SkyHanni)
- **Foraging assistance** — sweep/progress overlays, beacon tuning, and tree-breaking progress displays. (Skyblocker, SkyHanni, NoFrills)
- **Hunting and wildlife helpers** — mob/highlight tools, hunting-box/shard information, lasso HUD/alerts, and area-specific puzzle assistance. (Skyblocker, NoFrills)

## Bazaar, Auction House, economy, and profiles

- **Item and chest valuation** — lowest-bin/craft-cost tooltips, dungeon/Kuudra chest profit, chest contents valuation, and item price overlays. (Athen, SkyHanni, NoFrills, NoammAddons)
- **Auction House assistance** — auction highlighting, outbid warnings, underbid price copying, price comparisons, and item search shortcuts. (SkyHanni)
- **Bazaar and shop helpers** — purchase quantity calculations, shop price displays, and upgrade/recipe cost assistance. (SkyHanni)
- **Profile viewer and account statistics** — skills, slayers, Catacombs, collections, inventories, net worth, and magical power. (Skyblocker)
- **Progress and collection tracking** — bestiary, skill, minion, collection, and event progression displays. (SkyHanni, NoFrills, Skyblocker)

## Other activity-specific tools

- **Hunting and foraging region solvers** — region-specific mob markers, puzzle solvers, shard helpers, and beacon tools. (Skyblocker, NoFrills)
- **Rift and event helpers** — timers, guide highlights, warnings, and event-specific progress displays. (SkyHanni)
- **Minion and collection helpers** — minion upgrade/crafting assistance and item/collection counters. (SkyHanni)
- **General SkyBlock interface helpers** — GUI navigation, recipe lookup, profile/container views, calendar calculations, and inventory menu enhancements. (NoFrills, Skyblocker, SkyHanni)

## Project-specific feature inventories

These project pages and repositories are the authoritative starting points for the full upstream lists:

| Project | Feature reference |
|---|---|
| SkyHanni | [Detailed feature list](https://github.com/SkyHanniStudios/SkyHanni/blob/beta/docs/FEATURES.md) |
| Skyblocker | [README feature list](https://github.com/SkyblockerMod/Skyblocker/blob/main/README.md) |
| NoammAddons | [Source tree](https://github.com/Noamm9/NoammAddons/tree/multiversion/src/main/kotlin/com/github/noamm9/features/impl) |
| NoFrills | [README feature list](https://github.com/WhatYouThing/NoFrills/blob/main/README.md) |
| Feesh | [README feature list](https://github.com/Sleepy-Panda/Feesh/blob/develop/README.md) |
| Athen | [README feature list](https://github.com/skies-starred/Athen/blob/master/README.md) |

## How to use this catalog

1. Treat this as the candidate pool for SE, not a commitment to port every item.
2. Before implementation, check whether SE already has an equivalent feature and whether the upstream implementation is technically compatible with Minecraft 26.2/26.3.
3. Record the exact upstream source files, license, required attribution, and any asset/API dependencies for each selected feature.
4. Implement features as native SE modules where practical; do not import an upstream framework or unrelated code just to obtain one feature.
5. Update the catalog when a feature is selected, implemented, deferred, or ruled out. Use the status labels **Planned**, **In progress**, **Implemented**, **Deferred**, and **Not planned** in future tracking notes.
