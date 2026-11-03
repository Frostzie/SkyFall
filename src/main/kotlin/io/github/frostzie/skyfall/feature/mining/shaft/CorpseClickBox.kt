package io.github.frostzie.skyfall.feature.mining.shaft

import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.core.BoxStyle
import io.github.frostzie.skyfall.core.BoxTask
import io.github.frostzie.skyfall.core.MobStore
import io.github.frostzie.skyfall.core.MobTicker
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.decoration.ArmorStand

object CorpseClickBox : MobTicker {
    private val config get() = SkyFall.features.mining.shaft

    override val enabled: Boolean
        get() = config.trueCorpseBox

    override fun tick(level: ClientLevel, entities: Iterable<Entity>) {
        for (e in entities) {
            if (e !is ArmorStand || e.isInvisible) continue

            val armorName = e.getItemBySlot(EquipmentSlot.CHEST).hoverName.string
            val type = CorpseType.entries.firstOrNull {
                armorName.contains(it.armorName)
            } ?: continue

            MobStore.addBox(
                BoxTask(e, type.color, type.color, BoxStyle.FILLED)
            )

            MobStore.hide(e.id)
        }
    }

    fun register() = MobStore.registerTicker(this)

    // Matching off the armor that the armorstands actually wear. (didn't even realize it had names though it was just dyed)
    //TODO: add armor opacity lower so the corpse shows but is less when closer prob
    private enum class CorpseType(
        val armorName: String,
        val color: Int
    ) {
        LAPIS("Lapis Armor", 0xFF0000a3.toInt()),
        UMBER("Yog", 0xFF802000.toInt()),
        TUNGSTEN("Mineral", 0xFF8292a3.toInt() )
        // idk if I want to do vang since it is cool lol
    }
}