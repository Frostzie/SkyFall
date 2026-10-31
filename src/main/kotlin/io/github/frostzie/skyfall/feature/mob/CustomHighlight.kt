package io.github.frostzie.skyfall.feature.mob

import com.github.stivais.commodore.Commodore
import com.google.gson.annotations.Expose
import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.core.BoxStyle
import io.github.frostzie.skyfall.core.MobHighlightRule
import io.github.frostzie.skyfall.core.MobStore
import io.github.frostzie.skyfall.core.MobType
import io.github.frostzie.skyfall.util.modMessage
import io.github.notenoughupdates.moulconfig.ChromaColour
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI

object CustomHighlight {
    private val config get() = SkyFall.features.hitbox
    private val mobConfig get() = SkyFall.configManager.mobConfig!!

    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register {
            if (!LocationAPI.isOnSkyBlock || !config.enabled) {
                MobStore.boxes.clear()
                return@register
            }

            MobStore.refresh(buildRules())
        }
    }

    val highlightCommands = Commodore("skyfallHighlight") {

        literal("hypixel").runs { name: String ->
            if (mobConfig.hypixel.putIfAbsent(name.lowercase(), defaultConfig()) == null) {
                modMessage("Added hypixel mob: $name")
            } else {
                mobConfig.hypixel.remove(name.lowercase())
                modMessage("Removed hypixel mob: $name")
            }
            SkyFall.configManager.save()
        }

        literal("vanilla").runs { name: String ->
            if (mobConfig.vanilla.putIfAbsent(name.lowercase(), defaultConfig()) == null) {
                modMessage("Added vanilla mob: $name")
            } else {
                mobConfig.vanilla.remove(name.lowercase())
                modMessage("Removed vanilla mob: $name")
            }
            SkyFall.configManager.save()
        }

        literal("list").runs {
            val hypixelMobs = if (mobConfig.hypixel.keys.isEmpty()) "None" else mobConfig.hypixel.keys.joinToString(", ")
            val vanillaMobs = if (mobConfig.vanilla.keys.isEmpty()) "None" else mobConfig.vanilla.keys.joinToString(", ")

            modMessage("\nHypixel: $hypixelMobs\nVanilla: $vanillaMobs")
        }
    }

    private fun defaultConfig() = IndividualMobConfig(
        enabled = true,
        globalConfig = true,
        fillColor = config.color,
        outlineColor = config.outlineColor,
        style = config.style,
        hideModel = config.hideModel,
        isNPC = config.isNPC
    )

    private fun buildRules(): List<MobHighlightRule> {
        val global = config

        fun rulesFor(
            profiles: Map<String, IndividualMobConfig>,
            type: MobType
        ) = profiles.mapNotNull { (name, profile) ->
            if (!profile.enabled) return@mapNotNull null

            val fillColor =
                if (profile.globalConfig) global.color else profile.fillColor
            val outlineColor =
                if (profile.globalConfig) global.outlineColor else profile.outlineColor
            val style =
                if (profile.globalConfig) global.style else profile.style
            val hideModel =
                if (profile.globalConfig) global.hideModel else profile.hideModel

            MobHighlightRule(
                name,
                type,
                fillColor.getEffectiveColourRGB(),
                outlineColor.getEffectiveColourRGB(),
                style,
                hideModel
            )
        }

        return rulesFor(mobConfig.hypixel, MobType.HYPIXEL) +
                rulesFor(mobConfig.vanilla, MobType.VANILLA)
    }
}


data class MobConfig(
    @Expose val hypixel: MutableMap<String, IndividualMobConfig> = mutableMapOf(),
    @Expose val vanilla: MutableMap<String, IndividualMobConfig> = mutableMapOf()
)

data class IndividualMobConfig(
    @Expose var enabled: Boolean,
    @Expose var globalConfig: Boolean,
    @Expose var fillColor: ChromaColour,
    @Expose var outlineColor: ChromaColour,
    @Expose var style: BoxStyle,
    @Expose var hideModel: Boolean,
    @Expose var isNPC: Boolean
)
