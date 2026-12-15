package io.github.frostzie.skyfall.config.features

import com.google.gson.annotations.Expose
import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.core.BoxStyle
import io.github.frostzie.skyfall.feature.mob.CustomHighlightScreen
import io.github.notenoughupdates.moulconfig.ChromaColour
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorButton
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorColour
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorDropdown
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class MobHighlight {

    @Expose
    @ConfigOption(
        name = "Enable",
        desc = "Main toggle to enable custom mob highlighting.\nManage mobs with /skyfallHighlight.\n§cDoes not highlight behind objects/blocks!"
    )
    @ConfigEditorBoolean
    var enabled: Boolean = false

    @ConfigOption(name = "Open Menu", desc = "Opens Mob Highlight menu.")
    @ConfigEditorButton(buttonText = "Click")
    val open: Runnable = Runnable { SkyFall.screenToOpen = CustomHighlightScreen }

    @Expose
    @ConfigOption(name = "Fill Color", desc = "Color to highlight the mobs.")
    @ConfigEditorColour
    var fillColor: ChromaColour = ChromaColour.fromRGB(132, 222, 2, 0, 255)

    @Expose
    @ConfigOption(name = "Outline Color", desc = "Color of the outline of the highlighted box.")
    @ConfigEditorColour
    var outlineColor: ChromaColour = ChromaColour.fromRGB(78, 168, 9, 0, 255)

    @Expose
    @ConfigOption(name = "Style", desc = "The style the mob should be highlighted.")
    @ConfigEditorDropdown
    var style: BoxStyle = BoxStyle.FILLED_OUTLINE

    @Expose
    @ConfigOption(name = "Disable Model", desc = "Disables highlighted mobs model from being rendered. (Makes the hitbox be the only highlighted thing.)")
    @ConfigEditorBoolean
    var hideModel: Boolean = false

    @Expose
    @ConfigEditorBoolean
    var isNPC: Boolean = false
}