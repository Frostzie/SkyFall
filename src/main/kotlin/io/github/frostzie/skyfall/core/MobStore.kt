package io.github.frostzie.skyfall.core

import io.github.frostzie.skyfall.util.skyblock.MobUtils
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ArmorStand

object MobStore {
    private val mc = Minecraft.getInstance()

    val boxes = ArrayList<BoxTask>()
    private val hiddenIds = HashSet<Int>()

    fun isHidden(id: Int): Boolean = hiddenIds.contains(id)

    fun refresh(rules: Collection<MobHighlightRule>) {
        boxes.clear()
        hiddenIds.clear()

        if (rules.isEmpty()) return
        val level = mc.level ?: return
        val player = mc.player ?: return

        for (e in level.entitiesForRendering()) {
            val name = e.name.string
            if (name.isBlank()) continue

            val type = if (e is ArmorStand) MobType.HYPIXEL else MobType.VANILLA

            val rule = rules.firstOrNull {
                it.type == type && name.contains(it.name, ignoreCase = true)
            } ?: continue

            if (type == MobType.VANILLA && (e === player || e.isInvisible)) continue

            val target = if (e is ArmorStand) {
                MobUtils.resolve(e, level) ?: continue
            } else {
                null
            }
            val highlightedEntity = target?.entity ?: e

            boxes.add(
                BoxTask(
                    highlightedEntity,
                    rule.fillColor,
                    rule.outlineColor,
                    rule.style,
                )
            )

            if (rule.hideModel) {
                hiddenIds.add(highlightedEntity.id)
                target?.extras?.forEach { hiddenIds.add(it.id) }
            }
        }
    }
}

data class BoxTask(
    val entity: Entity,
    val fillColor: Int,
    val outlineColor: Int,
    val style: BoxStyle
)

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

enum class BoxStyle {
    FILLED,
    OUTLINE,
    FILLED_OUTLINE
}