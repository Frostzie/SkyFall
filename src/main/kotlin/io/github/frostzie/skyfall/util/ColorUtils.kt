package io.github.frostzie.skyfall.util

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor

fun colored(text: String, rgb: Int): MutableComponent =
    Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)))

val SKYFALL_GRADIENT = listOf(
    0xC7EAE6, // S
    0xADDFE9, // K
    0x93D3EC, // Y
    0x7AC8EF, // F
    0x60BCF2, // A
    0x46B1F5, // L
    0x2CA5F8, // L
)