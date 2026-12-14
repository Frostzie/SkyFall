package io.github.frostzie.skyfall.feature.mob

import androidx.compose.runtime.*
import com.mojang.blaze3d.platform.InputConstants
import io.github.frostzie.skyfall.core.compose.*
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

private const val ADD_SCREEN_WIDTH = 340
private const val ADD_SCREEN_HEIGHT = 150
private const val BUTTON_WIDTH = 112
private const val BUTTON_HEIGHT = 22

internal class AddMobScreen(
    private val parent: Screen,
    private val category: MobType,
    private val onAdded: () -> Unit
) : UiScreen("Add ${category.name.lowercase()} mob") {
    override val host: UiHost by lazy {
        UiHost {
            var name by remember { mutableStateOf("") }
            var feedback by remember { mutableStateOf("") }

            fun cancel() {
                Minecraft.getInstance().gui.setScreen(parent)
            }

            fun submit() {
                when {
                    name.isBlank() -> feedback = "Enter a mob name"
                    CustomHighlight.addMob(category, name) -> {
                        onAdded()
                        cancel()
                    }

                    else -> feedback = "That mob is already in this category"
                }
            }

            Box(draw = { graphics ->
                graphics.fill(x, y, right, bottom, Theme.surfaceContainerDark.argb)
                graphics.outline(x, y, width, height, Theme.outlineVariantDark.argb)
            }) {
                val focus = remember { FocusRequester() }
                Text({ "Add ${category.name.lowercase()} mob" }, { Theme.onSurfaceDark.argb })
                    .at(12, 12)

                TextBox(
                    value = name,
                    onValueChange = {
                        name = it
                        feedback = ""
                    },
                    placeHolder = "Enter mob name",
                    maxLength = 32,
                    focusRequester = focus,
                )
                    .size(300, 22)
                    .at(20, 42)

                Button("Add", ::submit, BUTTON_WIDTH, BUTTON_HEIGHT).at(52, 82)
                Button("Cancel", ::cancel, BUTTON_WIDTH, BUTTON_HEIGHT).at(176, 82)

                if (feedback.isNotEmpty()) {
                    Text({ feedback }, { Theme.errorDark.argb }).at(20, 118)
                }
            }

                .size(ADD_SCREEN_WIDTH, ADD_SCREEN_HEIGHT)
                .onKey { event ->
                    when (event.key) {
                        InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> submit()
                        InputConstants.KEY_ESCAPE -> onClose()
                        else -> return@onKey false
                    }
                    true
                }
        }
    }

    override fun onClose() {
        host.dismiss()
        super.onClose()
    }
}