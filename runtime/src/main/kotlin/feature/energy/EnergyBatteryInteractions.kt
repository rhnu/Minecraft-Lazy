package rhx.lazy.feature.energy

import net.minecraft.world.InteractionResult
import net.minecraft.world.item.context.UseOnContext
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import rhx.lazy.core.displayActionBar

internal object EnergyBatteryInteractions {
    fun onRightClickBlock(event: PlayerInteractEvent.RightClickBlock) {
        val battery = event.itemStack.item as? AbstractEnergyBatteryItem ?: return
        if (!event.entity.isSecondaryUseActive) {
            val context = UseOnContext(event.entity, event.hand, event.hitVec)
            if (!battery.useOn(context).consumesAction()) return

            event.cancellationResult = InteractionResult.sidedSuccess(event.level.isClientSide)
            event.isCanceled = true
            return
        }

        val face = event.face ?: return
        val storage =
            event.level.getCapability(
                Capabilities.EnergyStorage.BLOCK,
                event.pos,
                face,
            ) ?: return
        if (!storage.canReceive()) return

        event.cancellationResult = InteractionResult.sidedSuccess(event.level.isClientSide)
        event.isCanceled = true
        if (event.level.isClientSide) return

        val transferred = storage.receiveEnergy(Int.MAX_VALUE, false)
        event.entity.displayActionBar("message.lazy.energy_battery.transfer", transferred)
    }
}
