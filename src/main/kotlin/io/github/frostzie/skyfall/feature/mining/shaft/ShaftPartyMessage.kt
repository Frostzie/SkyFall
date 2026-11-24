package io.github.frostzie.skyfall.feature.mining.shaft

import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.util.LoggerProvider
import io.github.frostzie.skyfall.util.clickableWord
import io.github.frostzie.skyfall.util.getChatSeparator
import io.github.frostzie.skyfall.util.modMessage
import io.github.frostzie.skyfall.util.sendCommand
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.chat.ChatReceivedEvent
import tech.thatgravyboat.skyblockapi.api.events.location.mineshaft.CorpseSpawnEvent
import tech.thatgravyboat.skyblockapi.api.events.location.mineshaft.MineshaftEnteredEvent
import tech.thatgravyboat.skyblockapi.api.profile.party.PartyAPI
import tech.thatgravyboat.skyblockapi.utils.extentions.capitalize

// §9Party §8> §b[MVP§8+§b] Frostzie§f: SkyFall > Shaft: Umber ; Corpses: LAPIS: 1, UMBER: 1, TUNGSTEN: 1

object ShaftPartyMessage {
    private val logger = LoggerProvider.getLogger("ShaftPartyMessage")
    private val config = SkyFall.features.mining.shaft

    private val messageRegex = Regex("^Party > (?:\\[.+] )?(?<member>[a-zA-Z0-9_]+): ${Regex.escape("SkyFall > ")}(?<message>.+)$")

    private var type: String? = null
    private var hasCrystal: Boolean = false

    fun register() {
        SkyBlockAPI.eventBus.register(this)
    }

    @Subscription
    private fun enterMineshaft(event: MineshaftEnteredEvent) {
        if (!config.partyAnnouncer) return
        type = event.type?.toString()
        hasCrystal = event.isCrystal
    }

    @Subscription
    private fun detectCorpse(event: CorpseSpawnEvent) {
        if (!config.partyAnnouncer) return

        val corpses = event.corpses
            .groupingBy { it.type }
            .eachCount()
            .entries
            .joinToString(", ") { "${it.key.name}: ${it.value}" }

        val message = buildList {
            type?.let { add("Shaft: $type" + if (hasCrystal) " + Crystal" else "") }
            add("Corpses: $corpses")

            type = null
        }.joinToString(" ; ")

        val pretty = beautify(message) ?: return
        val sender = Minecraft.getInstance().user.name
        displayMessage(pretty, sender)

        if (config.clickableMessage && PartyAPI.inParty) {
            sendCommand("pc SkyFall > $message")
        }
    }

    @Subscription
    private fun onChat(event: ChatReceivedEvent.Pre) {
        if (!config.partyAnnouncer) return

        val raw = messageRegex.matchEntire(event.text) ?: return
        val sender = raw.groups["member"]?.value ?: return
        val msg = raw.groups["message"]?.value ?: return
        val pretty = beautify(msg) ?: return

        event.cancel()
        if (config.clickableMessage && PartyAPI.inParty && sender == Minecraft.getInstance().user.name) return

        displayMessage(pretty, sender)
    }

    private fun displayMessage(pretty: MutableComponent, sender: String) {
        modMessage(pretty, false)

        if (!config.clickableMessage || !PartyAPI.inParty) return

        val isLeader = PartyAPI.leader?.name?.equals(sender) == true
        if (isLeader) {
            modMessage(
                Component.literal("§eClick ")
                    .append(clickableWord("§a§lHERE", "pc !warp"))
                    .append(" §eto Warp!"),
                false
            )
        } else {
            modMessage(
                Component.literal("§eClick ")
                    .append(clickableWord("§a§lHERE", "pc !pt $sender"))
                    .append(" §eto Transfer, ")
                    .append(clickableWord("§a§lHERE", "pc !warp"))
                    .append(" §eto Warp!"),
                false
            )
        }
    }

    private fun beautify(message: String): MutableComponent? {
        var shaft: String? = null
        var crystal = false
        val corpses = mutableListOf<Pair<String, Int>>()

        for (part in message.split(" ; ")) {
            when {
                part.startsWith("Shaft: ") -> {
                    val value = part.substring("Shaft: ".length)
                    crystal = value.endsWith(" + Crystal")
                    shaft = value.removeSuffix(" + Crystal")
                }

                part.startsWith("Corpses: ") ->
                    part.substring("Corpses: ".length)
                        .split(", ")
                        .forEach { item ->
                            val split = item.split(": ")
                            val count = split.getOrNull(1)?.toIntOrNull() ?: return@forEach
                            corpses.add(Pair(split[0], count))
                        }
            }
        }

        if (shaft == null && corpses.isEmpty()) {
            logger.error("Shaft message unparsable, message: $message")

            return null
        }

        val block = Component.empty()

        if (shaft != null) {
            block.append(getChatSeparator("§7"))
            block.append("\n")

            block.append(colored(shaft, shaftColors[shaft.uppercase()] ?: 0xFFFFFF))
            if (crystal) block.append(" + §bCrystal")
            block.append("\n")
        }

        if (corpses.isNotEmpty()) {
            block.append(getChatSeparator("§7"))
            block.append("\n")
            block.append("Corpses:\n")

            corpses.forEach { (name, count) ->

                block.append(
                    colored(name.capitalize(), corpseColors[name.uppercase()] ?: 0xFFFFFF)
                ).append(": $count\n")
            }

            block.append(getChatSeparator("§7"))
        }

        return block
    }

    //Hope these colors are good just took the border color of glass blocks
    private val corpseColors = mapOf(
        "LAPIS" to 0x0000a3,
        "TUNGSTEN" to 0x8292a3,
        "UMBER" to 0x802000,
        "VANGUARD" to 0x2257a3
    )

    private val shaftColors = mapOf(
        "TOPAZ" to 0xa9a938,
        "SAPPHIRE" to 0x5879a1,
        "AMETHYST" to 0x8948a1,
        "AMBER" to 0xa16838,
        "JADE" to 0x689927,
        "RUBY" to 0x793838,
        "ONYX" to 0x272727,
        "AQUAMARINE" to 0x384889,
        "CITRINE" to 0x584838,
        "PERIDOT" to 0x586838,
        "JASPER" to 0xb26880,
        "OPAL" to 0xbababa,

        "TITANIUM" to 0xd9d8d9,
        "UMBER" to 0x802000,
        "TUNGSTEN" to 0x8292a3,
        "VANGUARD" to 0x2257a3,
        "LITTLE" to 0x6591ad
    )

    private fun colored(text: String, rgb: Int): MutableComponent =
        Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)))
}