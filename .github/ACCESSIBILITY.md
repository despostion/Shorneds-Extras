# Accessibility

Shorned's Extras aims to make its client screens, settings, and HUD overlays usable by as many players as practical. Accessibility is an ongoing engineering goal, not a claim that every part of the mod is currently accessible.

## Current limitations

SE contains custom-drawn screens and overlays. Depending on the screen and the Minecraft version, some controls may not be exposed to Minecraft's Narrator or external screen readers, and some interactions may currently require a mouse. Please report barriers even when a complete solution is not immediately obvious.

## Design and implementation guidance

When adding or changing UI, contributors should:

- **Support GUI scaling:** keep controls, text, and important status information usable at different Minecraft GUI scales; avoid clipping and overlapping.
- **Use readable text:** prefer clear labels, adequate spacing, and sufficient contrast against the actual background.
- **Do not rely on color alone:** pair color-coded states with text, shape, icons, patterns, or another distinguishable cue.
- **Make interaction discoverable:** provide clear labels, tooltips, selected/disabled states, and feedback for actions.
- **Respect input preferences:** use Minecraft's standard screen navigation and keybinding conventions where possible; avoid unnecessary mouse-only interactions.
- **Keep overlays manageable:** allow positioning, resizing, or disabling where the feature supports it; avoid covering critical game information by default.
- **Communicate state:** make loading, success, warning, and error states distinguishable without depending only on animation or color.
- **Avoid unnecessary motion:** do not make flashing, rapid movement, or animation the only way to convey information.
- **Test in context:** check the UI at more than one GUI scale and with relevant Minecraft accessibility options enabled.

These are project guidelines, not a guarantee that every existing component currently meets them.

## Reporting an accessibility issue

Open an [issue](https://github.com/despostion/Shorneds-Extras/issues) and include:

- The screen, setting, overlay, or feature involved.
- What you were trying to do and what happened.
- Your Minecraft version, SE version, and GUI scale, if relevant.
- The input method or assistive technology involved, if you are comfortable sharing it.
- A screenshot or short description of the problem, if useful.

You do not need to disclose a diagnosis or personal medical information. If the issue also exposes a security vulnerability, follow [SECURITY.md](SECURITY.md) instead of filing a public issue.
