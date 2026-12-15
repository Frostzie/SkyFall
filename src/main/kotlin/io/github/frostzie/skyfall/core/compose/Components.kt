package io.github.frostzie.skyfall.core.compose

import androidx.compose.runtime.*
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component

@Composable
fun Checkbox(
    checked: Boolean,
    onToggle: () -> Unit,
    size: Int = 12
): UiNode {
    return Box {
        Canvas({ Pair (size, size) }) { graphics ->
            val x = x
            val y = y

            graphics.fill(x, y, x + size, y + 1, Theme.outlineDark.argb)
            graphics.fill(x, y+ size -1, x + size, y+size, Theme.outlineDark.argb)
            graphics.fill(x, y, x +1, y + size, Theme.outlineDark.argb)
            graphics.fill(x + size -1 , y, x + size, y + size, Theme.outlineDark.argb)

            if (checked) graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, Theme.primaryDark.argb)

        }
    }.size(size).onPress { onToggle() }
}

@Composable
fun TextBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeHolder: String = "",
    maxLength: Int,
    filtered: (String) -> String = { it },
    focusRequester: FocusRequester? = null,
): UiNode {
    var focused by remember { mutableStateOf(false) }
    return TextInput(
        value, onValueChange, maxLength, filtered, focusRequester,
        onFocusChanged = { focused = it }

    ).drawBehind { graphics ->
        if (value.isNotEmpty() || focused || placeHolder.isEmpty()) return@drawBehind
        val textX = x + 4
        graphics.textMiddle(placeHolder, textX, y, bottom, Theme.inverseSurfaceDark.argb)
    }
}

//TODO: make it follow m3 rules
@Composable
fun Button(
    label: String,
    onClick: () -> Unit,
    width: Int,
    height: Int,
    textCenter: Boolean = true
): UiNode {
    return Box(draw = { graphics ->
        val fill = if (Pointer.isOver(x, y, width, height)) Theme.onSecondaryFixedDark.argb else Theme.secondaryContainerDark.argb
        graphics.fill(x, y, right, bottom, fill)
    }) {
        Text( { label }, { Theme.onSecondaryContainerDark.argb })
            .at(
                x = if (textCenter) {
                    (width - 6 * label.length) / 2
                } else 6,

                y = (height - 8) / 2
            )
    }
        .size(width, height)
        .onPress(onClick)
}

//TODO: move out of here
private const val TEXT_HEIGHT = 8
private const val TEXT_INSET = 4

fun GuiGraphicsExtractor.textMiddle(value: String, x: Int, top: Int, bottom: Int, color: Int) =
    text(mc.font, value, x, top + (bottom - top - 8) / 2, color)


@Composable
fun TextInput(
    value: String,
    onValueChange: (String) -> Unit,
    maxLength: Int,
    filtered: (String) -> String = { it },
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit = {},
): UiNode {
    val onChange = rememberUpdatedState(onValueChange)
    val onFocus = rememberUpdatedState(onFocusChanged)
    val inserted = rememberUpdatedState(filtered)
    val box = remember {
        object : EditBox(mc.font, 0, 0, 200, TEXT_HEIGHT, Component.empty()) {
            override fun insertText(text: String) = super.insertText(inserted.value(text))
        }.apply {
            isBordered = false
            setTextShadow(false)
            setTextColor(Theme.inverseSurfaceDark.argb)
            this.value = value
            setResponder { onChange.value(it) }
        }
    }
    box.setMaxLength(maxLength)

    SideEffect {
        if (!box.isFocused && box.value != value) box.value = value
        focusRequester?.onRequest = {
            box.moveCursorToStart(false)
            box.moveCursorToEnd(true)
        }
    }

    val node = Canvas { graphics ->
        box.x = x + TEXT_INSET
        box.y = y + (height - TEXT_HEIGHT) / 2
        box.width = (width + TEXT_INSET * 2).coerceAtLeast(0)
        box.extractWidgetRenderState(graphics, Pointer.x, Pointer.y, 0f)
    }
        .height(TEXT_HEIGHT)
        .pointerInput(onDrag = { event -> box.mouseDragged(event, 0.0, 0.0)}) { event ->
            if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return@pointerInput false
            box.onClick(event, Pointer.doubleClick)
            true
        }
        .onKey { box.keyPressed(it) }
        .onChar { box.charTyped(it) }
        .onFocusChanged {
            box.isFocused = it
            onFocus.value(it)
        }
    if (focusRequester != null) node.focusRequester(focusRequester)
    return node
}