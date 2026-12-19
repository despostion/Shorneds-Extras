package net.sbo.mod.settings.categories

import net.sbo.mod.config.Category

object Mining : Category("Mining") {
    override val section = "Mining"
    override val description = "Mining quality-of-life tools, progress displays and session tracking."
    override val sharedByDefault = false

    var powderTracker by boolean(false) {
        this.name = literal("Powder Tracker")
        this.since = "0.9.0"
        this.description = literal("Tracks Mithril and Gemstone Powder gains confirmed in chat and displays session totals. Only observed powder messages are counted.")
    }

    var commissionHud by boolean(false) {
        this.name = literal("Commission HUD")
        this.since = "0.9.0"
        this.description = literal("Shows your active Mining commissions and progress when supported commission data is available.")
    }
}
