package net.sbo.mod.settings.categories

import net.sbo.mod.config.Category
import net.sbo.mod.config.Option

object Keybinds : Category("Keybinds") {
    override val description = "Every SE key. Click a key and press the new one (or a mouse button), Escape unbinds it."
    override val section = "SE"
    override val sharedByDefault = false

    enum class WardrobeStyle(override val label: String, override val description: String) : Option {
        SIMPLE("Simple", "Use the number keys 1–9."),
        HOTBAR("Hotbar", "Use the hotbar slot keys configured in Minecraft controls."),
        CUSTOM("Custom", "Use the nine custom keybinds below."),
    }

    init {
        sub {
            this.title = "Diana"
        }
    }

    var guessWarpKey by keybind {
        this.name = literal("Guess Warp")
        this.description = literal("Warps to the closest warp to your guess or burrow, see the Warps category for which warps.")
    }

    var rareMobWarpKey by keybind {
        this.name = literal("Rare Mob Warp")
        this.description = literal("Warps to the closest warp to the last shared rare mob.")
    }

    var generalWarpKey by keybind {
        this.name = literal("General Warp")
        this.description = literal("Warps to the rare mob if there is one, otherwise to the guess.")
    }

    var sendCoordsKey by keybind {
        this.name = literal("Send Coordinates")
        this.description = literal("Sends your coordinates in the current chat.")
    }

    var sphinxSolverKey by keybind {
        this.name = literal("Sphinx Answer ⚠")
        this.description = literal("Clicks the correct sphinx answer. §c⚠ USE AT YOUR OWN RISK ⚠")
        this.warning = "The key clicks the sphinx answer for you. Hypixel could see that as a macro."
    }

    var clearRareMobWorldWaypointsKey by keybind {
        this.name = literal("Clear Waypoints")
        this.description = literal("Removes every rare mob and world waypoint.")
    }

    init {
        sub {
            this.title = "Loadouts"
        }
    }

    var loadoutKeybinds by boolean(true) {
        this.name = literal("Loadout Keybinds")
        this.since = "0.1.7"
        this.description = literal("In the /loadouts menu, the keys below equip the loadouts on the current page and change the page. Locked and not yet customized loadouts are skipped. Only work in that menu, so they can share keys with the hotbar.")
    }

    var loadoutNextPageKey by keybind("key.keyboard.right") {
        this.name = literal("Next Page")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadoutPreviousPageKey by keybind("key.keyboard.left") {
        this.name = literal("Previous Page")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout1 by keybind("key.keyboard.1") {
        this.name = literal("Loadout 1")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout2 by keybind("key.keyboard.2") {
        this.name = literal("Loadout 2")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout3 by keybind("key.keyboard.3") {
        this.name = literal("Loadout 3")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout4 by keybind("key.keyboard.4") {
        this.name = literal("Loadout 4")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout5 by keybind("key.keyboard.5") {
        this.name = literal("Loadout 5")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout6 by keybind("key.keyboard.6") {
        this.name = literal("Loadout 6")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout7 by keybind("key.keyboard.7") {
        this.name = literal("Loadout 7")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout8 by keybind("key.keyboard.8") {
        this.name = literal("Loadout 8")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout9 by keybind("key.keyboard.9") {
        this.name = literal("Loadout 9")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout10 by keybind("key.keyboard.0") {
        this.name = literal("Loadout 10")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout11 by keybind("key.keyboard.minus") {
        this.name = literal("Loadout 11")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    var loadout12 by keybind("key.keyboard.equal") {
        this.name = literal("Loadout 12")
        depends(::loadoutKeybinds)
        this.menuOnly = true
    }

    /** The loadout keys of a page, top left to bottom right. */
    val loadoutKeys: List<String>
        get() = listOf(loadout1, loadout2, loadout3, loadout4, loadout5, loadout6, loadout7, loadout8, loadout9, loadout10, loadout11, loadout12)

    init {
        sub {
            this.title = "Wardrobe"
        }
    }

    var wardrobeKeybinds by boolean(true) {
        this.name = literal("Wardrobe Keybinds")
        this.since = "0.1.7"
        this.description = literal("Equip armor and equipment sets with keys while viewing either wardrobe menu.")
    }

    var wardrobeStyle by option(WardrobeStyle.SIMPLE) {
        this.name = literal("Keybind Style")
        this.description = literal("Choose how wardrobe slots are activated.")
        depends(::wardrobeKeybinds)
    }

    var wardrobeNoUnequip by boolean(false) {
        this.name = literal("Prevent Unequip")
        this.description = literal("Do not activate the wardrobe's unequip button with a keybind.")
        depends(::wardrobeKeybinds)
    }

    var wardrobeCustom1 by keybind("key.keyboard.1") {
        this.name = literal("Custom Slot 1")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom2 by keybind("key.keyboard.2") {
        this.name = literal("Custom Slot 2")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom3 by keybind("key.keyboard.3") {
        this.name = literal("Custom Slot 3")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom4 by keybind("key.keyboard.4") {
        this.name = literal("Custom Slot 4")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom5 by keybind("key.keyboard.5") {
        this.name = literal("Custom Slot 5")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom6 by keybind("key.keyboard.6") {
        this.name = literal("Custom Slot 6")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom7 by keybind("key.keyboard.7") {
        this.name = literal("Custom Slot 7")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom8 by keybind("key.keyboard.8") {
        this.name = literal("Custom Slot 8")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    var wardrobeCustom9 by keybind("key.keyboard.9") {
        this.name = literal("Custom Slot 9")
        depends(::wardrobeKeybinds)
        this.menuOnly = true
    }

    val wardrobeCustomKeys: List<String>
        get() = listOf(wardrobeCustom1, wardrobeCustom2, wardrobeCustom3, wardrobeCustom4, wardrobeCustom5, wardrobeCustom6, wardrobeCustom7, wardrobeCustom8, wardrobeCustom9)
}
