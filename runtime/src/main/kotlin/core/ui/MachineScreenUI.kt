package rhx.lazy.core.ui

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI
import com.lowdragmc.lowdraglib2.gui.ui.UI
import com.lowdragmc.lowdraglib2.gui.ui.UIContainer
import com.lowdragmc.lowdraglib2.gui.ui.UIElement
import com.lowdragmc.lowdraglib2.gui.ui.column
import com.lowdragmc.lowdraglib2.gui.ui.element
import com.lowdragmc.lowdraglib2.gui.ui.elements.label
import com.lowdragmc.lowdraglib2.gui.ui.inventorySlots
import com.lowdragmc.lowdraglib2.gui.ui.style.StylesheetManager
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import rhx.lazy.core.lazyId
import rhx.lazy.integration.api.LazyInternalApi

/**
 * Shared frame for block-machine screens.
 *
 * The frame owns the title, player inventory, and the external action rail. Feature screens only
 * describe the workspace between them, so their controls cannot shift the common chrome around.
 */
@LazyInternalApi
public object MachineScreenUI {
    public val stylesheet: ResourceLocation = lazyId("lss/machine.lss")

    public fun create(
        player: Player,
        title: Component,
        featureStylesheet: ResourceLocation? = null,
        additionalStylesheets: List<ResourceLocation> = emptyList(),
        workspace: UIContainer<*, *>.() -> Unit,
        sideActions: (UIContainer<*, *>.() -> Unit)? = null,
        install: (UIElement) -> Unit = {},
    ): ModularUI {
        val root =
            element(
                {
                    cls = {
                        +"panel_bg"
                        +"lazy-machine"
                    }
                },
            ) {
                label(
                    {
                        text = title
                        cls = { +"lazy-machine__title" }
                    },
                )
                element(
                    {
                        cls = { +"lazy-machine__workspace" }
                    },
                    workspace,
                )
                label(
                    {
                        text = Component.translatable("container.inventory")
                        cls = { +"lazy-machine__inventory-title" }
                    },
                )
                inventorySlots(
                    {
                        cls = { +"lazy-machine__inventory" }
                    },
                )
                if (sideActions != null) {
                    column(
                        {
                            cls = { +"lazy-machine__side-actions" }
                        },
                        sideActions,
                    )
                }
            }

        install(root)
        val stylesheets =
            buildList {
                add(StylesheetManager.MC)
                add(stylesheet)
                featureStylesheet?.let(::add)
                addAll(additionalStylesheets)
            }
        return ModularUI(UI.of(root, *stylesheets.toTypedArray()), player)
    }
}
