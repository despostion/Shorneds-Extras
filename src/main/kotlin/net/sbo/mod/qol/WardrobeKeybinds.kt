package net.sbo.mod.qol

import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.sbo.mod.SBO.mc
import net.sbo.mod.settings.categories.Keybinds
import net.sbo.mod.utils.events.annotations.SboModule

/**
 * Keyboard shortcuts for Hypixel's Armor and Equipment wardrobe menus.
 *
 * This is an SE-native implementation using SE's keybind settings and screen event hooks.
 * Feature behavior was cross-checked against NoFrills; no NoFrills source code is copied here.
 */
@SboModule
object WardrobeKeybinds {
    private val MENU_TITLE = Regex("""\((\d+)/(\d+)\) (?:Armor|Equipment) Sets""")
    private val EQUIP_BUTTONS: List<Item> = listOf(Items.DYE.lime(), Items.DYE.pink(), Items.DYE.gray())
    private const val SLOT_LABEL_PREFIX = "Slot "
    private const val CLICK_COOLDOWN_NANOS = 200_000_000L

    private var lastClickNanos = 0L

    fun init() {
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen !is AbstractContainerScreen<*>) return@register

            ScreenKeyboardEvents.allowKeyPress(screen).register { _, event ->
                !activate(screen, InputConstants.getKey(event))
            }
            ScreenMouseEvents.allowMouseClick(screen).register { _, event ->
                !activate(screen, InputConstants.Type.MOUSE.getOrCreate(event.button()))
            }
        }
    }

    private fun activate(screen: AbstractContainerScreen<*>, pressed: InputConstants.Key): Boolean {
        if (!Keybinds.wardrobeKeybinds || pressed == InputConstants.UNKNOWN) return false

        val pageMatch = MENU_TITLE.matchEntire(screen.title.string.trim()) ?: return false
        val page = pageMatch.groupValues[1].toIntOrNull() ?: return false
        if (page < 1) return false

        val slotNumber = when (Keybinds.wardrobeStyle) {
            Keybinds.WardrobeStyle.SIMPLE -> {
                val code = pressed.value
                if (code in InputConstants.KEY_1..InputConstants.KEY_9) code - InputConstants.KEY_1 + 1 else return false
            }
            Keybinds.WardrobeStyle.HOTBAR -> {
                mc.options.keyHotbarSlots.indexOfFirst { it.getKey() == pressed }.takeIf { it >= 0 }?.plus(1) ?: return false
            }
            Keybinds.WardrobeStyle.CUSTOM -> {
                Keybinds.wardrobeCustomKeys.indexOfFirst { InputConstants.getKey(it) == pressed }
                    .takeIf { it >= 0 }?.plus(1) ?: return false
            }
        }

        val target = slotNumber + (page - 1) * 9
        val targetSlot = screen.menu.slots.firstOrNull { slot -> isWardrobeButton(slot, target) } ?: return true

        val now = System.nanoTime()
        if (now - lastClickNanos < CLICK_COOLDOWN_NANOS) return true
        lastClickNanos = now

        val player = mc.player ?: return true
        mc.gameMode?.handleContainerInput(
            screen.menu.containerId,
            targetSlot.index,
            InputConstants.MOUSE_BUTTON_MIDDLE,
            ContainerInput.CLONE,
            player,
        )
        return true
    }

    private fun isWardrobeButton(slot: Slot, target: Int): Boolean {
        val stack = slot.item
        if (stack.isEmpty || !stack.hoverName.string.startsWith("$SLOT_LABEL_PREFIX$target:")) return false

        val item = stack.item
        if (Keybinds.wardrobeNoUnequip && item == Items.DYE.lime()) return false
        return EQUIP_BUTTONS.any { it == item }
    }
}
