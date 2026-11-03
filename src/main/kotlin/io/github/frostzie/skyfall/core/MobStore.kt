package io.github.frostzie.skyfall.core

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity

interface MobTicker {
    val enabled: Boolean get() = true

    fun onLevelChanged() {}

    fun tick(level: ClientLevel, entities: Iterable<Entity>)
}

object MobStore {
    private val tickers = LinkedHashSet<MobTicker>()
    private val boxList = ArrayList<BoxTask>()

    private var lastLevel: ClientLevel? = null
    private var ticking = false

    private val hiddenIds = HashSet<Int>()
    fun isHidden(id: Int): Boolean = hiddenIds.contains(id)

    val boxes: List<BoxTask> get() = boxList

    fun registerTicker(ticker: MobTicker) {
        tickers.add(ticker)
        if (ticking) return
        ticking = true

        ClientTickEvents.END_CLIENT_TICK.register { client -> tick(client) }
    }

    fun addBox(box: BoxTask) {
        boxList.add(box)
    }

    fun hide(entityId: Int) {
        hiddenIds.add(entityId)
    }

    private fun tick(client: Minecraft) {
        val level = client.level

        if (level !== lastLevel) {
            lastLevel = level

            for (ticker in tickers) ticker.onLevelChanged()
        }

        boxList.clear()
        hiddenIds.clear()

        if (level == null || tickers.none { it.enabled }) return

        val entities = level.entitiesForRendering()
        for (ticker in tickers) {
            if (ticker.enabled) ticker.tick(level, entities)
        }
    }
}

data class BoxTask(
    val entity: Entity,
    val fillColor: Int,
    val outlineColor: Int,
    val style: BoxStyle
)

enum class BoxStyle {
    FILLED,
    OUTLINE,
    FILLED_OUTLINE
}