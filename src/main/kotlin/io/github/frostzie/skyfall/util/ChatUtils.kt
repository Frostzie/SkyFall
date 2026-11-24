package io.github.frostzie.skyfall.util

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style

private val mc = Minecraft.getInstance()

fun modMessage(message: String, prefix: Boolean = true) {
    val text = Component.empty()
    if (prefix) text.append(prefixComponent()).append(Component.literal(" "))
    text.append(Component.literal(message))
    mc.gui.hud.chat.addClientSystemMessage(text)
}

fun modMessage(message: Component, prefix: Boolean = true) {
    val text = Component.empty()
    if (prefix) text.append(prefixComponent()).append(Component.literal(" "))
    text.append(message)
    mc.gui.hud.chat.addClientSystemMessage(text)
}

fun clickableWord(word: String, command: String): MutableComponent {
    return Component.literal(word)
        .setStyle(Style.EMPTY.withClickEvent(ClickEvent.RunCommand(command)))
}

fun sendCommand(command: String) {
    mc.execute { mc.player?.connection?.sendCommand(command) }
}

fun getChatSeparator(color: String = "§f", style: String = "§m", char: String = " "): String {
    return ChatComponent.getWidth(mc.options.chatWidth().get()).let {
        color + style + char.repeat(it / mc.font.width(char))
    }
}

private fun prefixComponent(): MutableComponent {
    val prefix = colored("[", 0x555555)
    "SkyFall".forEachIndexed { index, char ->
        prefix.append(colored(char.toString(), SKYFALL_GRADIENT[index]))
    }
    return prefix.append(colored("]", 0x555555))
}