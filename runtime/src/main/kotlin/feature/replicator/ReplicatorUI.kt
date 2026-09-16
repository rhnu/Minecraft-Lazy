package rhx.lazy.feature.replicator

import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder
import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI
import com.lowdragmc.lowdraglib2.gui.ui.UIContainer
import com.lowdragmc.lowdraglib2.gui.ui.UIElement
import com.lowdragmc.lowdraglib2.gui.ui.element
import com.lowdragmc.lowdraglib2.gui.ui.elements.BindableValue
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button
import com.lowdragmc.lowdraglib2.gui.ui.elements.FluidSlot
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextField
import com.lowdragmc.lowdraglib2.gui.ui.elements.asNumeric
import com.lowdragmc.lowdraglib2.gui.ui.elements.asXeiPhantom
import com.lowdragmc.lowdraglib2.gui.ui.elements.asXeiRecipeIngredient
import com.lowdragmc.lowdraglib2.gui.ui.elements.button
import com.lowdragmc.lowdraglib2.gui.ui.elements.fluidSlot
import com.lowdragmc.lowdraglib2.gui.ui.elements.itemSlot
import com.lowdragmc.lowdraglib2.gui.ui.elements.label
import com.lowdragmc.lowdraglib2.gui.ui.elements.textField
import com.lowdragmc.lowdraglib2.gui.ui.row
import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO
import dev.vfyjxf.taffy.style.TaffyPosition
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.fluids.FluidStack
import rhx.lazy.core.blockEntityOrNull
import rhx.lazy.core.io.IoPanelModel
import rhx.lazy.core.io.IoPanelUI
import rhx.lazy.core.lazyId
import rhx.lazy.core.resource.ResourceAmount
import rhx.lazy.core.resource.ResourceContainerExtractors
import rhx.lazy.core.resource.ResourceKind
import rhx.lazy.core.resource.ResourceVariant
import rhx.lazy.core.ui.CompactLongFormatter
import rhx.lazy.core.ui.LazyModalDialog
import rhx.lazy.core.ui.MachineScreenUI

internal object ReplicatorUI {
    private val stylesheet = lazyId("lss/replicator.lss")

