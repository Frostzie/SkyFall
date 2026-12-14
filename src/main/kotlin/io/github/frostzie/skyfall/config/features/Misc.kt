package io.github.frostzie.skyfall.config.features

import com.google.gson.annotations.Expose
import io.github.notenoughupdates.moulconfig.ChromaColour
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorColour
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorDraggableList
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorKeybind
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class Misc {

    @Expose
    @ConfigOption(name = "Dead Rendering", desc = "Disables dead mob animation from being rendered.")
    @ConfigEditorBoolean
    var deadRendering: Boolean = false

    @Expose
    @ConfigOption(name = "Abiphone", desc = "")
    @Accordion
    val abiphone: Abiphone = Abiphone()

    @Expose
    @ConfigOption(name = "Pause Menu", desc = "")
    @Accordion
    val pauseMenu: PauseMenu = PauseMenu()
}

class Abiphone {

    @Expose
    @ConfigOption(name = "Enable", desc = "Enables highlighting for selected favorite contact")
    @ConfigEditorBoolean
    var favEnable: Boolean = false

    @Expose
    @ConfigOption(name = "Favorite Color", desc = "Color of favorite contact highlight.")
    @ConfigEditorColour
    var favColor: ChromaColour = ChromaColour.fromRGB(198, 159, 38, 0, 200)

    @Expose
    @ConfigOption(name = "Favorite Key", desc = "Key pressed to favorite a contact.\nMouse buttons do not work!")
    @ConfigEditorKeybind(defaultKey = 0)
    var favKey: Int = 0

    @Expose
    @ConfigOption(name = "Favorite Button", desc = "Adds a toggle button in the menu (top right) to toggle hiding non favorites and making them non clickable.")
    @ConfigEditorBoolean
    var toggleButton: Boolean = false

    @Expose
    @ConfigEditorBoolean
    var favOnlyToggle: Boolean = false

    @Expose
    @ConfigEditorDraggableList
    var favoriteContacts: MutableSet<String> = mutableSetOf()
}

class PauseMenu {

    @Expose
    @ConfigOption(name = "Server Link Button", desc = "Hides server link button in the pause menu.")
    @ConfigEditorBoolean
    var hideServerLinkButton: Boolean = false
}