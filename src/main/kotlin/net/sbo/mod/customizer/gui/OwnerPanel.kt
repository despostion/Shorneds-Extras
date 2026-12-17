package net.sbo.mod.customizer.gui

import net.sbo.weaveui.core.dsl.NodeBuilder
import net.sbo.weaveui.core.dsl.button
import net.sbo.weaveui.core.dsl.colorInput
import net.sbo.weaveui.core.dsl.div
import net.sbo.weaveui.core.dsl.input
import net.sbo.weaveui.core.dsl.select
import net.sbo.mod.customizer.CustomizerEffect
import net.sbo.mod.customizer.CustomizerEffects
import net.sbo.mod.customizer.CustomizerLook
import net.sbo.mod.customizer.CustomizerMotion
import net.sbo.mod.customizer.CustomizerPart
import net.sbo.mod.customizer.CustomizerSettings
import net.sbo.mod.customizer.OwnCustomizerResponse
import net.sbo.mod.customizer.PartColor

/** A full appearance preset for every editable name component, plus the owner's badge palette. */
private data class OwnerPalette(
    val name: String,
    val badge: String,
    val icon: String,
    val colors: Map<String, PartColor>,
)

private fun part(
    color: String,
    to: String? = null,
    effect: String = CustomizerEffect.STATIC,
    motion: String = CustomizerMotion.NONE,
    bold: Boolean = false,
    italic: Boolean = false,
    open: String? = null,
    close: String? = null,
    plus: String? = null,
) = PartColor(
    color = color, to = to, effect = effect, motion = motion,
    bold = true.takeIf { bold }, italic = true.takeIf { italic },
    open = open, close = close, plus = plus,
)

private fun palette(
    name: String, badge: String, icon: String,
    stat: PartColor, tag: PartColor, level: PartColor, rank: PartColor, displayName: PartColor,
) = OwnerPalette(
    name, badge, icon,
    mapOf(
        CustomizerPart.STAT to stat,
        CustomizerPart.TAG to tag,
        CustomizerPart.LEVEL to level,
        CustomizerPart.RANK to rank,
        CustomizerPart.NAME to displayName,
    ),
)