    fun create(holder: BlockUIMenuType.BlockUIHolder): ModularUI {
        val model = ReplicatorUiModel(holder)
        val amountEditor = AmountEditor(model)
        lateinit var itemTemplateSlot: ItemSlot
        lateinit var fluidTemplateSlot: FluidSlot
        lateinit var customResourceSlot: UIElement
        lateinit var amountButton: Button
        lateinit var gearButton: Button
        lateinit var installIoPanel: (UIElement) -> Unit
        var displayedItem = ItemStack.EMPTY
        var displayedFluid = FluidStack.EMPTY
        var displayedResourceName: Component? = null
        var displayedSpriteTexture: ResourceLocation? = null
        var displayedSpriteColor = -1

        return MachineScreenUI.create(
            player = holder.player,
            title = Component.translatable("block.lazy.replicator"),
            featureStylesheet = stylesheet,
            additionalStylesheets = listOf(IoPanelUI.stylesheet),
            workspace = {
                row(
                    {
                        cls = { +"lazy-replicator__controls" }
                    },
                ) {
                    element(
                        {
                            cls = { +"lazy-replicator__resource-slot" }
                        },
                    ) {
                        itemTemplateSlot =
                            itemSlot(
                                {
                                    cls = { +"lazy-replicator__resource-layer" }
                                    layout = {
                                        position(TaffyPosition.ABSOLUTE)
                                        pos {
                                            top(0)
                                            left(0)
                                        }
                                    }
                                },
                            ) {
                                asXeiPhantom()
                                asXeiRecipeIngredient(IngredientIO.OUTPUT)
                            }.element.apply {
                                bind(
                                    DataBindingBuilder
                                        .itemStack(model::itemTemplate, model::setItemTemplate)
                                        .initialValue(ItemStack.EMPTY)
                                        .build(),
                                )
                                installResourceInteraction(model, amountEditor)
                            }

                        fluidTemplateSlot =
                            fluidSlot(
                                {
                                    cls = { +"lazy-replicator__resource-layer" }
                                    layout = {
                                        position(TaffyPosition.ABSOLUTE)
                                        pos {
                                            top(0)
                                            left(0)
                                        }
                                    }
                                },
                            ) {
                                asXeiPhantom()
                                asXeiRecipeIngredient(IngredientIO.OUTPUT)
                            }.element.apply {
                                bind(
                                    DataBindingBuilder
                                        .fluidStack(model::fluidTemplate, model::setFluidTemplate)
                                        .initialValue(FluidStack.EMPTY)
                                        .build(),
                                )
                                installResourceInteraction(model, amountEditor)
                            }

                        customResourceSlot =
                            element(
                                {
                                    cls = { +"lazy-replicator__resource-layer" }
                                    layout = {
                                        position(TaffyPosition.ABSOLUTE)
                                        pos {
                                            top(0)
                                            left(0)
                                        }
                                    }
                                    style = {
                                        background(
                                            IGuiTexture.dynamic {
                                                val texture = displayedSpriteTexture
                                                if (texture == null) {
                                                    ItemSlot.ITEM_SLOT_TEXTURE
                                                } else {
                                                    IGuiTexture.group(
                                                        ItemSlot.ITEM_SLOT_TEXTURE,
                                                        SpriteTexture.of(texture).setColor(displayedSpriteColor),
                                                    )
                                                }
                                            },
                                        )
                                    }
                                },
                            ).element.apply {
                                installResourceInteraction(model, amountEditor)
                            }
                    }

                    amountButton =
                        button(
                            {
                                text = Component.literal("—")
                                cls = { +"lazy-replicator__amount" }
                                style = {
                                    tooltips(Component.translatable("gui.lazy.replicator.amount.edit"))
                                }
                                onClick = { event ->
                                    if (event.button == LEFT_MOUSE_BUTTON) {
                                        amountEditor.open()
                                    }
                                }
                            },
                        ).element

                    gearButton =
                        button(
                            {
                                text =
                                    Component.translatable(
                                        "gui.lazy.replicator.interval",
                                        ReplicatorGear.DEFAULT.intervalTicks,
                                    )
                                cls = { +"lazy-replicator__gear" }
                                onServerClick = { event ->
                                    if (event.button == LEFT_MOUSE_BUTTON && model.isValid()) {
                                        model.cycleGear()
                                    }
                                }
                            },
                        ).element
                }
            },
            sideActions = { installIoPanel = IoPanelUI.addIoControl(this, model) },
            install = { root ->
                var displayedAmount = 0L

                fun refreshResourceSlot() {
                    itemTemplateSlot.style { it.zIndex(if (displayedItem.isEmpty) 0 else 1) }
                    fluidTemplateSlot.style { it.zIndex(if (displayedFluid.isEmpty) 0 else 1) }
                    customResourceSlot.style { it.zIndex(if (displayedSpriteTexture == null) 0 else 2) }
                    val tooltip =
                        if (displayedResourceName == null) {
                            Component.translatable("gui.lazy.replicator.resource.empty")
                        } else {
                            Component.translatable("gui.lazy.replicator.resource.selected", displayedResourceName, displayedAmount)
                        }
                    itemTemplateSlot.style { it.tooltips(tooltip) }
                    fluidTemplateSlot.style { it.tooltips(tooltip) }
                    customResourceSlot.style { it.tooltips(tooltip) }
                }
                itemTemplateSlot.registerValueListener { template ->
                    displayedItem = template
                    refreshResourceSlot()
                }
                fluidTemplateSlot.registerValueListener { template ->
                    displayedFluid = template
                    refreshResourceSlot()
                }

                val resourceNameValue = BindableValue<Component>(Component.empty())
                resourceNameValue.setDisplay(false)
                resourceNameValue.registerValueListener { name ->
                    displayedResourceName = name.takeUnless { it.string.isEmpty() }
                    refreshResourceSlot()
                }
                resourceNameValue.bind(
                    DataBindingBuilder
                        .componentS2C { model.resourceName() ?: Component.empty() }
                        .initialValue(Component.empty())
                        .build(),
                )
                root.addChild(resourceNameValue)

                val spriteTextureValue = BindableValue("")
                spriteTextureValue.setDisplay(false)
                spriteTextureValue.registerValueListener { texture ->
                    displayedSpriteTexture = ResourceLocation.tryParse(texture)
                    refreshResourceSlot()
                }
                spriteTextureValue.bind(
                    DataBindingBuilder
                        .stringS2C(model::resourceSpriteTexture)
                        .initialValue("")
                        .build(),
                )
                root.addChild(spriteTextureValue)

                val spriteColorValue = BindableValue(-1)
                spriteColorValue.setDisplay(false)
                spriteColorValue.registerValueListener { color -> displayedSpriteColor = color }
                spriteColorValue.bind(
                    DataBindingBuilder
                        .intValS2C(model::resourceSpriteColor)
                        .initialValue(-1)
                        .build(),
                )
                root.addChild(spriteColorValue)

                val ghostSelectionValue = BindableValue<Tag>(CompoundTag())
                ghostSelectionValue.setDisplay(false)
                ghostSelectionValue.bind(
                    DataBindingBuilder
                        .tagC2S(model::setGhostResource)
                        .initialValue(CompoundTag())
                        .build(),
                )
                root.addChild(ghostSelectionValue)
                ReplicatorGhostIngredientExtensions.install(
                    customResourceSlot,
                    object : ReplicatorGhostIngredientSink {
                        override fun <V : ResourceVariant> select(
                            kind: ResourceKind<V>,
                            variant: V,
                        ) {
                            val registries = holder.player.level().registryAccess()
                            ghostSelectionValue.setValue(ResourceAmount(kind, variant, kind.defaultAmount).save(registries))
                        }
                    },
                )

                val amountValue = BindableValue(0L)
                amountValue.setDisplay(false)
                amountValue.registerValueListener { amount ->
                    displayedAmount = amount
                    amountButton.setText(
                        if (amount > 0L) {
                            Component.literal("× ${CompactLongFormatter.format(amount)}")
                        } else {
                            Component.literal("—")
                        },
                    )
                    amountButton.setActive(amount > 0L)
                    amountEditor.setEnabled(amount > 0L)
                    refreshResourceSlot()
                }
                amountValue.bind(
                    DataBindingBuilder
                        .longValS2C(model::amount)
                        .initialValue(0L)
                        .build(),
                )
                root.addChild(amountValue)

                val displayedGear = BindableValue(ReplicatorGear.DEFAULT)
                displayedGear.setDisplay(false)
                displayedGear.registerValueListener { gear ->
                    gearButton.setText(Component.translatable("gui.lazy.replicator.interval", gear.intervalTicks))
                }
                displayedGear.bind(
                    DataBindingBuilder
                        .enumValS2C(ReplicatorGear::class.java, model::gear)
                        .initialValue(ReplicatorGear.DEFAULT)
                        .build(),
                )
                root.addChild(displayedGear)
                root.addChild(amountEditor.dialog)
                installIoPanel(root)
            },
        )
    }

