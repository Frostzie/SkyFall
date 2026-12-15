package io.github.frostzie.skyfall.core.compose

import androidx.compose.runtime.Applier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposeNode
import androidx.compose.runtime.remember
import net.minecraft.client.Minecraft


internal val mc: Minecraft get() = Minecraft.getInstance()

@Composable
private fun Layout(policy: MeasurePolicy, draw: Draw? = null, content: @Composable () -> Unit = {}): UiNode {
    val node = remember { UiNode() }
    node.reset()
    node.policy = policy
    node.content = draw
    ComposeNode<UiNode, Applier<UiNode>>(factory = { node }, update = {}, content = content)
    return node
}

@Composable
fun Box(draw: Draw? = null, content: @Composable () -> Unit = {}): UiNode =
    Layout(BoxPolicy, draw, content)

@Composable
fun Column(spacing: Int = 0, draw: Draw? = null, content: @Composable () -> Unit): UiNode =
    Layout(remember(spacing) { ColumnPolicy(spacing) }, draw, content)

@Composable
fun Row(spacing: Int = 0, content: @Composable () -> Unit): UiNode =
    Layout(remember(spacing) { RowPolicy(spacing) }, content = content)

@Composable
fun Canvas(draw: Draw): UiNode = Layout(BoxPolicy, draw)

@Composable
fun Canvas(size: () -> Pair<Int, Int>, draw: Draw): UiNode =
    Canvas(draw).width(size().first).height(size().second)

// ARGB - alpha 0 renders invisible; transparent text is a legit state, not an error
@Composable
fun Text(text: () -> String, color: () -> Int = { 0xFFFFFFFF.toInt() }, shadow: Boolean = false): UiNode =
    Canvas(size = { mc.font.width(text()) to TEXT_HEIGHT }) { graphics -> graphics.text(mc.font, text(), x, y, color(), shadow) }

internal object BoxPolicy : MeasurePolicy {
    override fun measure(node: UiNode) {
        var width = 0
        var height = 0
        node.forEachChild { child ->
            child.measure()
            width = maxOf(width, child.width)
            height = maxOf(height, child.height)
        }
        node.width = width
        node.height = height
    }

    override fun place(node: UiNode) {
        node.forEachChild { child -> child.place(node.x, node.y) }
    }
}

internal class ColumnPolicy(private val spacing: Int) : MeasurePolicy {
    override fun measure(node: UiNode) {
        var width = 0
        var height = 0
        node.forEachChild { child ->
            child.measure()
            if (child.height > 0) {
                if (height > 0) height += spacing
                width = maxOf(width, child.width)
                height += child.height
            }
        }
        node.width = width
        node.height = height
    }

    override fun place(node: UiNode) {
        var y = node.y
        node.forEachChild { child ->
            child.place(node.x, y)
            if (child.height > 0) y += child.height + spacing
        }
    }
}

internal class RowPolicy(private val spacing: Int) : MeasurePolicy {
    override fun measure(node: UiNode) {
        var width = 0
        var height = 0
        node.forEachChild { child ->
            child.measure()
            if (child.width > 0) {
                if (width > 0) width += spacing
                width += child.width
                height = maxOf(height, child.height)
            }
        }
        node.width = width
        node.height = height
    }

    override fun place(node: UiNode) {
        var x = node.x
        node.forEachChild { child ->
            child.place(x, node.y)
            if (child.width > 0) x += child.width + spacing
        }
    }
}

internal fun UiNode.forEachChild(action: (UiNode) -> Unit) {
    for (child in children) action(child)
}

private const val TEXT_HEIGHT = 8