private val OWNER_PALETTES = listOf(
    palette("Royal", "#FFD54A", "♛",
        part("#55FFFF", "#5599FF", CustomizerEffect.WAVE, bold = true),
        part("#FFD54A", "#FFF1A8", CustomizerEffect.WAVE, bold = true, open = "#AAAAAA", close = "#AAAAAA"),
        part("#55FFFF", "#5599FF", CustomizerEffect.WAVE, open = "#55FFFF", close = "#55FFFF"),
        part("#FF5555", "#FFAA55", CustomizerEffect.WAVE, open = "#55FFFF", close = "#55FFFF", plus = "#FFFF55"),
        part("#55FFFF", "#FF55FF", CustomizerEffect.WAVE, bold = true)),
    palette("Mint", "#65E6B3", "✦",
        part("#B8FFE5", "#65E6B3", CustomizerEffect.SHINE),
        part("#65E6B3", "#D3FFF0", CustomizerEffect.WAVE, open = "#AAAAAA", close = "#AAAAAA"),
        part("#65E6B3", "#B8FFE5", CustomizerEffect.WAVE, open = "#65E6B3", close = "#65E6B3"),
        part("#55FFFF", "#65E6B3", CustomizerEffect.WAVE, open = "#55FFFF", close = "#55FFFF", plus = "#65E6B3"),
        part("#65E6B3", "#E9FFF6", CustomizerEffect.WAVE, bold = true)),
    palette("Ember", "#FF785A", "★",
        part("#FFD166", "#FF785A", CustomizerEffect.WAVE, bold = true),
        part("#FF785A", "#FFD166", CustomizerEffect.WAVE, bold = true, open = "#AAAAAA", close = "#AAAAAA"),
        part("#FFB15A", "#FFE08A", CustomizerEffect.WAVE, open = "#FFB15A", close = "#FFB15A"),
        part("#FF5555", "#FFB15A", CustomizerEffect.WAVE, open = "#FFB15A", close = "#FFB15A", plus = "#FFFF55"),
        part("#FF785A", "#FFD166", CustomizerEffect.WAVE, bold = true)),
    palette("Violet", "#C792EA", "◆",
        part("#C792EA", "#82AAFF", CustomizerEffect.WAVE),
        part("#C792EA", "#E6CCFF", CustomizerEffect.WAVE, bold = true, open = "#AAAAAA", close = "#AAAAAA"),
        part("#82AAFF", "#C792EA", CustomizerEffect.WAVE, open = "#82AAFF", close = "#82AAFF"),
        part("#FF79C6", "#C792EA", CustomizerEffect.WAVE, open = "#82AAFF", close = "#82AAFF", plus = "#FF79C6"),
        part("#C792EA", "#82AAFF", CustomizerEffect.WAVE, bold = true)),
    palette("Frost", "#8EDBFF", "❖",
        part("#E7FAFF", "#8EDBFF", CustomizerEffect.SHINE),
        part("#8EDBFF", "#E7FAFF", CustomizerEffect.WAVE, open = "#AAAAAA", close = "#AAAAAA"),
        part("#8EDBFF", "#55FFFF", CustomizerEffect.WAVE, open = "#8EDBFF", close = "#8EDBFF"),
        part("#55FFFF", "#8EDBFF", CustomizerEffect.WAVE, open = "#55FFFF", close = "#55FFFF", plus = "#FFFFFF"),
        part("#8EDBFF", "#FFFFFF", CustomizerEffect.WAVE, bold = true)),
    palette("Sunset", "#FF9A76", "☀",
        part("#FFD166", "#EF476F", CustomizerEffect.WAVE),
        part("#FF9A76", "#FFD166", CustomizerEffect.WAVE, open = "#AAAAAA", close = "#AAAAAA"),
        part("#FFD166", "#EF476F", CustomizerEffect.WAVE, open = "#FFD166", close = "#FFD166"),
        part("#EF476F", "#FF9A76", CustomizerEffect.WAVE, open = "#FFD166", close = "#FFD166", plus = "#FFD166"),
        part("#EF476F", "#FFD166", CustomizerEffect.WAVE, bold = true)),
    palette("Ocean", "#35C9C3", "❖",
        part("#35C9C3", "#4776E6", CustomizerEffect.WAVE),
        part("#35C9C3", "#8BE9FD", CustomizerEffect.WAVE, open = "#AAAAAA", close = "#AAAAAA"),
        part("#8BE9FD", "#35C9C3", CustomizerEffect.WAVE, open = "#8BE9FD", close = "#8BE9FD"),
        part("#4776E6", "#35C9C3", CustomizerEffect.WAVE, open = "#8BE9FD", close = "#8BE9FD", plus = "#35C9C3"),
        part("#35C9C3", "#4776E6", CustomizerEffect.WAVE, bold = true)),
    palette("Neon", "#B8FF4A", "✦",
        part("#B8FF4A", "#55FFFF", CustomizerEffect.WAVE, bold = true),
        part("#B8FF4A", "#E6FF9E", CustomizerEffect.SHINE, bold = true, open = "#AAAAAA", close = "#AAAAAA"),
        part("#55FFFF", "#B8FF4A", CustomizerEffect.WAVE, open = "#55FFFF", close = "#55FFFF"),
        part("#FF55FF", "#B8FF4A", CustomizerEffect.WAVE, open = "#55FFFF", close = "#55FFFF", plus = "#B8FF4A"),
        part("#B8FF4A", "#55FFFF", CustomizerEffect.WAVE, bold = true)),
    palette("Ruby", "#FF5263", "◆",
        part("#FF8791", "#FF5263", CustomizerEffect.WAVE),
        part("#FF5263", "#FF8791", CustomizerEffect.WAVE, bold = true, open = "#AAAAAA", close = "#AAAAAA"),
        part("#FF8791", "#FFC1C6", CustomizerEffect.WAVE, open = "#FF8791", close = "#FF8791"),
        part("#FF5263", "#C9184A", CustomizerEffect.WAVE, open = "#FF8791", close = "#FF8791", plus = "#FFD166"),
        part("#FF5263", "#FFB3BA", CustomizerEffect.WAVE, bold = true)),
    palette("Aurora", "#7EF7C9", "✧",
        part("#7EF7C9", "#7AA2FF", CustomizerEffect.WAVE),
        part("#7EF7C9", "#C4A7FF", CustomizerEffect.WAVE, open = "#AAAAAA", close = "#AAAAAA"),
        part("#7AA2FF", "#7EF7C9", CustomizerEffect.WAVE, open = "#7AA2FF", close = "#7AA2FF"),
        part("#C4A7FF", "#7EF7C9", CustomizerEffect.WAVE, open = "#7AA2FF", close = "#7AA2FF", plus = "#7EF7C9"),
        part("#7EF7C9", "#C4A7FF", CustomizerEffect.WAVE, bold = true)),
    palette("Monochrome", "#E5E7EB", "◇",
        part("#FFFFFF", "#AAB1BA", CustomizerEffect.SHINE),
        part("#E5E7EB", "#FFFFFF", CustomizerEffect.WAVE, open = "#888888", close = "#888888"),
        part("#C8CDD4", "#FFFFFF", CustomizerEffect.WAVE, open = "#C8CDD4", close = "#C8CDD4"),
        part("#AAB1BA", "#FFFFFF", CustomizerEffect.WAVE, open = "#C8CDD4", close = "#C8CDD4", plus = "#FFFFFF"),
        part("#FFFFFF", "#B8BEC7", CustomizerEffect.WAVE, bold = true)),
    palette("Rose Gold", "#E6A7A1", "✿",
        part("#F6D5C8", "#E6A7A1", CustomizerEffect.SHINE),
        part("#E6A7A1", "#F6D5C8", CustomizerEffect.WAVE, open = "#AAAAAA", close = "#AAAAAA"),
        part("#F6D5C8", "#D98C86", CustomizerEffect.WAVE, open = "#F6D5C8", close = "#F6D5C8"),
        part("#D98C86", "#E6A7A1", CustomizerEffect.WAVE, open = "#F6D5C8", close = "#F6D5C8", plus = "#FFD166"),
        part("#E6A7A1", "#F6D5C8", CustomizerEffect.WAVE, bold = true)),
    palette("Arcade", "#FF55FF", "★",
        part("#55FFFF", "#FF55FF", CustomizerEffect.WAVE, bold = true),
        part("#FF55FF", "#55FFFF", CustomizerEffect.WAVE, bold = true, open = "#AAAAAA", close = "#AAAAAA"),
        part("#FFFF55", "#55FFFF", CustomizerEffect.WAVE, open = "#FFFF55", close = "#FFFF55"),
        part("#FF5555", "#FF55FF", CustomizerEffect.WAVE, open = "#FFFF55", close = "#FFFF55", plus = "#55FFFF"),
        part("#55FFFF", "#FF55FF", CustomizerEffect.WAVE, bold = true)),
    palette("Minimal", "#B7C4D8", "✦",
        part("#D7DEE8"),
        part("#B7C4D8", open = "#888888", close = "#888888"),
        part("#C4CFDE", open = "#C4CFDE", close = "#C4CFDE"),
        part("#AEBBD0", open = "#C4CFDE", close = "#C4CFDE", plus = "#D7DEE8"),
        part("#E6EBF2", bold = true)),
)

