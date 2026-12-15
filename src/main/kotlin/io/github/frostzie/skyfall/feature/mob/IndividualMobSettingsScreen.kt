package io.github.frostzie.skyfall.feature.mob

import com.google.gson.annotations.Expose
import io.github.frostzie.skyfall.SkyFall
import io.github.notenoughupdates.moulconfig.Config
import io.github.notenoughupdates.moulconfig.common.text.StructuredText
import io.github.notenoughupdates.moulconfig.gui.GuiContext
import io.github.notenoughupdates.moulconfig.gui.GuiElementComponent
import io.github.notenoughupdates.moulconfig.gui.MoulConfigEditor
import io.github.notenoughupdates.moulconfig.platform.MoulConfigScreenComponent
import io.github.notenoughupdates.moulconfig.annotations.Category
import io.github.notenoughupdates.moulconfig.processor.ConfigProcessorDriver
import io.github.notenoughupdates.moulconfig.processor.MoulConfigProcessor
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

internal class IndividualMobSettingsScreen(
    private val parent: Screen,
    mobName: String,
    config: IndividualMobConfig
) : MoulConfigScreenComponent(
    Component.literal(mobName),
    GuiContext(GuiElementComponent(createEditor(config))),
    parent
) {
    override fun onClose() {
        super.onClose()
        if (Minecraft.getInstance().gui.screen() == null) {
            Minecraft.getInstance().gui.setScreen(parent)
        }
    }

    override fun isPauseScreen(): Boolean = false
}

private class IndividualMobSettingsConfig(
    @Expose
    @Category(name = "Mob settings", desc = "Configure highlighting for this mob.")
    val settings: IndividualMobConfig
) : Config() {
    override fun getTitle(): StructuredText = StructuredText.of("SkyFall mob settings")

    override fun saveNow() {
        SkyFall.configManager.save()
    }
}

private fun createEditor(config: IndividualMobConfig): MoulConfigEditor<IndividualMobSettingsConfig> {
    val root = IndividualMobSettingsConfig(config)
    val processor = MoulConfigProcessor.withDefaults(root)
    ConfigProcessorDriver(processor).apply {
        warnForPrivateFields = false
    }.processConfig(root)
    return MoulConfigEditor(processor)
}
