package net.sbo.mod.settings

import net.sbo.mod.SBO
import net.sbo.mod.SBO.mc
import net.sbo.mod.config.ConfigEntry
import net.sbo.mod.config.ModVersion
import net.sbo.mod.config.WhatsNew
import net.sbo.mod.config.isOn
import net.sbo.mod.config.newSettings
import net.sbo.mod.config.stripFormatting
import net.sbo.mod.config.switchTo
import net.sbo.mod.config.switchable
import net.sbo.mod.guis.HubGui
import net.sbo.mod.settings.categories.General
import net.sbo.mod.utils.chat.Chat
import net.sbo.mod.utils.data.DataManager
import net.sbo.mod.utils.events.annotations.SboModule

// The settings new to a player after updating, for What's New in the settings and the "Disable All New Settings" switch.
@SboModule
object SettingsChanges {
    private val current: ModVersion? by lazy { ModVersion.parse(SBO.version) }

    // Settings and notes from the current minor release series; null when there is nothing to show.
    private var after: ModVersion? = null

    /** After the config and SboData are loaded, before the features read their settings. */
    fun init() {
        val current = current ?: return
        val data = DataManager.sboData
        val firstRelease = ModVersion.parse("0.1.0") ?: current.lineStart
        if (data.settingsVersion != SBO.version) {
            val last = ModVersion.parse(data.settingsVersion)
            if (last == null && !Settings.existed) {
                // A new install has no earlier changes to show.
                data.settingsPreviousVersion = SBO.version
            } else {
                data.settingsPreviousVersion = data.settingsVersion
                // Only settings added after the previous version are affected by the master toggle.
                if (General.disableNewSettings) turnOffNew(last ?: firstRelease, current)
            }
            data.settingsVersion = SBO.version
            data.save()
        }
        val previous = ModVersion.parse(data.settingsPreviousVersion)
        // Keep the whole 0.x release series visible after any update within it, not just changes
        // newer than the user's previous patch version. A new minor series starts a fresh list.
        after = if (previous == current) null else current.releaseSeriesStart
    }

    private fun turnOffNew(after: ModVersion, upTo: ModVersion) {
        val turnedOff = newSettings(Settings, after, upTo)
            .asSequence()
            .map { it.element as ConfigEntry<*> }
            .filter { switchable(it) && isOn(it) && it.value == it.default }
            .toList()
        if (turnedOff.isEmpty()) return
        turnedOff.forEach { switchTo(it, false) }
        Settings.save()
        SBO.logger.info("Turned off {} new settings: {}", turnedOff.size, turnedOff.joinToString { it.id })
    }

    private fun hits() = after?.let { after -> current?.let { newSettings(Settings, after, it) } }.orEmpty()

    /**
     * Changes without a new setting, shown in the What's New card of the hub above the new settings. Each is the
     * version it came in, a short name and a description shown under the name. Listed like the settings by their version.
     */
    private val NOTES = listOf(
        Triple("0.1.1", "Dungeon Run Splits", "Added a movable dungeon timer with Blood Door, Blood Clear, Boss Entry, and run completion splits. It starts when Mort announces the map and is off by default."),
        Triple("0.1.2", "GitHub Update Checker", "Shorned's Extras now checks GitHub for the latest stable release with a build for your Minecraft version and announces compatible updates in-game."),
        Triple("0.1.2", "SE Branding", "Updated in-game messages and command identity to Shorned's Extras, using the SE prefix."),
        Triple("0.1.3", "GitHub Releases", "Added automated release publishing with built Fabric jars for supported Minecraft versions."),
        Triple("0.1.4", "Independent SE Identity", "Migrated the mod's Fabric ID, resources, and data/config handling to Shorned's Extras. Customizer and cloud-sync services now use the SE backend."),
        Triple("0.1.7", "Loadout Keybinds", "Equip configured loadouts and change pages directly from the Loadouts menu using configurable keyboard or mouse bindings. Locked and unconfigured loadouts are skipped."),
        Triple("0.1.7", "Wardrobe Keybinds", "Equip armor and equipment wardrobe sets with configurable keybind styles. Includes an option to prevent accidentally activating the unequip button.")
    )

    /** The [NOTES] from the current minor release series, newest first. Empty on a new install. */
    fun releaseNotes(): List<Pair<String, String>> {
        val after = after ?: return emptyList()
        val upTo = current ?: return emptyList()
        return NOTES.asSequence().mapNotNull { (version, name, description) ->
            ModVersion.parse(version)?.takeIf { it > after && it <= upTo }?.let { it to (name to description) }
        }.sortedByDescending { it.first }.map { it.second }.toList()
    }

    /** The settings added during the current minor release series, newest first. */
    fun newSettings(): List<Pair<String, String>> = hits().mapNotNull { hit ->
        (hit.element as? ConfigEntry<*>)?.let { it.name.stripFormatting() to it.description.stripFormatting() }
    }

    /** null while there is nothing new. [force] opens the settings on it even after it was seen once. */
    fun whatsNew(force: Boolean = false): WhatsNew? {
        val hits = hits()
        if (hits.isEmpty() && releaseNotes().isEmpty()) return null
        val data = DataManager.sboData
        val series = current?.releaseSeriesLabel ?: SBO.version
        return WhatsNew(
            title = "What's New in ${SBO.version}",
            text = "The features and settings added during the ${series} release series. Each setting says what it does and can be switched right here. " +
                "Enable all and Disable all switch every new feature at once. Click where a setting is (under its name) to see it in its category.",
            hits = hits,
            openFirst = force || data.whatsNewOpenedVersion != SBO.version,
            seen = data.whatsNewOpenedVersion == SBO.version,
            extra = General.entries.firstOrNull { it.id == "disableNewSettings" },
            onOpened = {
                if (data.whatsNewOpenedVersion != SBO.version) {
                    data.whatsNewOpenedVersion = SBO.version
                    data.save()
                }
            },
        )
    }

    /** Once per version, after joining SkyBlock: a chat message that opens What's New. */
    fun announce() {
        val data = DataManager.sboData
        if (data.whatsNewChatVersion == SBO.version) return
        data.whatsNewChatVersion = SBO.version
        data.save()
        val count = hits().size + releaseNotes().size
        // Not needed once the settings were opened, they showed What's New already
        if (count == 0 || data.whatsNewOpenedVersion == SBO.version) return
        val entries = if (count == 1) "1 What's New entry" else "$count What's New entries"
        Chat.clickableChat(
            "§6[SE] §e$entries in §a${SBO.version}§e, see what's been added in this release series. §b[Click]",
            "§eOpen What's New in the SE settings"
        ) { mc.schedule { HubGui.openSettings(whatsNew = true) } }
    }
}
