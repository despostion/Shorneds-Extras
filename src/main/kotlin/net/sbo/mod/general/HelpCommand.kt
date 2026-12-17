package net.sbo.mod.general

import net.sbo.mod.SBO.mc
import net.sbo.mod.diana.DianaDropChances
import net.sbo.mod.guis.HubGui
import net.sbo.mod.utils.chat.Chat
import net.sbo.mod.utils.events.Register
import java.util.Locale
import net.sbo.mod.utils.events.annotations.SboModule

@SboModule
object HelpCommand {
    val commands = arrayOf(
        mapOf("cmd" to "se", "desc" to "Open Shorned's Extras"),
        mapOf("cmd" to "se settings", "desc" to "Open Shorned's Extras settings"),
        mapOf("cmd" to "sehelp", "desc" to "Open this command list"),
        mapOf("cmd" to "sboguis", "desc" to "Open the GUIs and move them around (or: /semoveguis)"),
        mapOf("cmd" to "sboclearburrows", "desc" to "Clear all burrow waypoints (or: /secb)"),
        mapOf("cmd" to "sboimporttracker <profilename>", "desc" to "Import skyhanni tracker"), //todo: add sboimporttracker command
        mapOf("cmd" to "sboimporttrackerundo", "desc" to "Undo the tracker import"), // todo: add sboimporttrackerundo command
        mapOf("cmd" to "sbodc <mf> <griffinrarity>", "desc" to "Diana dropchances"),
        mapOf("cmd" to "sbosc", "desc" to "Diana spawnchances"),
        mapOf("cmd" to "sbopartyblacklist", "desc" to "Party commands blacklisting"), // todo: add sbopartyblacklist command
        mapOf("cmd" to "sbobacktrackachievements", "desc" to "Backtrack achievements"),
        mapOf("cmd" to "sboachievements", "desc" to "Opens the achievements GUI"),
        mapOf("cmd" to "sboresetachievements", "desc" to "Resets all achievements (asks first)"),
        mapOf("cmd" to "sboevents", "desc" to "Opens the Diana Events GUI (also /sepde)"),
        mapOf("cmd" to "sboactiveuser", "desc" to "Shows the active user of the mod"), // todo: add sboactiveuser command
        mapOf("cmd" to "sbopf", "desc" to "Opens the PartyFinder GUI"),
        mapOf("cmd" to "sbopv [name]", "desc" to "Shows the stats of a player, or of your party with /sepv party"),
        mapOf("cmd" to "sbopartycommands", "desc" to "Displays all diana partycommands"), // todo: add sbopartycommands command
        mapOf("cmd" to "sboresetmftracker", "desc" to "Resets the Magic Find tracker (asks first)"),
        mapOf("cmd" to "sboresetstatstracker", "desc" to "Resets the stats tracker"),
        mapOf("cmd" to "sbolegacylook <yes|no>", "desc" to "Switch all trackers to the legacy look (yes) or keep the new one (no)"),
        mapOf("cmd" to "sboKey", "desc" to "Set your sbokey"),
        mapOf("cmd" to "sboClearKey", "desc" to "Reset your sbokey"),
        mapOf("cmd" to "secloud", "desc" to "Opens the Cloud Sync window (also to load backups)"),
        mapOf("cmd" to "sboresetdata", "desc" to "Resets settings, trackers or other data on this PC, in the cloud or both"),
        mapOf("cmd" to "secustomizer", "desc" to "Your display name, its colors and your player size"),
        mapOf("cmd" to "sboinforeport", "desc" to "Sends your SBO settings and mods that break SBO features to the SBO team"),
        mapOf("cmd" to "sbotestmedalclip [drop|all]", "desc" to "Test Medal clip saving"),
        mapOf("cmd" to "sbosounds", "desc" to "Opens custom sounds setting Gui"),
        mapOf("cmd" to "sboguide", "desc" to "Opens the Diana guide with your gear, pet rules and tips"),
        mapOf("cmd" to "sboresetcoasession", "desc" to "Resets only the CoA session tracker"),
        mapOf("cmd" to "sboresetcoaevent", "desc" to "Resets only the CoA event tracker"),
        mapOf("cmd" to "sboresetarchfiendsession", "desc" to "Resets the Archfiend Helmet session tracker (asks first)"),
        mapOf("cmd" to "sboresetarchfiendyear", "desc" to "Resets the Archfiend Helmet year tracker (asks first)")
    ).filterNot { it["cmd"] in setOf("sbopartycommands", "sbopv [name]", "sboactiveuser", "sboevents", "sboachievements", "sboresetachievements", "sbobacktrackachievements", "sbosc", "sbodc <mf> <griffinrarity>", "sboimporttrackerundo", "sboimporttracker <profilename>", "sbopf", "sbosounds", "sboguide") }.map { entry ->
        entry + ("cmd" to entry.getValue("cmd").replaceFirst(Regex("^sbo"), "se")) + ("desc" to entry.getValue("desc").replace("SBO", "Shorned's Extras").replace("sbo", "se"))
    }.toTypedArray()

