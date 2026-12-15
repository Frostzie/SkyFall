package io.github.frostzie.skyfall.core.compose

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent

typealias Draw = UiNode.(graphics: GuiGraphicsExtractor) -> Unit


interface MeasurePolicy {
    fun measure(node: UiNode)
    fun place(node: UiNode)
}

class UiNode {
    internal var parent: UiNode? = null
    internal val children = ArrayList<UiNode>(0)

    var x = 0
        internal set
    var y = 0
        internal set

    var width = 0
    var height = 0

    val right: Int get() = x+width
    val bottom: Int get() = y+height

    var policy: MeasurePolicy = BoxPolicy
    var content: Draw? = null

    var widthOf: (UiNode.() -> Int)? = null
    var heightOf: (UiNode.() -> Int)? = null
    var offSetX: (() -> Int)? = null
    var offSetY: (() -> Int)? = null
    var scale: (() -> Float)? = null

    var clipWhen: (UiNode.() -> Boolean)? = null
    var inertWhen: (() -> Boolean)? = null

    val layers = ArrayList<Draw>(0)
    val hoverSource = ArrayList<InteractionSource>(0)

    var pointer: PointerInput? = null
    var onPress: (() -> Unit)? = null
    var onScroll: (UiNode.(amount: Double) -> Boolean)? = null
    var onCharacterInput: ((CharacterEvent) -> Boolean)? = null
    var onKeyInput: ((KeyEvent) -> Boolean)? = null
    var onKey: (UiNode.(event: KeyEvent) -> Boolean)? = null
    var onChar: (UiNode.(event: CharacterEvent) -> Boolean)? = null

    var onFocusChanged: ((Boolean) -> Unit)? = null

    fun reset() {
        widthOf = null
        heightOf = null
        offSetX = null
        offSetY =  null
        scale = null

        clipWhen = null
        inertWhen = null

        onPress = null
        onScroll = null
        onCharacterInput = null
        onKeyInput = null
        onKey = null
        onChar = null

        onFocusChanged = null

        layers.clear()
        hoverSource.clear()

        content = null
        pointer = null
    }

    fun measure() {
        policy.measure(this)
        widthOf?.let { width = it(this) }
        heightOf?.let { height = it(this) }
    }

    fun place(px: Int, py: Int) {
        this.x = px + (offSetX?.invoke() ?: 0)
        this.y = py + (offSetY?.invoke() ?: 0)
        policy.place(this)
    }

    fun render(graphics: GuiGraphicsExtractor, inside: Boolean) {
        if (width <= 0 || height <= 0) return

        val pointerInside = inside && inertWhen?.invoke() != true
        val over = pointerInside && Pointer.isOver(x, y, width, height)
        for (i in hoverSource.indices) hoverSource[i].hovered = over

        val factor = scale?.invoke() ?: 1f
        if (factor != 1f) {
            val pivotX = x+width / 2f
            val pivotY = y+height / 2f
            graphics.pose().pushMatrix()
            graphics.pose().translate(pivotX, pivotY)
            graphics.pose().scale(factor, factor)
            graphics.pose().translate(-pivotX, -pivotY)
        }

        if (clips) {
            graphics.scissorStack.push(ScreenRectangle(x, y, width, height).transformMaxBounds(graphics.pose()))
            try {
                draw(graphics, over)
            } finally {
                graphics.scissorStack.pop()
            }
        } else {
            draw(graphics, pointerInside)
        }

        if (factor != 1f) graphics.pose().popMatrix()
    }

    private val clips: Boolean get() = clipWhen?.invoke(this) == true

    private fun draw(graphics: GuiGraphicsExtractor, inside: Boolean) {
        for (i in layers.indices) layers[i](graphics)
        content?.invoke(this, graphics)
        val clipped = clips
        forEachChild { child ->
            if (!clipped || (child.y < bottom && child.bottom > y)) child.render(graphics, inside)
        }
    }

    internal fun UiNode.forEachChild(action: (UiNode) -> Unit) {
        for (child in children) action(child)
    }

    fun pick(px: Double, py: Double): UiNode? {
        if (width <= 0 || height <= 0) return null

        val inside = px >= x && px < right && py >= y && py < bottom
        if (clips && !inside) return null

        for (i in children.indices.reversed()) children[i].pick(px, py)?.let { return it }
        return if (inside) this else null
    }
}


fun UiNode.width(w: Int) = apply { widthOf = { w } }
fun UiNode.height(h: Int) = apply { heightOf = { h } }
fun UiNode.width(w: UiNode.() -> Int) = apply { widthOf = w }
fun UiNode.height(h: UiNode.() -> Int) = apply { heightOf =  h }

fun UiNode.size(w: Int, h: Int) = width(w).height(h)
fun UiNode.size(size: Int) = size(size, size)

fun UiNode.clip(enabled: UiNode.() -> Boolean = { true }) = apply { clipWhen = enabled }

fun UiNode.offset(x: () -> Int = { 0 }, y: () -> Int = { 0 }) = apply { offSetX = x; offSetY = y }
fun UiNode.at(x: Int, y: Int) = offset({ x }, { y })


fun UiNode.onScroll(handler: UiNode.(amount: Double) -> Boolean) = apply { onScroll = handler }
fun UiNode.onPress(action: () -> Unit) = apply { onPress = action }
fun UiNode.onFocusChanged(handler: (Boolean) -> Unit) = apply { onFocusChanged = handler }

// Why exactly does onDrag need to be first idg it
fun UiNode.pointerInput(
    onDrag: (UiNode.(event: MouseButtonEvent) -> Unit)? = null,
    onRelease: (UiNode.(event: MouseButtonEvent) -> Unit)? = null,
    onPress: UiNode.(event: MouseButtonEvent) -> Boolean,
) = apply { pointer = PointerInput(onPress, onDrag, onRelease) }

fun UiNode.onKey(handler: UiNode.(event: KeyEvent) -> Boolean) = apply { onKey = handler }
fun UiNode.onChar(handler: UiNode.(event: CharacterEvent) -> Boolean) = apply { onChar = handler }



fun UiNode.focusRequester(requester: FocusRequester) = apply { requester.node = this }
fun UiNode.drawBehind(draw: Draw) = apply { layers += draw }
fun UiNode.scale(factor: () -> Float) = apply { scale = factor }







class PointerInput(
    val onPress: UiNode.(event: MouseButtonEvent) -> Boolean,
    val onDrag: (UiNode.(event: MouseButtonEvent) -> Unit)?,
    val onRelease: (UiNode.(event: MouseButtonEvent) -> Unit)?
)


object Pointer {
    var x = 0
        internal set
    var y = 0
        internal set

    var doubleClick = false
        internal set

    fun isOver(x: Int, y: Int, width: Int, height: Int): Boolean =
        this.x >= x && this.x < x + width &&
                this.y >= y && this.y < y + height
}


