package io.github.frostzie.skyfall.feature.mining.shaft

import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.core.BoxStyle
import io.github.frostzie.skyfall.core.BoxTask
import io.github.frostzie.skyfall.core.MobStore
import io.github.frostzie.skyfall.core.MobTicker
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ArmorStand

// "Frostzie's Mineshaft Portal"
// "Exit the Glacite Mineshaft"

object ShaftClickBox : MobTicker {
    private val config get() = SkyFall.features.mining.shaft
    private const val FILL = 0x5F53D95A
    private const val OUTLINE = 0x7F16D911

    override val enabled: Boolean
        get() = config.shaftSpawnClickBox

    override fun tick(level: ClientLevel, entities: Iterable<Entity>) {
        for (e in entities) {
            if (e !is ArmorStand || !e.isInvisible) continue
            if (!e.name.string.contains("'s Mineshaft Portal") && e.name.string != "Exit the Glacite Mineshaft") continue

            MobStore.addBox(
                BoxTask(
                    e,
                    FILL,
                    OUTLINE,
                    BoxStyle.FILLED_OUTLINE
                )
            )
        }
    }

    fun register() = MobStore.registerTicker(this)
}

