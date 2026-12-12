package io.github.frostzie.skyfall.core.compose

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.launch
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.input.MouseButtonEvent
import kotlinx.coroutines.cancel
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.coroutines.CoroutineContext

internal object Motion {
    var frameNanos = 0L
    var settling = false
}

class UiHost(
    content: @Composable () -> Unit
) {
    private val root = UiNode().apply {
        //TODO: move to independent screens instead of global
        clipWhen = { true }

        policy = object : MeasurePolicy {
            override fun measure(node: UiNode) {
                BoxPolicy.measure(node)
            }

            override fun place(node: UiNode) {
                node.forEachChild { child ->
                    val x = node.x + (node.width - child.width) / 2
                    val y = node.y + (node.height - child.height) / 2
                    child.place(x, y)
                }
            }
        }

    }

    private val tasks = ConcurrentLinkedQueue<Runnable>()
    private val clock = BroadcastFrameClock()
    private val scope = CoroutineScope(RenderThread() + clock)
    private val recomposer = Recomposer(scope.coroutineContext)
    private val composition = Composition(NodeApplier(root, ::onNodeRemoved), recomposer)

    private var focused: UiNode? = null
    private var pressed: UiNode? = null
    private var settling = true
    val dismissListeners = ArrayList<() -> Unit>()

    var scale = 1f

    var width = 0
        private set
    var height = 0
        private  set

    init {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { recomposer.runRecomposeAndApplyChanges()}
        composition.setContent {
            CompositionLocalProvider(LocalHost provides this, content = content)
        }
    }


    fun render(graphics: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int) {
        Motion.frameNanos = System.nanoTime()
        Motion.settling = settling

        Snapshot.sendApplyNotifications()
        drain()
        if (clock.hasAwaiters) {
            clock.sendFrame(Motion.frameNanos)
            drain()
        }

        this.width = (width / scale).toInt()
        this.height = (height / scale).toInt()
        Pointer.x = (mouseX / scale).toInt()
        Pointer.y = (mouseY / scale).toInt()

        root.measure()
        root.width = this.width
        root.height = this.height
        root.place(0, 0)

        graphics.pose().pushMatrix()
        graphics.pose().scale(scale, scale)
        root.render(graphics, true)
        graphics.pose().popMatrix()

        Motion.settling = false
        settling = false
    }

    fun settle() {
        settling = true
    }

    fun dispose() {
        composition.dispose()
        recomposer.cancel()
        scope.cancel()
    }

    fun dismiss() {
        pressed = null
        setFocused(null)
        for (listener in dismissListeners.toList()) listener()
    }

    private fun MouseButtonEvent.scaled(): MouseButtonEvent =
        if (scale == 1f) this else MouseButtonEvent(x() / scale, y() / scale, buttonInfo())


    fun click(screenEvent: MouseButtonEvent, doubleClick: Boolean): Boolean {
        val event = screenEvent.scaled()
        val target = root.pick(event.x(), event.y())
        ancestry(target) {
            it.onPress?.invoke()
            false
        }

        Pointer.doubleClick = doubleClick
        val handler = ancestry(target) { it.pointer?.onPress?.invoke(it, event) == true } ?: return false
        pressed = handler
        setFocused(handler)
        return true
    }

    fun key(event: KeyEvent): Boolean = ancestry(focused) { it.onKey?.invoke(it, event) == true } != null

    fun char(event: CharacterEvent): Boolean = ancestry(focused) { it.onChar?.invoke(it, event) == true } != null

    fun drag(event: MouseButtonEvent): Boolean {
        val node = pressed ?: return false
        node.pointer?.onDrag?.invoke(node, event.scaled())
        return true

    }

    fun release(event: MouseButtonEvent): Boolean {
        val node = pressed ?: return false
        pressed = null
        node.pointer?.onRelease?.invoke(node, event.scaled())
        return true
    }

    fun scroll(mouseX: Double, mouseY: Double, amount: Double): Boolean =
        ancestry(root.pick(mouseX / scale, mouseY / scale)) { it.onScroll?.invoke(it, amount) == true } != null



    private fun onNodeRemoved(node: UiNode) {
        if (focused?.isWithin(node) == true) setFocused(null)
        if (pressed?.isWithin(node) == true) pressed = null
    }

    private fun setFocused(node: UiNode?) {
        if (focused === node) return
        focused?.onFocusChanged?.invoke(false)
        focused = node
        node?.onFocusChanged?.invoke(true)
    }

    private fun UiNode.isWithin(ancestor: UiNode) = ancestry(this) { it === ancestor} != null

    private inline fun ancestry(from: UiNode?, predicate: (UiNode) -> Boolean): UiNode? {
        var node = from
        while (node != null) {
            if (predicate(node)) return node
            node = node.parent
        }
        return null
    }

    private fun drain() {
        while (true) (tasks.poll() ?: return).run()
    }

    private inner class RenderThread : CoroutineDispatcher() {
        override fun dispatch(context: CoroutineContext, block: Runnable) {
            tasks += block
        }
    }
}

private class NodeApplier(root: UiNode, private val onRemoved: (UiNode) -> Unit): AbstractApplier<UiNode>(root) {
    override fun insertTopDown(index: Int, instance: UiNode) = Unit

    override fun insertBottomUp(index: Int, instance: UiNode) {
        instance.parent = current
        current.children.add(index, instance)
    }

    override fun remove(index: Int, count: Int) {
        for (i in index until index + count) onRemoved(current.children[i])
        current.children.subList(index, index+count).clear()
    }

    override fun move(from: Int, to: Int, count: Int) {
        val children = current.children
        val moved = children.subList(from, from + count).toList()
        children.subList(from, from+count).clear()
        children.addAll(if (from > to) to else to - count, moved)
    }

    override fun onClear() {
        root.children.clear()
    }
}


class FocusRequester {
    var node: UiNode? = null
    var onRequest: (() -> Unit)? = null
}

class InteractionSource {
    var hovered by mutableStateOf(false)
        internal set
}


val LocalHost = staticCompositionLocalOf<UiHost> { error("No UiHost") }