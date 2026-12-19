package net.sbo.mod.overlays

import net.sbo.mod.settings.categories.Mining
import net.sbo.mod.utils.data.DataManager
import net.sbo.mod.utils.events.Register
import net.sbo.mod.utils.events.annotations.SboModule
import net.sbo.mod.utils.overlay.Overlay
import net.sbo.mod.utils.overlay.OverlayTextLine
import net.sbo.mod.utils.math.NumberUtil

/**
 * Displays server-confirmed Mithril and Gemstone Powder gains for the current client session.
 * Lifetime totals are retained in MiningPowderData for later analytics.
 */
@SboModule
object MiningPowderTracker {
    val overlay = Overlay(
        "miningPowderTracker",
        10.0f,
        10.0f,
        exampleView = listOf(
            OverlayTextLine("§e§lMining Powder"),
            OverlayTextLine("§aMithril: §b12,345"),
            OverlayTextLine("§dGemstone: §b67,890")
        )
    )

    fun init() {
        overlay.init()
        // A session starts with each client launch; lifetime totals remain intact.
        DataManager.miningPowderData.mithrilSession = 0L
        DataManager.miningPowderData.gemstoneSession = 0L
        DataManager.save(DataManager::miningPowderData)
        overlay.setCondition { Mining.powderTracker }
        Register.onChatMessage(
            Regex("""(?:You (?:received|gained)|\+)\s*([\d,]+)\s+(Mithril|Gemstone) Powder!?"""),
            noFormatting = true
        ) { _, match ->
            val amount = match.groupValues[1].replace(",", "").toLongOrNull() ?: return@onChatMessage
            if (amount <= 0L) return@onChatMessage
            val data = DataManager.miningPowderData
            when (match.groupValues[2]) {
                "Mithril" -> {
                    data.mithrilTotal += amount
                    data.mithrilSession += amount
                }
                "Gemstone" -> {
                    data.gemstoneTotal += amount
                    data.gemstoneSession += amount
                }
            }
            DataManager.save(DataManager::miningPowderData)
            update()
        }
        update()
    }

    private fun update() {
        val data = DataManager.miningPowderData
        overlay.setLines(
            listOf(
                OverlayTextLine("§e§lMining Powder"),
                OverlayTextLine("§aMithril: §b${NumberUtil.formatNumber(data.mithrilSession, withCommas = true)}"),
                OverlayTextLine("§dGemstone: §b${NumberUtil.formatNumber(data.gemstoneSession, withCommas = true)}")
            )
        )
    }
}
