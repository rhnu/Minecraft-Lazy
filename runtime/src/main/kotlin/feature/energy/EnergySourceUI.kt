package rhx.lazy.feature.energy

import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType
import com.lowdragmc.lowdraglib2.gui.texture.ItemStackTexture
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI
import com.lowdragmc.lowdraglib2.gui.ui.UIElement
import com.lowdragmc.lowdraglib2.gui.ui.column
import com.lowdragmc.lowdraglib2.gui.ui.elements.button
import com.lowdragmc.lowdraglib2.gui.ui.elements.label
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import rhx.lazy.core.blockEntityOrNull
import rhx.lazy.core.io.IoPanelModel
import rhx.lazy.core.io.IoPanelUI
import rhx.lazy.core.lazyId
import rhx.lazy.core.ui.CompactLongFormatter
import rhx.lazy.core.ui.MachineScreenUI

internal object EnergySourceUI {
    private val stylesheet = lazyId("lss/energy_source.lss")

    fun create(holder: BlockUIMenuType.BlockUIHolder): ModularUI {
        val model = EnergySourceUiModel(holder)
        lateinit var installIoPanel: (UIElement) -> Unit

        return MachineScreenUI.create(
            player = holder.player,
            title = Component.translatable("block.lazy.energy_source"),
            featureStylesheet = stylesheet,
            additionalStylesheets = listOf(IoPanelUI.stylesheet),
            workspace = {
                column(
                    {
                        cls = { +"lazy-energy-source__workspace" }
                    },
                ) {
                    button(
                        {
                            active = false
                            noText()
                            cls = { +"lazy-energy-source__battery" }
                        },
                    ).element.apply {
                        addPreIcon(ItemStackTexture(ItemStack(EnergyRegistries.batteryItem.get())))
                    }
                    label(
                        {
                            text =
                                Component.translatable(
                                    "gui.lazy.energy_source.output_rate",
                                    CompactLongFormatter.format(ENERGY_TRANSFER_LIMIT.toLong()),
                                )
                            cls = { +"lazy-energy-source__output" }
                        },
                    )
                }
            },
            sideActions = { installIoPanel = IoPanelUI.addIoControl(this, model) },
            install = { root -> installIoPanel(root) },
        )
    }

    private class EnergySourceUiModel(
        private val holder: BlockUIMenuType.BlockUIHolder,
    ) : IoPanelModel {
        override val player = holder.player

        override val editor
            get() = blockEntity?.ioController

        private val blockEntity: EnergySourceBlockEntity?
            get() =
                holder.player.level().blockEntityOrNull(
                    holder.pos,
                    EnergyRegistries.sourceBlockEntity.get(),
                )

        override fun isValid(): Boolean {
            val block = holder.blockState.block as? EnergySourceBlock ?: return false
            return block.stillValid(holder)
        }
    }
}
