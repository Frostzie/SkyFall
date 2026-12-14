package io.github.frostzie.skyfall.feature.mob

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import io.github.frostzie.skyfall.core.compose.*

private const val LIST_WIDTH = PANEL_WIDTH - LIST_X - PADDING
private const val ADD_BUTTON_HEIGHT = 24
private const val ADD_BUTTON_Y = PANEL_HEIGHT - PADDING - ADD_BUTTON_HEIGHT
private const val LIST_HEIGHT = ADD_BUTTON_Y - LIST_Y - 4
private const val ROW_HEIGHT = 18

@Composable
internal fun MobList(
    mobs: Map<String, IndividualMobConfig>,
    scroll: ScrollState,
    onToggle: (String, IndividualMobConfig) -> Unit = { _, _ -> },
    onOpen: (String, IndividualMobConfig) -> Unit = { _, _ -> },
    onRemove: (String) -> Unit = {}
): UiNode {
    return Box {
        if (mobs.isEmpty()) {
            Text({ "No mobs added" }, { Theme.onSurfaceVariantDark.argb })
        } else {
            Column(spacing = 2) {
                mobs.entries.sortedBy { it.key }.forEach { (name, config) ->
                    key(name) {
                        MobRow(
                            name,
                            config,
                            onToggle = { onToggle(name, config) },
                            onOpen = { onOpen(name, config) },
                            onRemove = { onRemove(name) }
                        )
                    }
                }
            }.offset(y = { scroll.offset })
        }
    }

        .width(LIST_WIDTH)
        .height {
            scroll.maxScroll = this.height - LIST_HEIGHT
            LIST_HEIGHT
        }

        .clip()
        .onScroll { amount ->
            scroll.by(amount)
            true
        }
}

//TODO: Prob move the button to the corner right and make it better follow m3 rules
@Composable
internal fun AddMobButton(onClick: () -> Unit): UiNode =
    Box(draw = { graphics ->
        val fill = if (Pointer.isOver(x, y, width, height)) Theme.onSecondaryFixedDark.argb else Theme.secondaryContainerDark.argb
        graphics.fill(x, y, right, bottom, fill)
    }) {
        Text({ "+ Add mob" }, { Theme.onSecondaryContainerDark.argb })
            .at(6, (ADD_BUTTON_HEIGHT - 8) / 2)
    }
        .size(LIST_WIDTH, ADD_BUTTON_HEIGHT)
        .onPress(onClick)

@Composable
internal fun MobRow(
    name: String,
    config: IndividualMobConfig,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit
): UiNode {
    return Box(draw = { graphics ->
        if (Pointer.isOver(x, y, width, height)) {
            graphics.fill(x, y, right, bottom, Theme.surfaceContainerHighDark.argb)
        }
        graphics.fill(x, bottom - 1, right, bottom, Theme.outlineVariantDark.argb)
    }) {
        Checkbox(config.enabled, onToggle)
            .at(2, (ROW_HEIGHT - SIZE) / 2)

        Box {
            Text({ name }, { Theme.onSurfaceDark.argb })
                .width { (LIST_WIDTH - 48).coerceAtLeast(0) }
                .clip()
                .at(2, (ROW_HEIGHT - 8) / 2)
        }
            .size(LIST_WIDTH - 40, ROW_HEIGHT)
            .at(20, 0)
            .onPress(onOpen)

        //TODO: replace with icon. (that off center is killing me)
        //hehe can't see the problem if I hide it
        Box(draw = { graphics ->
            graphics.text(
                mc.font,
                "x",
                x + (width - mc.font.width("x")) / 2,
                y + (height - 8) / 2,
                Theme.errorDark.argb,
                true
            )
        })
            .size(12, 12)
            .at(LIST_WIDTH - 20, (ROW_HEIGHT - 16) / 2)
            .onPress(onRemove)
    }
        .size(LIST_WIDTH, ROW_HEIGHT)
}