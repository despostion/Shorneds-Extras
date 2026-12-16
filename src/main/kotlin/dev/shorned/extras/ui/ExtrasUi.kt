package dev.shorned.extras.ui

import net.sbo.weaveui.core.dom.component
import net.sbo.weaveui.core.dsl.*
import net.sbo.weaveui.fabric.WeaveUI

object ExtrasUi {
    private val pages = listOf("Home", "General", "Diana", "Visuals", "HUD", "Utilities", "Trackers", "Badge")
    @JvmStatic fun open() = WeaveUI.open(App, stylesheets = listOf("shorneds_extras:ui/extras.css"))
    private val App = component("ShornedExtras") {
        useBackgroundBlur(false)
        val (selected, setSelected) = useState("Home")
        val (filter, setFilter) = useState("")
        div(className = "shell") {
            header(className = "topbar") {
                img(src = "shorneds_extras:ui/evan-reference.jpg", className = "portrait")
                div(className = "brand") { h1 { +"Shorned's Extras" }; span(className = "eyebrow") { +"A MODULAR MINECRAFT TOOLKIT" } }
                input(className = "search", value = filter, placeholder = "Search features…", onInput = { setFilter(it.value) })
                button(className = "close", onClick = { net.minecraft.client.Minecraft.getInstance().gui.setScreen(null) }) { +"×" }
            }
            div(className = "body") {
                aside(className = "sidebar") {
                    for (category in pages) button(className = if (selected == category) "nav active" else "nav", onClick = { setSelected(category) }) { +category }
                    div(className = "sidefoot") { +"FABRIC 26.2" }
                }
                main(className = "content") {
                    h2 { +selected }; p(className = "hint") { +"Independent extras, organized by category." }
                    scroll(className = "cards") {
                        val cards = when (selected) {
                            "Home" -> listOf("General" to "Everyday quality of life tools", "Diana" to "Burrow finder and guessing", "Visuals" to "Visual helpers and customization", "HUD" to "Move and style on-screen elements", "Utilities" to "Small tools for common tasks", "Trackers" to "Optional counters · off by default", "Badge" to "Personal name and stat display")
                            "Diana" -> listOf("Burrow Finder" to "Highlight detected Diana burrow clues", "Burrow Guessing" to "Best-effort guess from observed clues")
                            "Trackers" -> listOf("Trackers" to "Counters start disabled; choose what you want to track", "Mob counters" to "Count event mobs in this session", "Loot counters" to "Count drops observed in chat")
                            "Badge" -> listOf("My badge" to "Preview your custom label, accent and chosen stat", "Privacy" to "Shared display requires compatible data sharing")
                            else -> listOf(selected to "Feature settings will appear here as modules are added")
                        }
                        for ((name, description) in cards) if (filter.isBlank() || name.contains(filter, true) || description.contains(filter, true)) {
                            article(className = "feature") { div { h2 { +name }; p { +description } }; span(className = "tag") { +if (name == "Trackers") "OFF BY DEFAULT" else "EXTRA" } }
                        }
                    }
                }
            }
            footer(className = "footer") { +"Shorned's Extras · Fabric 26.2" }
        }
    }
}

