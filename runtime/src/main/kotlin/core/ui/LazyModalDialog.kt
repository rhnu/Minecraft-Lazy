package rhx.lazy.core.ui

import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI
import com.lowdragmc.lowdraglib2.gui.ui.UIElement
import com.lowdragmc.lowdraglib2.gui.ui.elements.Dialog
import dev.vfyjxf.taffy.style.TaffyDimension
import dev.vfyjxf.taffy.style.TaffyPosition
import rhx.lazy.core.ui.client.LazyModalKeys

/**
 * Common modal window used by Lazy's secondary UI flows.
 *
 * The dialog owns the whole modal lifecycle: it suspends the host screen's close shortcuts while
 * visible, dismisses itself for either Escape or the player's inventory key, then restores the
 * exact host policy and focus it replaced. Keeping that state here prevents each feature dialog
 * from implementing subtly different keyboard behavior.
 *
 * LDLib2's [Dialog] supplies a full-size modal layer, a fixed-width overlay, and a padded content
 * container. Lazy content paints its own complete panel, so the stock container is transparent and
 * unpadded while the overlay follows the custom content width.
 */
internal class LazyModalDialog(
    content: UIElement,
    zIndex: Int = 2,
) : Dialog() {
    private var hostState: HostState? = null

    init {
        setAutoClose(false)
        setClickOutsideClose(false)
        darkenBackground()
        style { style -> style.zIndex(zIndex) }
        layout { layout ->
            layout.positionType(TaffyPosition.ABSOLUTE)
            layout.widthPercent(100f)
            layout.heightPercent(100f)
            layout.left(0f)
            layout.top(0f)
        }
        overlay.layout { layout -> layout.setWidth(TaffyDimension.maxContent()) }
        titleBar.setDisplay(false)
        buttonContainer.setDisplay(false)
        contentContainer.layout { layout ->
            layout.paddingAll(0f)
            layout.gapAll(0f)
        }
        contentContainer.style { style -> style.backgroundTexture(ColorRectTexture(0)) }
        addContent(content)
        setDisplay(false)
        addEventListener("keyDown") { event ->
            if (event.keyCode == KEY_ESCAPE || LazyModalKeys.isInventoryKey(event.keyCode, event.scanCode)) {
                dismissModal()
                event.stopPropagation()
            }
        }
    }

    fun showModal(focusTarget: UIElement? = null) {
        val host = getModularUI()
        if (!isDisplayed()) {
            hostState = host?.let(HostState::capture)
        }
        host?.apply {
            shouldCloseOnEsc(false)
            shouldCloseOnKeyInventory(false)
        }
        setDisplay(true)
        focus()
        focusTarget?.focus()
    }

    fun dismissModal() {
        if (!isDisplayed()) return
        setDisplay(false)
        hostState?.restore()
        hostState = null
    }

    private data class HostState(
        val host: ModularUI,
        val closeOnEscape: Boolean,
        val closeOnInventoryKey: Boolean,
        val focusedElement: UIElement?,
    ) {
        fun restore() {
            host.shouldCloseOnEsc(closeOnEscape)
            host.shouldCloseOnKeyInventory(closeOnInventoryKey)
            host.clearFocus()
            focusedElement?.focus()
        }

        companion object {
            fun capture(host: ModularUI): HostState =
                HostState(
                    host = host,
                    closeOnEscape = host.shouldCloseOnEsc(),
                    closeOnInventoryKey = host.shouldCloseOnKeyInventory(),
                    focusedElement = host.focusedElement,
                )
        }
    }

    private companion object {
        const val KEY_ESCAPE = 256
    }
}
