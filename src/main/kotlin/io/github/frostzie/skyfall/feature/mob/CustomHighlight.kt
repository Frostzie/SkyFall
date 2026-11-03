package io.github.frostzie.skyfall.feature.mob

import com.github.stivais.commodore.Commodore
import com.google.gson.annotations.Expose
import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.core.BoxStyle
import io.github.frostzie.skyfall.core.BoxTask
import io.github.frostzie.skyfall.core.MobStore
import io.github.frostzie.skyfall.core.MobTicker
import io.github.frostzie.skyfall.util.modMessage
import io.github.frostzie.skyfall.util.skyblock.MobUtils
import io.github.notenoughupdates.moulconfig.ChromaColour
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI

object CustomHighlight : MobTicker {
    private val config get() = SkyFall.features.hitbox
    private val mobConfig get() = SkyFall.configManager.mobConfig!!

    private val resolveCache = HashMap<Int, MobUtils.MobMatch>()

    override val enabled: Boolean
        get() = LocationAPI.isOnSkyBlock && config.enabled

    override fun onLevelChanged() {
        resolveCache.clear()
    }

    override fun tick(level: ClientLevel, entities: Iterable<Entity>) {
        val rules = buildRules()
        if (rules.isEmpty()) return

        for (e in entities) {
            val name = e.name.string
            if (name.isBlank()) continue

            val type = if (e is ArmorStand) MobType.HYPIXEL else MobType.VANILLA

            val rule = rules.firstOrNull {
                it.type == type && name.contains(it.name, ignoreCase = true)
            } ?: continue

            if (type == MobType.VANILLA && (e is Player || e.isInvisible)) continue

            val target = if (e is ArmorStand) {
                resolve(e, level) ?: continue
            } else null

            val highlightedEntitty = target?.entity ?: e

            MobStore.addBox(
                BoxTask(
                    highlightedEntitty,
                    rule.fillColor,
                    rule.outlineColor,
                    rule.style
                )
            )

            if (rule.hideModel) {
                MobStore.hide(highlightedEntitty.id)
                target?.extras?.forEach { MobStore.hide(it.id) }
            }
        }
    }

    private fun resolve(tag: ArmorStand, level: ClientLevel): MobUtils.MobMatch? {
        val cached = resolveCache[tag.id]
        if (cached != null && !cached.nameTag.isRemoved && !cached.entity.isRemoved && cached.entity.isAlive) {
            return cached
        }

        val match = MobUtils.resolve(tag, level)
        if (match == null) resolveCache.remove(tag.id) else resolveCache[tag.id] = match
        return match
    }

    fun register() = MobStore.registerTicker(this)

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

data class MobHighlightRule(
    val name: String,
    val type: MobType,
    val fillColor: Int,
    val outlineColor: Int,
    val style: BoxStyle,
    val hideModel: Boolean
)

enum class MobType {
    HYPIXEL,
    VANILLA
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
