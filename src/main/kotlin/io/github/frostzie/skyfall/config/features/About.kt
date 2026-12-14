package io.github.frostzie.skyfall.config.features

import com.google.gson.annotations.Expose
import io.github.frostzie.skyfall.util.openInBrowser
import io.github.notenoughupdates.moulconfig.annotations.Accordion
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorButton
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorInfoText
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption

class About {

    @ConfigOption(name = "Thanks", desc = "Thank you for downloading the mod! Hope you find this random assortment of features pleasing.") // Not written by ai to clarify on this line specifically lol
    @ConfigEditorInfoText
    val text: String? = null

    @ConfigOption(name = "Modrinth", desc = "")
    @ConfigEditorButton(buttonText = "Open")
    val modrinth: Runnable = Runnable { openInBrowser("https://modrinth.com/mod/skyfall") }

    @ConfigOption(name = "Discord", desc = "")
    @ConfigEditorButton(buttonText = "Open")
    val discord: Runnable = Runnable { openInBrowser("https://discord.gg/qZ885qTvkx") }

    @ConfigOption(name = "GitHub", desc = "")
    @ConfigEditorButton(buttonText = "Open")
    val github: Runnable = Runnable { openInBrowser("https://github.com/Frostzie/SkyFall") }


    @Expose
    @ConfigOption(name = "Credits", desc = "Links to software used and credits.")
    @Accordion
    val credits: Credits = Credits()

    class Credits {
        @ConfigOption(name = "Fabric API", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val fabricAPI: Runnable = Runnable { openInBrowser("https://github.com/FabricMC/fabric-api") }

        @ConfigOption(name = "Fabric Language Kotlin", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val fabricLanguageKotlin: Runnable = Runnable { openInBrowser("https://github.com/FabricMC/fabric-language-kotlin") }

        @ConfigOption(name = "MoulConfig", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val moulConfig: Runnable = Runnable { openInBrowser("https://github.com/NotEnoughUpdates/MoulConfig") }

        @ConfigOption(name = "Commodore", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val commodore: Runnable = Runnable { openInBrowser("https://github.com/Stivais/Commodore") }

        @ConfigOption(name = "Skyblock API", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val skyblockAPI: Runnable = Runnable { openInBrowser("https://github.com/SkyblockAPI/SkyblockAPI") }

        @ConfigOption(name = "Stonecutter", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val stonecutter: Runnable = Runnable { openInBrowser("https://codeberg.org/stonecutter/stonecutter") }

        @ConfigOption(name = "Compose Runtime", desc = "")
        @ConfigEditorButton(buttonText = "Link")
        val composeRuntime: Runnable = Runnable { openInBrowser("https://developer.android.com/jetpack/androidx/releases/compose-runtime") }

        @ConfigOption(name = "Odin", desc = "Full credits on how to make UI.")
        @ConfigEditorButton(buttonText = "Odin")
        val odin: Runnable = Runnable { openInBrowser("https://github.com/odtheking/Odin") }
    }
}