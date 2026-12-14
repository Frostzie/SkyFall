package io.github.frostzie.skyfall.feature.mob

import androidx.compose.runtime.*
import io.github.frostzie.skyfall.SkyFall
import io.github.frostzie.skyfall.core.compose.*

internal const val PANEL_WIDTH = 400
internal const val PANEL_HEIGHT = 300
internal const val PADDING = 8

internal const val CATEGORY_WIDTH = 100
internal const val CATEGORY_HEIGHT = 22

internal const val LIST_X = PADDING + CATEGORY_WIDTH + PADDING
internal const val LIST_Y = 24
internal const val LIST_WIDTH = PANEL_WIDTH - LIST_X - PADDING

internal const val ADD_BUTTON_HEIGHT = 24

object CustomHighlightScreen : UiScreen("Mob Highlight") {
    override val host = UiHost {
        var category by remember { mutableStateOf(MobType.HYPIXEL) }
        var registryVersion by remember { mutableStateOf(0) }
        val scrolls = remember { MobType.entries.associateWith { ScrollState() } }

        key(registryVersion) {
            val config = requireNotNull(SkyFall.configManager.mobConfig)
            val hypixel = config.hypixel
            val vanilla = config.vanilla
            val mobs = if (category == MobType.HYPIXEL) hypixel else vanilla

            Box(draw = { graphics ->
                graphics.fill(x, y, right, bottom, Theme.surfaceContainerDark.argb)
                graphics.outline(x, y, width, height, Theme.outlineVariantDark.argb)
            }) {
                Text({ "Mob Highlights" }, { Theme.onSurfaceDark.argb }).at(PADDING, PADDING)

                CategoryButton("Hypixel", category == MobType.HYPIXEL) {
                    category = MobType.HYPIXEL
                }.at(PADDING, LIST_Y)

                CategoryButton("Vanilla", category == MobType.VANILLA) {
                    category = MobType.VANILLA
                }.at(PADDING, LIST_Y + CATEGORY_HEIGHT + 4)

                MobList(
                    mobs,
                    scrolls.getValue(category),
                    onToggle = { _, mob ->
                        mob.enabled = !mob.enabled
                        SkyFall.configManager.save()
                        registryVersion++
                    },
                    onOpen = { name, mob ->
                        SkyFall.screenToOpen = IndividualMobSettingsScreen(
                            this@CustomHighlightScreen,
                            name,
                            mob
                        )
                    },
                    onRemove = { name ->
                        mobs.remove(name)
                        SkyFall.configManager.save()
                        registryVersion++
                    }
                ).at(LIST_X, LIST_Y)

                Button(
                    "+ Add mob",
                    { SkyFall.screenToOpen = AddMobScreen(this@CustomHighlightScreen, category) { registryVersion++ } },
                    LIST_WIDTH,
                    ADD_BUTTON_HEIGHT,
                    false
                )
                    .at(LIST_X, PANEL_HEIGHT - PADDING - 24)
            }
                .size(PANEL_WIDTH, PANEL_HEIGHT)
        }
    }

    override fun onClose() {
        host.dismiss()
        super.onClose()
    }
}

//TODO: Eventually remove and make universal CategoryButton
@Composable
private fun CategoryButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
): UiNode {
    return Box(draw = { graphics ->
        val fill = when {
            Pointer.isOver(x, y, width, height) -> Theme.surfaceContainerHighestDark.argb
            selected -> Theme.secondaryContainerDark.argb
            else -> Theme.surfaceContainerLowDark.argb
        }
        graphics.fill(x, y, right, bottom, fill)
    }) {
        Text({ label }, { Theme.onSurfaceVariantDark.argb }).at(6, (CATEGORY_HEIGHT - 8) / 2)
    }
        .size(CATEGORY_WIDTH, CATEGORY_HEIGHT)
        .onPress(onClick)
}
