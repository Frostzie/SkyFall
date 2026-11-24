package io.github.frostzie.skyfall.config.features.mining

import com.google.gson.annotations.Expose
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class Mining {

    @Expose
    @ConfigOption(name = "Shaft", desc = "")
    @Accordion
    val shaft: Shaft = Shaft()

}

class Shaft {

    @Expose
    @ConfigOption(name = "Shaft Info", desc = "Shows in chat the shaft info like corpses and if it has crystal.")
    @ConfigEditorBoolean
    var partyAnnouncer: Boolean = false

    @Expose
    @ConfigOption(name = "Send to Party", desc = "Sends this info to party chat as well and adds warp option for others.\nRequires additional mod with chat commands to support !warp.§r(Odin, SkyHanni, etc.)")
    @ConfigEditorBoolean
    var clickableMessage: Boolean = false

    @Expose
    @ConfigOption(name = "Corpse Hitbox", desc = "Only renders the true corpse box that is clickable.")
    @ConfigEditorBoolean
    var trueCorpseBox: Boolean = false

    @Expose
    @ConfigOption(name = "Shaft Spawn Box", desc = "Highlights the area that you need to hit to open the join shaft menu.")
    @ConfigEditorBoolean
    var shaftSpawnClickBox: Boolean = false


}