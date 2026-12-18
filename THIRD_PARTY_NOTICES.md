# Third-party notices

The top-level [LICENSE](LICENSE) applies to Shorned's Extras (SE) project-owned code. It does not relicense separately distributed or bundled third-party components. Keep the applicable notices with those components when redistributing SE.

## SkyblockOverhaul assets

SE reuses selected publicly available assets from [SkyblockOverhaul/SBO](https://github.com/SkyblockOverhaul/SBO). The upstream project is licensed under Apache-2.0. The original authors retain copyright in their work; the Apache-2.0 terms and applicable attribution notices continue to apply to those assets.

A copy of the upstream license is included at [LICENSES/SkyblockOverhaul-Apache-2.0.txt](LICENSES/SkyblockOverhaul-Apache-2.0.txt).

## WeaveUI

SE bundles WeaveUI as a nested dependency (currently configured as version 0.14.1). WeaveUI releases after 0.12.20 are governed by the separate WeaveUI License, which permits an unmodified release to be bundled inside a mod and expressly states that the consuming mod may use any license. The WeaveUI code and its copyright remain separately licensed; this notice does not apply GPL-3.0-or-later to WeaveUI itself.

The upstream license is included at [LICENSES/WeaveUI-LICENSE.txt](LICENSES/WeaveUI-LICENSE.txt). The bundled release must retain its own license and copyright notice. WeaveUI's own third-party components retain their respective licenses.

## Bundled fonts

The following font files are separately licensed under the SIL Open Font License 1.1 (OFL-1.1), not GPL-3.0-or-later:

- JetBrains Mono — see [jetbrains-mono-license.txt](src/main/resources/assets/se/fonts/jetbrains-mono-license.txt).
- Nunito — see [nunito-license.txt](src/main/resources/assets/se/fonts/nunito-license.txt).

## Other dependencies

Other libraries and tools declared in the Gradle build retain their own licenses. The SE project license does not change those terms. Consult each dependency's upstream license and the notices shipped with its artifact before redistributing a modified or repackaged copy.

## Future ports and adaptations

For every future feature ported or adapted from another project, record at minimum:

- Feature name and the exact SE files containing the port or adaptation.
- Original project and source URL(s), including exact upstream file paths.
- Original author(s) or copyright holder(s), where stated.
- Original license and any required notices.
- Whether the implementation is a direct port, an adaptation, or an independent reimplementation.

Only incorporate code whose license permits the intended GPL-3.0-or-later combination. Do not remove or overwrite upstream copyright or attribution headers.
