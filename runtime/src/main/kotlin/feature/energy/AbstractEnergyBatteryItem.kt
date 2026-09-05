package rhx.lazy.feature.energy

import net.minecraft.core.Direction
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.items.ItemHandlerHelper

/** Shared item-inventory interaction for the different infinite energy batteries. */
internal abstract class AbstractEnergyBatteryItem(
    properties: Properties,
) : Item(properties) {
    protected open fun stackForInsertion(stack: ItemStack): ItemStack = stack.copy()

    protected open fun consumesInsertedStack(): Boolean = true

    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level
        val player = context.player
        if (player == null || context.isSecondaryUseActive) {
            return super.useOn(context)
        }

        val insertionStack = stackForInsertion(context.itemInHand)
        val handler =
            sequenceOf(context.clickedFace)
                .plus(Direction.entries.asSequence().filter { it != context.clickedFace })
                .mapNotNull { face ->
                    level.getCapability(Capabilities.ItemHandler.BLOCK, context.clickedPos, face)
                }.firstOrNull { candidate ->
                    ItemHandlerHelper.insertItemStacked(candidate, insertionStack.copy(), true).count < insertionStack.count
                } ?: return super.useOn(context)
        if (level.isClientSide) return InteractionResult.SUCCESS

        val remainder = ItemHandlerHelper.insertItemStacked(handler, insertionStack, false)
        if (consumesInsertedStack()) {
            player.setItemInHand(context.hand, remainder)
        }
        return InteractionResult.SUCCESS
    }
}
