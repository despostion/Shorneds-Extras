package net.sbo.mod.dungeons

import net.sbo.mod.settings.categories.Dungeons
import net.sbo.mod.utils.events.Register
import net.sbo.mod.utils.events.annotations.SboModule
import net.sbo.mod.utils.overlay.Overlay
import net.sbo.mod.utils.overlay.OverlayTextLine

/** A passive, client-side dungeon timer inspired by split HUDs in Skyblocker and other SkyBlock mods. */
@SboModule
object DungeonRunSplits {
    private val startMessage = Regex("""\[NPC] Mort: (?:Here, I found this map when I first entered the dungeon\.|Right-click the Orb for spells, and Left-click \(or Drop\) to use your Ultimate!)""")
    private val bloodOpen = Regex("""(?:The BLOOD DOOR has been opened!|\[BOSS] The Watcher: (?:Congratulations, you made it through the Entrance\.|Ah, you've finally arrived\.|Ah, we meet again\.\.\.|So you made it this far\.\.\. interesting\.|You've managed to scratch and claw your way here, eh\?|I'm starting to get tired of seeing you around here\.|Oh\.\. hello\?|Things feel a little more roomy now, eh\?))""")
    private val bloodClear = Regex("""\[BOSS] The Watcher: You have proven yourself\. You may pass\.""")
    private val bossEntry = Regex("""\[BOSS] (?:Bonzo: Gratz for making it this far, but I'm basically unbeatable\.|Scarf: This is where the journey ends for you, Adventurers\.|The Professor: I was burdened with terrible news recently\.\.\.|Thorn: Welcome Adventurers! I am Thorn, the Spirit! And host of the Vegan Trials!|Livid: Welcome, you've arrived right on time\. I am Livid, the Master of Shadows\.|Sadan: So you made it all the way here\.\.\. Now you wish to defy me\? Sadan\?!|Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!)""")
    private val runEnd = Regex("""☠ Defeated .+ in 0?[\dhms ]+?(?: \(NEW RECORD!\))?""")

    private var startedAt: Long? = null
    private var finishedAt: Long? = null
    private val splits = mutableListOf<Pair<String, Long>>()
    private val title = OverlayTextLine("§6§lDungeon Splits")
    private val elapsed = OverlayTextLine("")
    private var overlay = Overlay(
        "dungeonRunSplits",
        12f,
        120f,
        exampleView = listOf(title, OverlayTextLine("§eRun: §f00:00"), OverlayTextLine("§7Blood Door: §f00:00"), OverlayTextLine("§7Blood Clear: §f00:00"), OverlayTextLine("§7Boss Entry: §f00:00"))
    )

    fun init() {
        overlay.init()
        overlay.setLabel("Dungeon Run Splits", "DS")
        overlay.setCondition { Dungeons.runSplits && (startedAt != null || splits.isNotEmpty()) }
        Register.onChatMessage(startMessage, noFormatting = true) { _, _ -> startRun() }
        Register.onChatMessage(bloodOpen, noFormatting = true) { _, _ -> recordSplit("Blood Door") }
        Register.onChatMessage(bloodClear, noFormatting = true) { _, _ -> recordSplit("Blood Clear") }
        Register.onChatMessage(bossEntry, noFormatting = true) { _, _ -> recordSplit("Boss Entry") }
        Register.onChatMessage(runEnd, noFormatting = true) { _, _ -> finishRun() }
        Register.onTick(20) {
            if (!Dungeons.runSplits) return@onTick
            refreshOverlay()
        }
    }

    private fun startRun() {
        startedAt = System.currentTimeMillis()
        finishedAt = null
        splits.clear()
        refreshOverlay()
    }

    private fun recordSplit(label: String) {
        val start = startedAt ?: return
        if (finishedAt != null || splits.any { it.first == label }) return
        splits += label to (System.currentTimeMillis() - start).coerceAtLeast(0L)
        refreshOverlay()
    }

    private fun finishRun() {
        val start = startedAt ?: return
        if (finishedAt != null) return
        val end = System.currentTimeMillis()
        splits += "Run Complete" to (end - start).coerceAtLeast(0L)
        finishedAt = end
        refreshOverlay()
    }

    private fun refreshOverlay() {
        val start = startedAt ?: return
        val now = finishedAt ?: System.currentTimeMillis()
        val lines = mutableListOf(title, OverlayTextLine("§eRun: §f${format(now - start)}"))
        splits.forEach { (label, time) -> lines += OverlayTextLine("§7$label: §f${format(time)}") }
        overlay.setLines(lines)
    }

    private fun format(milliseconds: Long): String {
        val seconds = milliseconds / 1000
        val minutes = seconds / 60
        return "%02d:%02d".format(minutes, seconds % 60)
    }
}
