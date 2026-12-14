package io.github.frostzie.skyfall.util

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
//? if >= 26.3 {
import com.mojang.blaze3d.Blaze3D
import java.net.URI
//?} else
//import net.minecraft.util.Util


fun String.isColored(vararg formats: ChatFormatting): MutableComponent {
    return Component.literal(this).withStyle(*formats)
}

fun openInBrowser(url: String) {
    //? if >= 26.3 {
    Blaze3D.openUri(URI(url))
    //? } else
    //Util.getPlatform().openUri(url)
}