internal fun NodeBuilder.ownerPanel(
    customizer: OwnCustomizerResponse,
    settings: CustomizerSettings,
    onChange: (CustomizerSettings) -> Unit,
) {
    div(className = "cz-hint cz-note") { +"These controls are available only to the verified SE owner account." }

    row("Full look presets", "Each template styles your badge, stat, tag, level, rank and name. It keeps your chosen name, stat and display locations.") {
        div(className = "cz-inline cz-owner-palettes") {
            OWNER_PALETTES.forEach { palette ->
                button(className = "cz-choice", onClick = { onChange(settings.apply(palette)) }) { +palette.name }
            }
        }
    }

    row("Badge effect", "Changes the owner badge independently from the name effect in the Name tab.") {
        select(
            value = badgeEffect(settings),
            onChange = { choice -> onChange(settings.withBadgeEffect(choice.value)) },
            className = "cz-select",
        ) {
            option("static", "No animation")
            option("wave", "Subtle gradient")
            option("shine", "Shimmer")
        }
    }

    row("Owner label", "The label shown on your owner nametag.") {
        input(value = settings.ownerLabel, onInput = { event ->
            val text = event.value.filter { it.isLetterOrDigit() || it == '_' }.take(16)
            onChange(settings.copy(ownerLabel = text.ifBlank { "OWNER" }))
        }, className = "cz-input")
    }
    row("Label color", "Color used for your owner tag.") {
        colorInput(value = argb(settings.ownerColor), onChange = {
            val color = hex(it)
            onChange(settings.copy(ownerColor = color).withColor(CustomizerPart.TAG, settings.colorOf(CustomizerPart.TAG).copy(color = color)))
        })
    }
    row("Owner icon", "Icon displayed before your name. Other players do not receive this owner icon.") {
        select(value = settings.ownerIcon, onChange = {
            onChange(settings.copy(ownerIcon = it.value, look = (settings.look ?: CustomizerLook()).copy(before = it.value)))
        }, className = "cz-select cz-owner-icon") {
            customizer.symbols.forEach { option(it, it) }
        }
    }
}

private fun CustomizerSettings.apply(palette: OwnerPalette): CustomizerSettings {
    var result = copy(
        ownerLabel = "OWNER",
        ownerColor = palette.badge,
        ownerIcon = palette.icon,
        look = (look ?: CustomizerLook()).copy(before = palette.icon),
    )
    palette.colors.forEach { (part, color) -> result = result.withColor(part, color) }
    val name = result.colorOf(CustomizerPart.NAME)
    return result.copy(color = name.color, colorTo = name.to)
}

private fun badgeEffect(settings: CustomizerSettings): String {
    val badge = settings.colorOf(CustomizerPart.TAG)
    return when {
        badge.effectOf(CustomizerPart.TAG) == CustomizerEffect.SHINE -> "shine"
        badge.effectOf(CustomizerPart.TAG) == CustomizerEffect.WAVE && badge.to != null -> "wave"
        else -> "static"
    }
}

private fun CustomizerSettings.withBadgeEffect(effect: String): CustomizerSettings {
    val current = colorOf(CustomizerPart.TAG)
    val tagged = when (effect) {
        "wave" -> current.copy(to = current.to ?: lighten(ownerColor), effect = CustomizerEffect.WAVE)
        "shine" -> current.copy(to = current.to ?: lighten(ownerColor), effect = CustomizerEffect.SHINE)
        else -> current.copy(to = null, mid = null, effect = CustomizerEffect.STATIC)
    }
    return withColor(CustomizerPart.TAG, tagged)
}

private fun lighten(color: String): String {
    val value = CustomizerEffects.parseHex(color)
    fun channel(shift: Int) = (((value shr shift) and 0xFF) + 255) / 2
    return "#%02X%02X%02X".format(channel(16), channel(8), channel(0))
}