    private fun UIElement.installResourceInteraction(
        model: ReplicatorUiModel,
        amountEditor: AmountEditor,
    ) {
        addEventListener(
            "mouseDown",
            { event ->
                if (event.button == MIDDLE_MOUSE_BUTTON) {
                    amountEditor.open()
                    event.stopImmediatePropagation()
                }
            },
            true,
        )
        addServerEventListener("mouseDown") { event ->
            if (!model.isValid()) return@addServerEventListener
            when (event.button) {
                LEFT_MOUSE_BUTTON -> model.markCarriedStackOrClear()
                RIGHT_MOUSE_BUTTON -> model.markCarriedContainerResource()
            }
        }
    }

    private class AmountEditor(
        private val model: ReplicatorUiModel,
    ) {
        val dialog: LazyModalDialog
        private val amountField: TextField
        private var enabled = false

        init {
            lateinit var field: TextField
            val content =
                element(
                    {
                        cls = { +"lazy-replicator__amount-editor" }
                    },
                ) {
                    label(
                        {
                            text = Component.translatable("gui.lazy.replicator.amount.title")
                            cls = { +"lazy-replicator__amount-title" }
                        },
                    )
                    row(
                        {
                            cls = { +"lazy-replicator__amount-row" }
                        },
                    ) {
                        amountStepButton("−", -1L)
                        field =
                            textField(
                                {
                                    text = "1"
                                    cls = { +"lazy-replicator__amount-field" }
                                },
                            ) {
                                asNumeric(1L, Long.MAX_VALUE)
                            }.element.apply {
                                bind(
                                    DataBindingBuilder
                                        .string(model::amountText, model::setAmountText)
                                        .initialValue("1")
                                        .build(),
                                )
                            }
                        amountStepButton("+", 1L)
                    }
                    button(
                        {
                            text = Component.translatable("gui.done")
                            cls = { +"lazy-replicator__amount-done" }
                            onClick = { close() }
                        },
                    )
                }
            amountField = field

            dialog = LazyModalDialog(content)
        }

        private fun UIContainer<*, *>.amountStepButton(
            buttonText: String,
            direction: Long,
        ) {
            button(
                {
                    text = Component.literal(buttonText)
                    cls = { +"lazy-replicator__amount-step" }
                    style = {
                        tooltips(
                            Component.translatable(
                                if (direction < 0L) {
                                    "gui.lazy.replicator.amount.decrease"
                                } else {
                                    "gui.lazy.replicator.amount.increase"
                                },
                            ),
                        )
                    }
                    onServerClick = { event ->
                        if (event.button == LEFT_MOUSE_BUTTON && model.isValid()) {
                            model.adjustAmount(direction)
                        }
                    }
                },
            )
        }

        fun open() {
            if (!enabled) return
            dialog.showModal(amountField)
        }

        fun setEnabled(enabled: Boolean) {
            this.enabled = enabled
        }

        private fun close() {
            dialog.dismissModal()
        }
    }