    fun init() {
        Register.command("sehelp") {
            mc.execute {
                HubGui.openCommands()
            }
        }

        dropChances()
        spawnChances()
    }

    /** The griffin rarities /sedc takes. */
    private val RARITIES = listOf("epic", "legendary", "mythic")

    private fun spawnChances() {
        Register.command("sesc", "sespawnchances", argName = "tracking") { args ->
            if (args.isEmpty()) {
                Chat.chat("§6[SBO] §ePlease provide a tracking value. /sesc <tracking>")
                return@command
            }

            val tracking = args[0].toIntOrNull()

            if (tracking == null) {
                Chat.chat("§6[SBO] §ePlease provide valid numbers. /sesc 75")
                return@command
            }

            val defaultChances =  mapOf(
                "Inquisitor" to 0.013,
                "Sphinx" to 0.013,
                "Manticore" to 0.0026,
                "Minos King" to 0.0026
            )

            val postTrackingChances = defaultChances.mapValues { (_, chance) ->
                chance * (1 + tracking / 100.0)
            }

            postTrackingChances.forEach { (mob, chance) ->
                val formattedChance = "§b%.2f%% §7(§b1/%.0f§7)".format(Locale.ROOT, chance * 100, 1 / chance)
                Chat.chat("§6[SBO] §e$mob $formattedChance [TRACKING:$tracking]")
            }
        }
    }

    private fun dropChances() {
        Register.command("sedc", "sedropchances", argName = "mf> <griffinrarity", completions = { if (it.size == 1) RARITIES else emptyList() }) { args ->
            val mf = args.getOrNull(0)?.toIntOrNull()
            val rarity = args.getOrNull(1)?.lowercase()?.trim().orEmpty()
            if (mf == null || rarity !in RARITIES) {
                Chat.chat("§6[SBO] §ePlease provide MF and griffin rarity. /sedc 250 <epic|legendary|mythic>")
                return@command
            }

            val items = when (rarity) {
                "epic" -> listOf("Stick" to "stick", "Relic" to "relic")
                "legendary" -> listOf("Chimera" to "chim", "Stick" to "stick", "Relic" to "relic", "Food" to "food", "Looting 7" to "looting")
                else -> listOf("Chimera" to "chim", "Stick" to "stick", "Relic" to "relic", "Food" to "food", "Looting 7" to "looting", "Wool" to "wool", "Core" to "core", "Stinger" to "stinger")
            }

            val label = DianaDropChances.formatMagicFind(mf)
            listOf(false, true).forEach { lootshare ->
                val chances = DianaDropChances.getChance(mf, rarity, lootshare)
                val lsPrefix = if (lootshare) "§7[§bLS§7] " else ""
                items.forEach { (name, key) ->
                    Chat.chat("§6[SBO] $lsPrefix§e$name ${DianaDropChances.formatChances(chances[key] ?: 0.0, label)}")
                }
            }
        }
    }
}




