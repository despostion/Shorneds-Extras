# License review status

**No license change has been made by this documentation update.** The repository's current top-level license remains Apache License 2.0, and the mod metadata and packaged license must continue to reflect that until a separately reviewed license migration is completed.

The project maintainer has expressed an intention to evaluate **GPL-3.0-or-later** for SE-authored work. Do not interpret that intention as relicensing existing files, third-party material, or past releases.

## Required checks before a GPL-3.0-or-later migration

- [ ] Identify the copyright holder(s) and provenance of each code area, including code inherited or adapted from SkyblockOverhaul.
- [ ] Confirm that each contributor's applicable grant permits relicensing under GPL-3.0-or-later. Apache-2.0 compatibility alone does not establish that every contributor's work is owned by the project maintainer.
- [ ] Inventory bundled and compile/runtime dependencies, including WeaveUI, HM API, RenderChest, Vorbis support, JLayer, and any nested or shaded artifacts; record their exact versions and licenses.
- [ ] Inventory fonts, icons, textures, and other bundled assets and verify their individual terms.
- [ ] Preserve all upstream copyright, attribution, NOTICE, and license files required by the applicable terms.
- [ ] Decide whether any third-party components must remain separately licensed or be excluded from a project-wide license statement.
- [ ] Update the root license, Fabric metadata, JAR packaging, README, contribution terms, and any per-file notices together.
- [ ] Have the resulting licensing arrangement reviewed before publishing a release under the new terms.

## Current declarations

- Root `LICENSE`: Apache License 2.0.
- `fabric.mod.json`: currently declares `Apache-2.0`.
- The build packages the root license in the mod JAR as `LICENSE_se`.

This file is an audit checklist, not legal advice or a substitute for reviewing the actual source and dependency license texts.
