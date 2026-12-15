package io.github.frostzie.skyfall.core.compose

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

abstract class UiScreen(title: String) : Screen(Component.literal(title)) {
    protected abstract val host: UiHost

    override fun init() {
        host.settle()
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)

        host.render(graphics, width, height, mouseX, mouseY)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        return host.click(event, doubleClick) || super.mouseClicked(event, doubleClick)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        return host.key(event) || super.keyPressed(event)
    }

    override fun charTyped(event: CharacterEvent): Boolean {
        return host.char(event) || super.charTyped(event)
    }

    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
        return host.drag(event) || super.mouseDragged(event, dx, dy)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        return host.release(event) || super.mouseReleased(event)
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {
        return host.scroll(x, y, scrollY) || super.mouseScrolled(x, y, scrollX, scrollY)
    }



    override fun onClose() {
        host.dismiss()
        super.onClose()
    }

    override fun isPauseScreen(): Boolean = false
}