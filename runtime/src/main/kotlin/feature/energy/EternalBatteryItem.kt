package rhx.lazy.feature.energy

import net.minecraft.world.item.ItemStack

internal class EternalBatteryItem(
    properties: Properties,
) : AbstractEnergyBatteryItem(properties) {
    override fun isFoil(stack: ItemStack): Boolean = true

    override fun stackForInsertion(stack: ItemStack): ItemStack = ItemStack(EnergyRegistries.batteryItem.get())

    override fun consumesInsertedStack(): Boolean = false
}