    private class ReplicatorUiModel(
        private val holder: BlockUIMenuType.BlockUIHolder,
    ) : IoPanelModel {
        override val player = holder.player

        override val editor
            get() = blockEntity?.ioController

        private val blockEntity: ReplicatorBlockEntity?
            get() =
                holder.player.level().blockEntityOrNull(
                    holder.pos,
                    ReplicatorRegistries.blockEntity.get(),
                )

        fun itemTemplate(): ItemStack = blockEntity?.getItemTemplate() ?: ItemStack.EMPTY

        fun setItemTemplate(stack: ItemStack) {
            if (!isValid()) return
            blockEntity?.setItemTemplate(stack)
        }

        fun fluidTemplate(): FluidStack = blockEntity?.getFluidTemplate() ?: FluidStack.EMPTY

        fun setFluidTemplate(stack: FluidStack) {
            if (!isValid()) return
            blockEntity?.setFluidTemplate(stack)
        }

        fun amount(): Long = blockEntity?.getResource()?.amount ?: 0L

        fun resourceName(): Component? = blockEntity?.getResourceName()

        fun resourceSpriteTexture(): String =
            blockEntity
                ?.getResourceSprite()
                ?.texture
                ?.toString()
                .orEmpty()

        fun resourceSpriteColor(): Int = blockEntity?.getResourceSprite()?.color ?: -1

        fun setGhostResource(tag: Tag) {
            if (!isValid() || tag !is CompoundTag) return
            val entity = blockEntity ?: return
            ResourceAmount
                .parse(holder.player.level().registryAccess(), tag)
                ?.takeIf { it.sprite != null }
                ?.let(entity::markResource)
        }

        fun amountText(): String = amount().coerceAtLeast(1L).toString()

        fun setAmountText(text: String) {
            if (!isValid()) return
            text.toLongOrNull()?.takeIf { it > 0L }?.let { blockEntity?.setAmount(it) }
        }

        fun adjustAmount(direction: Long) {
            if (!isValid()) return
            val entity = blockEntity ?: return
            entity.adjustAmount(entity.amountStep() * direction)
        }

        fun gear(): ReplicatorGear = blockEntity?.getGear() ?: ReplicatorGear.DEFAULT

        fun markCarriedStackOrClear() {
            val stack = holder.player.containerMenu.carried
            if (stack.isEmpty) {
                blockEntity?.clearResource()
            } else {
                setItemTemplate(stack)
            }
        }

        fun markCarriedContainerResource() {
            val stack = holder.player.containerMenu.carried
            ResourceContainerExtractors.extractFirst(stack)?.let { blockEntity?.markResource(it) }
        }

        fun cycleGear() {
            val entity = blockEntity ?: return
            if (!isValid()) return
            entity.cycleGear()
        }

        override fun isValid(): Boolean {
            val block = holder.blockState.block as? ReplicatorBlock ?: return false
            return block.stillValid(holder)
        }
    }

    private const val LEFT_MOUSE_BUTTON = 0
    private const val RIGHT_MOUSE_BUTTON = 1
    private const val MIDDLE_MOUSE_BUTTON = 2
}
