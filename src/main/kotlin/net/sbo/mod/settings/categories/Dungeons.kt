package net.sbo.mod.settings.categories

import net.sbo.mod.config.Category

object Dungeons : Category("Dungeons") {
    override val section = "Dungeons"
    override val description = "Dungeon run timing and split overlays."
    override val sharedByDefault = false

    var runSplits by boolean(false) {
        this.name = literal("Dungeon Run Splits")
        this.since = "0.1.1"
        this.description = literal("Shows a movable timer with blood door, blood clear, boss entry, and run completion splits. Starts when Mort announces the dungeon map. Off by default.")
    }
}
